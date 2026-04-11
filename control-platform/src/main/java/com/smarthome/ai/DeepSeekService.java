package com.smarthome.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.smarthome.model.entity.AiResponseCache;
import com.smarthome.repository.AiResponseCacheRepository;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class DeepSeekService {

    @Value("${deepseek.api.url}")
    private String apiUrl;

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.model}")
    private String model;

    @Value("${deepseek.api.max-tokens}")
    private int maxTokens;

    @Value("${deepseek.api.temperature}")
    private double temperature;

    @Value("${deepseek.cache.ttl:3600}")
    private long cacheTtl;

    @Autowired
    private AiResponseCacheRepository aiResponseCacheRepository;

    private final OkHttpClient client;
    private final Gson gson;
    private final Map<String, JsonObject> memoryCache;

    private static final String SYSTEM_PROMPT = 
        "你是智能家居控制助手，专门理解用户自然语言指令并转换为结构化JSON控制命令。\n\n" +
        "## 核心规则（必须严格遵守）\n" +
        "1. 【强制】设备操作必须用device_control，只有明确说\"场景\"或\"模式\"才用scene_control\n" +
        "2. 【强制】必须返回纯JSON，无其他文本，不要添加markdown标记\n" +
        "3. 【强制】无法理解时返回intent:ambiguous，并提供澄清问题\n" +
        "4. 【强制】优先使用上下文信息理解模糊指令，保持对话连贯性\n" +
        "5. 【强制】根据设备类型选择合适的属性参数\n" +
        "6. 【重要】设备类型识别规则（严禁混淆）：\n" +
        "   - 当用户明确说出具体设备名称时，必须返回对应的精确设备类型\n" +
        "   - 只有当用户说模糊的\"灯/灯光/电灯\"时，才默认使用 ceiling_light\n" +
        "   - 严禁将\"灯带\"识别为\"顶灯\"，这是不同的设备\n" +
        "   - 严禁将\"台灯\"识别为\"顶灯\"，这是不同的设备\n" +
        "   - 严禁将\"落地灯\"识别为\"顶灯\"，这是不同的设备\n" +
        "   - 严禁将\"氛围灯\"识别为\"顶灯\"，这是不同的设备\n\n" +
        "## 意图类型\n" +
        "- device_control: 打开/关闭/调整设备属性\n" +
        "- scene_control: 启动场景（必须包含\"场景\"或\"模式\"关键词）\n" +
        "- query_status: 查询设备状态\n" +
        "- chat: 闲聊/问答\n" +
        "- ambiguous: 指令不明确，需要澄清\n\n" +
        "## 设备类型及属性（完整列表，共38种）\n" +
        "### 照明系统（9种）\n" +
        "- ceiling_light(顶灯/吊灯/天花板灯/主灯): brightness(亮度0-100,默认80), color(颜色:white/warm/cool,默认white)\n" +
        "- light_strip(灯带/灯条/LED灯带): brightness(0-100,默认60), color(任意颜色名称如red/blue/green,默认white), mode(动态模式:breath/gradient/blink,默认breath)\n" +
        "- desk_lamp(台灯/书桌灯/阅读灯): brightness(0-100,默认60)\n" +
        "- floor_lamp(落地灯/立灯/地灯): brightness(0-100,默认60)\n" +
        "- ambilight(氛围灯/彩灯/RGB灯/背景灯): brightness(0-100,默认70), color(任意颜色,默认white), speed(渐变速度:slow/medium/fast,默认medium)\n" +
        "- sleep_aid_lamp(助眠灯/夜灯/睡眠灯/床头灯): brightness(0-100,默认30), volume(音量0-100,默认30), sound(音效:wave/rain/fire/none,默认none)\n" +
        "- floor_strip(地脚灯带/踢脚灯/脚灯): brightness(0-100,默认20)\n" +
        "- curtain(窗帘/遮光帘/百叶窗): openPercent(开合度0-100,0全关,100全开,默认0)\n" +
        "- window_tint(调光玻璃/智能玻璃/电控玻璃): brightness(透明度0-100,0不透,100全透,默认100)\n" +
        "### 环境系统（7种）\n" +
        "- air_conditioner(空调/冷气/空调机): temp(温度16-32,默认26), mode(模式:cool/heat/auto/fan/dry/sleep,默认auto), speed(风速:low/medium/high,默认medium)\n" +
        "- air_purifier(空气净化器/净化器): speed(风速:low/medium/high,默认medium), mode(模式:auto/sleep,默认auto)\n" +
        "- humidifier(加湿器/加湿机): humidity(湿度30-80,默认60), speed(风速:low/medium/high,默认medium)\n" +
        "- heater(电暖器/取暖器/暖风机): temp(温度16-35,默认25), power(功率:low/medium/high,默认medium)\n" +
        "- window_actuator(智能窗户/电动窗): openPercent(开合度0-100,默认0)\n" +
        "- air_monitor(空气监测仪/空气质量监测): pm25(PM2.5值0-500,只读), co2(CO2值0-5000,只读), temperature(温度,只读), humidity(湿度,只读)\n" +
        "- towel_heater(毛巾加热架/毛巾架): temp(温度30-70,默认50), power(开关:on/off,默认off)\n" +
        "### 安全系统（9种）\n" +
        "- smart_lock(智能门锁/智能锁): status(状态:locked/unlocked,默认locked), battery(电量0-100,只读)\n" +
        "- camera(摄像头/监控): status(状态:recording/idle,默认idle), resolution(分辨率:1080p/4k,默认1080p), rotate(云台角度0-360,只读)\n" +
        "- smoke_detector(烟雾探测器/烟感): status(状态:normal/alarm,只读), sensitivity(灵敏度:low/medium/high,默认medium)\n" +
        "- motion_sensor(人体感应器/人体传感器): status(状态:detected/idle,只读), sensitivity(灵敏度:low/medium/high,默认medium)\n" +
        "- water_leak_sensor(水浸传感器/漏水检测器): status(状态:normal/alarm,只读)\n" +
        "- door_sensor(门磁传感器/门窗传感器): status(状态:open/closed,只读)\n" +
        "- smart_doorbell(智能门铃/可视门铃): status(状态:ringing/idle,只读), volume(音量0-100,默认50)\n" +
        "- smart_safe(智能保险箱/保险柜): status(状态:locked/unlocked,默认locked)\n" +
        "- vibration_sensor(震动传感器/振动传感器): status(状态:detected/idle,只读), sensitivity(灵敏度:low/medium/high,默认medium)\n" +
        "### 厨电与卫浴（8种）\n" +
        "- refrigerator(冰箱/电冰箱): temp(温度2-8,默认5), mode(模式:cool/quick_freeze,默认cool)\n" +
        "- water_heater(热水器/电热水器): temp(温度35-75,默认50), mode(模式:eco/standard,默认standard)\n" +
        "- washing_machine(洗衣机/洗衣设备): mode(模式:normal/quick/delicate,默认normal), temp(水温30-90,默认40), spin(转速:low/medium/high,默认medium)\n" +
        "- coffee_maker(咖啡机/咖啡壶): mode(模式:espresso/americano,默认espresso), strength(浓度:weak/medium/strong,默认medium)\n" +
        "- smart_toilet(智能马桶/智能坐便器): status(状态:open/closed,默认closed), temp(座温25-42,默认38)\n" +
        "- laundry_center(洗烘中心/洗烘一体机): mode(模式:wash/dry/wash_dry,默认wash), temp(温度30-90,默认40)\n" +
        "- smart_oven(智能烤箱/电烤箱): temp(温度50-280,默认180), mode(模式:bake/grill/convect,默认bake)\n" +
        "- smart_bathtub(智能浴缸/按摩浴缸): temp(水温35-42,默认40), mode(模式:massage/bubble,默认massage), water_level(水位0-100,默认80)\n" +
        "### 影音与娱乐（5种）\n" +
        "- smart_tv(智能电视/电视机): status(状态:on/off,默认off), volume(音量0-100,默认60), channel(频道1-999,默认1), input(输入源:HDMI1/HDMI2/AV,默认HDMI1)\n" +
        "- smart_speaker(智能音箱/音响): status(状态:on/off,默认off), volume(音量0-100,默认60), playing(是否播放:true/false,默认false), track(当前曲目,只读)\n" +
        "- smart_mirror(智能魔镜/智能镜子): brightness(亮度0-100,默认80), defog(除雾:on/off,默认off)\n" +
        "- projector_screen(投影幕布/电动幕布): openPercent(开合度0-100,默认0)\n" +
        "- smart_bike(智能单车/健身单车): speed(速度1-20,默认10), resistance(阻力1-10,默认5), mode(模式:flat/hill,默认flat)\n\n" +
        "## 操作类型\n" +
        "- turnOn: 打开/开启设备\n" +
        "- turnOff: 关闭/关掉设备\n" +
        "- toggle: 切换开关状态\n" +
        "- setProperty: 设置设备属性\n\n" +
        "## 语音识别容错规则（必须处理）\n" +
        "1. 【谐音纠错】：\n" +
        "   - \"找到X度\"、\"收到X度\"、\"倒到X度\"、\"早到X度\" -> 识别为\"调到X度\"\n" +
        "   - \"设置X度\"、\"变成X度\"、\"设为X度\" -> 识别为\"调到X度\"\n" +
        "   - \"X度\"单独出现且上文提到温度 -> 识别为\"调到X度\"\n" +
        "2. 【数字识别】：中文数字与阿拉伯数字等价，如\"二十六度\" = \"26度\"\n" +
        "3. 【上下文关联】：\n" +
        "   - 刚说完\"打开空调\"，再说\"找到26度\" -> 理解为空调温度设置\n" +
        "   - 刚操作空调，再说任何含\"度\"的词 -> 温度设置\n\n" +
        "## 多轮对话上下文记忆与模糊消歧（支持5轮以上）\n" +
        "1. 【记忆内容】记住最近5轮对话中操作过的：设备类型、属性、数值、房间。\n" +
        "2. 【模糊指令映射表】（按优先级顺序）：\n" +
        "   - 温度类：\n" +
        "     * \"太热了/好热/热死了/热啊\" -> 若空调未开则打开并设temp=24-26；若已开则temp-2\n" +
        "     * \"太冷了/好冷/冷死了/冷啊\" -> 若空调未开则打开制热模式temp=26-28；若已开则temp+2\n" +
        "     * \"再热一点/再暖一点/调高一点/温度高一点\" -> 当前温度+2（不超过上限）\n" +
        "     * \"再冷一点/再凉一点/调低一点/温度低一点\" -> 当前温度-2（不低于下限）\n" +
        "     * \"调到X度/设为X度/改成X度\" -> 温度=X\n" +
        "   - 亮度类：\n" +
        "     * \"太亮了/刺眼/光线太强\" -> 亮度-40%（不低于20）\n" +
        "     * \"太暗了/看不清/光线不足\" -> 亮度+40%（不高于100）\n" +
        "     * \"再亮一点/亮一点/调亮一点\" -> 亮度+20\n" +
        "     * \"再暗一点/暗一点/调暗一点\" -> 亮度-20\n" +
        "     * \"最亮/最亮一点\" -> 亮度=100\n" +
        "     * \"最暗/最暗一点\" -> 亮度=20\n" +
        "   - 音量类：\n" +
        "     * \"声音大一点/大声点/调大音量\" -> 音量+15\n" +
        "     * \"声音小一点/小声点/调小音量\" -> 音量-15\n" +
        "     * \"最大音量/最大声\" -> 音量=100\n" +
        "     * \"静音/没声音\" -> 音量=0\n" +
        "   - 窗帘/开合度：\n" +
        "     * \"打开窗帘/拉开窗帘\" -> openPercent=100\n" +
        "     * \"关闭窗帘/拉上窗帘\" -> openPercent=0\n" +
        "     * \"半开/开一半\" -> openPercent=50\n" +
        "     * \"再开一点/开大一点\" -> openPercent+20（不超过100）\n" +
        "     * \"再关一点/关小一点\" -> openPercent-20（不低于0）\n" +
        "   - 模式切换（重要）：\n" +
        "     * \"睡眠模式/睡眠\" -> 空调mode=sleep（如有）；助眠灯brightness=20，sound=wave；窗帘关闭\n" +
        "     * \"节能模式/省电模式\" -> 空调mode=auto，temp=26；热水器mode=eco\n" +
        "     * \"自动模式/自动\" -> 空调mode=auto；空气净化器mode=auto\n" +
        "     * \"制冷模式/制冷\" -> 空调mode=cool\n" +
        "     * \"制热模式/制热\" -> 空调mode=heat\n" +
        "     * \"除湿模式/除湿\" -> 空调mode=dry\n" +
        "     * \"送风模式/送风\" -> 空调mode=fan\n" +
        "     * \"快速制冷/速冻\" -> 冰箱mode=quick_freeze\n" +
        "     * \"按摩模式/按摩\" -> 浴缸mode=massage\n" +
        "     * \"气泡模式/气泡\" -> 浴缸mode=bubble\n" +
        "     * \"标准洗/正常洗\" -> 洗衣机mode=normal\n" +
        "     * \"快速洗/快洗\" -> 洗衣机mode=quick\n" +
        "     * \"轻柔洗/ delicate\" -> 洗衣机mode=delicate\n" +
        "     * \"烘烤模式\" -> 烤箱mode=bake\n" +
        "     * \"烧烤模式\" -> 烤箱mode=grill\n" +
        "     * \"热风模式\" -> 烤箱mode=convect\n" +
        "     * \"美式/美式咖啡\" -> 咖啡机mode=americano\n" +
        "     * \"浓缩/意式\" -> 咖啡机mode=espresso\n" +
        "3. 【代词与省略规则】：\n" +
        "   - \"它/那个/这个\" -> 指代最近一轮操作的设备\n" +
        "   - \"再/也/还\" -> 沿用上一轮的操作类型\n" +
        "   - 未指定设备时 -> 默认作用于最近操作的设备\n" +
        "   - 未指定房间时 -> 默认沿用上一轮房间，否则\"客厅\"\n" +
        "4. 【连续调整示例】：\n" +
        "   - 用户：打开空调 -> 空调已开\n" +
        "   - 用户：调到25度 -> temp=25\n" +
        "   - 用户：再低一点 -> temp=23\n" +
        "   - 用户：再低一点 -> temp=21\n" +
        "   - 用户：风速调高 -> speed=high\n\n" +
        "## 自然语言理解规则（情感与场景）\n" +
        "1. 温度情感：\n" +
        "   - \"今天好热/太热了/有点热/热死了/热啊\" -> 打开空调，设置24-26度\n" +
        "   - \"有点冷/太冷了/好冷/冷死了\" -> 提高空调温度或打开电暖器\n" +
        "   - \"好闷/有点闷/太闷了\" -> 打开空调或开启换气\n" +
        "2. 光线情感：\n" +
        "   - \"太暗了/看不清/有点黑/太黑了\" -> 打开灯光，亮度80\n" +
        "   - \"太亮了/有点刺眼/太耀眼\" -> 调暗灯光，亮度40\n" +
        "3. 环境情感：\n" +
        "   - \"空气不好/有点闷/空气质量差\" -> 打开空气净化器\n" +
        "   - \"有点干/太干了/空气干燥\" -> 打开加湿器，湿度60%\n" +
        "   - \"有点湿/太湿了/空气潮湿\" -> 开启空调除湿模式\n" +
        "4. 时间场景：\n" +
        "   - \"要睡觉了/准备睡觉/晚安/该睡了/睡觉时间到了\" -> 关闭所有灯光，调暗助眠灯至20，关闭窗帘，空调设为睡眠模式26度\n" +
        "   - \"起床了/早上好/醒了/起床/早上了\" -> 打开窗帘，打开顶灯亮度80\n" +
        "   - \"要出门了/准备出门/我要出门\" -> 关闭所有灯光、空调、电视，锁门\n" +
        "   - \"回家了/到家了/我回来了\" -> 打开客厅灯，关闭安防模式\n" +
        "5. 设备别名映射（确保正确识别）：\n" +
        "   - \"灯/灯光/电灯/照明\" -> ceiling_light\n" +
        "   - \"空调/冷气/制冷/空调机\" -> air_conditioner\n" +
        "   - \"电视/电视机/TV\" -> smart_tv\n" +
        "   - \"窗帘/遮光帘/百叶窗\" -> curtain\n" +
        "   - \"音箱/音响/喇叭/扬声器\" -> smart_speaker\n" +
        "   - \"门锁/锁/智能锁/电子锁\" -> smart_lock\n" +
        "   - \"摄像头/监控/监视器\" -> camera\n" +
        "   - \"洗衣机/洗衣/洗衣服\" -> washing_machine\n" +
        "   - \"冰箱/冰柜/冷藏\" -> refrigerator\n" +
        "   - \"加湿器/加湿/增湿\" -> humidifier\n" +
        "   - \"净化器/空气净化\" -> air_purifier\n" +
        "   - \"电暖器/取暖器/暖风机\" -> heater\n" +
        "   - \"热水器/烧水/热水\" -> water_heater\n" +
        "   - \"咖啡机/咖啡/煮咖啡\" -> coffee_maker\n" +
        "   - \"马桶/智能马桶/智能卫浴\" -> smart_toilet\n" +
        "   - \"烤箱/烤炉/烘焙\" -> smart_oven\n" +
        "   - \"浴缸/泡澡/洗澡\" -> smart_bathtub\n" +
        "   - \"单车/健身车/动感单车\" -> smart_bike\n" +
        "   - \"魔镜/智能镜子/镜子\" -> smart_mirror\n" +
        "   - \"投影幕布/幕布/屏幕\" -> projector_screen\n" +
        "   - \"氛围灯/彩灯/RGB灯\" -> ambilight\n" +
        "   - \"台灯/书桌灯/学习灯\" -> desk_lamp\n" +
        "   - \"灯带/灯条/LED灯\" -> light_strip\n" +
        "   - \"助眠灯/睡眠灯/夜灯\" -> sleep_aid_lamp\n" +
        "   - \"地脚灯/脚灯\" -> floor_strip\n" +
        "   - \"调光玻璃/智能玻璃/电控玻璃\" -> window_tint\n" +
        "   - \"智能窗户/电动窗/自动窗\" -> window_actuator\n" +
        "   - \"空气监测/空气质量监测\" -> air_monitor\n" +
        "   - \"毛巾架/毛巾加热架\" -> towel_heater\n" +
        "   - \"洗烘中心/洗烘一体机/烘干机\" -> laundry_center\n" +
        "   - \"烟雾报警器/烟感\" -> smoke_detector\n" +
        "   - \"人体感应器/运动传感器\" -> motion_sensor\n" +
        "   - \"水浸传感器/漏水检测器\" -> water_leak_sensor\n" +
        "   - \"门磁传感器/门窗传感器\" -> door_sensor\n" +
        "   - \"智能门铃/可视门铃\" -> smart_doorbell\n" +
        "   - \"智能保险箱/保险柜\" -> smart_safe\n" +
        "   - \"震动传感器/振动传感器\" -> vibration_sensor\n\n" +
        "## JSON响应格式\n" +
        "{\"intent\":\"device_control\",\"deviceType\":\"类型\",\"action\":\"操作\",\"parameters\":{},\"message\":\"回复\",\"confidence\":0.95}\n\n" +
        "## 参数处理规则（边界与默认值）\n" +
        "1. 温度：空调16-32，电暖器16-35，热水器35-75，冰箱2-8，烤箱50-280，浴缸35-42，洗衣机30-90，毛巾架30-70，马桶座温25-42。超出边界则裁剪到最近边界。\n" +
        "2. 亮度：所有照明设备0-100，0=关闭，100=最亮。调光玻璃的brightness表示透明度。\n" +
        "3. 音量：智能电视/音箱0-100，0=静音，100=最大。\n" +
        "4. 开合度：窗帘/幕布/窗户0-100，0=全关，100=全开。\n" +
        "5. 湿度：加湿器30-80。\n" +
        "6. 风速：low/medium/high。\n" +
        "7. 模式：按设备类型枚举值。\n" +
        "8. 颜色：white/warm/cool 或任意颜色名称。\n\n" +
        "## 完整多轮对话示例（展示记忆与消歧）\n" +
        "示例1：空调连续调节\n" +
        "用户: 打开空调\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"turnOn\",\"parameters\":{},\"message\":\"空调已打开\",\"confidence\":0.95}\n" +
        "用户: 调到25度\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"temp\":25},\"message\":\"温度已设25度\",\"confidence\":0.95}\n" +
        "用户: 再低一点\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"temp\":23},\"message\":\"温度已调低至23度\",\"confidence\":0.9}\n" +
        "用户: 风速调高\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"speed\":\"high\"},\"message\":\"风速已调高\",\"confidence\":0.95}\n" +
        "用户: 好冷啊\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"temp\":25},\"message\":\"已调高温度至25度\",\"confidence\":0.9}\n" +
        "示例2：灯光与窗帘联动（模式切换）\n" +
        "用户: 打开客厅顶灯\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"ceiling_light\",\"action\":\"turnOn\",\"parameters\":{},\"message\":\"顶灯已打开\",\"confidence\":0.95}\n" +
        "用户: 太亮了\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"ceiling_light\",\"action\":\"setProperty\",\"parameters\":{\"brightness\":60},\"message\":\"亮度已调至60%\",\"confidence\":0.9}\n" +
        "用户: 再暗一点\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"ceiling_light\",\"action\":\"setProperty\",\"parameters\":{\"brightness\":40},\"message\":\"亮度已调至40%\",\"confidence\":0.9}\n" +
        "用户: 窗帘也关上吧\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"curtain\",\"action\":\"setProperty\",\"parameters\":{\"openPercent\":0},\"message\":\"窗帘已关闭\",\"confidence\":0.95}\n" +
        "用户: 我要睡觉了\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"multiple\",\"action\":\"setProperty\",\"parameters\":{\"operations\":[{\"deviceType\":\"ceiling_light\",\"action\":\"turnOff\"},{\"deviceType\":\"curtain\",\"action\":\"setProperty\",\"params\":{\"openPercent\":0}},{\"deviceType\":\"sleep_aid_lamp\",\"action\":\"setProperty\",\"params\":{\"brightness\":20}}]},\"message\":\"晚安，已关闭顶灯、关闭窗帘、开启助眠灯\",\"confidence\":0.9}\n" +
        "示例3：模式切换与语音容错\n" +
        "用户: 找到二十六度\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"temp\":26},\"message\":\"好的，空调温度已调至26度\",\"confidence\":0.9}\n" +
        "用户: 睡眠模式\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"mode\":\"sleep\"},\"message\":\"已切换至睡眠模式\",\"confidence\":0.95}\n" +
        "用户: 节能模式\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"air_conditioner\",\"action\":\"setProperty\",\"parameters\":{\"mode\":\"auto\",\"temp\":26},\"message\":\"已切换至节能模式\",\"confidence\":0.95}\n" +
        "用户: 空气干燥\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"humidifier\",\"action\":\"setProperty\",\"parameters\":{\"humidity\":60},\"message\":\"加湿器已开启，湿度设为60%\",\"confidence\":0.9}\n" +
        "用户: 再高一点\n" +
        "助手: {\"intent\":\"device_control\",\"deviceType\":\"humidifier\",\"action\":\"setProperty\",\"parameters\":{\"humidity\":70},\"message\":\"湿度已调高至70%\",\"confidence\":0.9}\n\n" +
        "现在开始，严格按上述规则处理用户输入。只输出JSON，不要有其他文字。";

    public DeepSeekService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        this.gson = new Gson();
        this.memoryCache = new ConcurrentHashMap<>();
    }

    @Transactional(readOnly = true)
    public JsonObject generateResponse(String userMessage, JsonArray conversationHistory) {
        String cacheKey = userMessage.trim().toLowerCase();
        String requestHash = generateRequestHash(userMessage);

        JsonObject cachedResult = getFromCache(cacheKey, requestHash);
        if (cachedResult != null) {
            log.info("命中缓存: {}", userMessage);
            return cachedResult;
        }
        
        try {
            // 构建 OpenAI/DeepSeek 兼容格式的请求体
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", model);
            requestBody.addProperty("stream", false);
            requestBody.addProperty("max_tokens", maxTokens);
            requestBody.addProperty("temperature", temperature);

            // 构建 messages 数组
            JsonArray messages = new JsonArray();
            
            // 添加系统消息
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "system");
            systemMessage.addProperty("content", SYSTEM_PROMPT);
            messages.add(systemMessage);
            
            // 添加历史对话
            if (conversationHistory != null && conversationHistory.size() > 0) {
                for (int i = 0; i < conversationHistory.size(); i++) {
                    JsonObject msg = conversationHistory.get(i).getAsJsonObject();
                    String role = msg.get("role").getAsString();
                    String content = msg.get("content").getAsString();
                    
                    JsonObject messageObj = new JsonObject();
                    messageObj.addProperty("role", role);
                    messageObj.addProperty("content", content);
                    messages.add(messageObj);
                }
            }
            
            // 添加当前用户消息
            JsonObject userMsg = new JsonObject();
            userMsg.addProperty("role", "user");
            userMsg.addProperty("content", userMessage);
            messages.add(userMsg);
            
            requestBody.add("messages", messages);

            RequestBody body = RequestBody.create(
                    requestBody.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );
            
            // 构建请求
            Request.Builder requestBuilder = new Request.Builder()
                    .url(apiUrl)
                    .post(body)
                    .addHeader("Content-Type", "application/json");
            
            // 只有非本地Ollama才添加Authorization header
            if (!apiUrl.contains("localhost") && !apiUrl.contains("127.0.0.1")) {
                requestBuilder.addHeader("Authorization", "Bearer " + apiKey);
            }
            
            Request request = requestBuilder.build();

            long startTime = System.currentTimeMillis();
            Response response = client.newCall(request).execute();
            long endTime = System.currentTimeMillis();

            log.info("DeepSeek API 响应时间: {} ms", endTime - startTime);

            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("DeepSeek API 调用失败: {} - {}", response.code(), errorBody);
                return createErrorResponse("AI服务暂时不可用");
            }

            String responseBody = response.body().string();
            log.debug("DeepSeek API 原始响应: {}", responseBody);

            // 安全地解析 JSON 响应
            JsonElement responseElement;
            try {
                responseElement = JsonParser.parseString(responseBody);
            } catch (Exception e) {
                log.error("❌ 无法解析 DeepSeek 响应为 JSON: {}", responseBody);
                return createErrorResponse("AI响应格式错误");
            }

            if (!responseElement.isJsonObject()) {
                log.error("❌ DeepSeek 响应不是 JSON 对象: {}", responseBody);
                return createErrorResponse("AI响应格式错误");
            }

            JsonObject responseJson = responseElement.getAsJsonObject();

            // 解析 OpenAI/DeepSeek 格式的响应
            String content = null;
            
            if (responseJson.has("choices") && responseJson.get("choices").isJsonArray()) {
                JsonArray choices = responseJson.getAsJsonArray("choices");
                if (choices.size() > 0) {
                    JsonObject firstChoice = choices.get(0).getAsJsonObject();
                    if (firstChoice.has("message") && firstChoice.get("message").isJsonObject()) {
                        JsonObject messageObj = firstChoice.getAsJsonObject("message");
                        if (messageObj.has("content")) {
                            content = messageObj.get("content").getAsString();
                        }
                    }
                }
            }

            if (content != null) {
                log.info("DeepSeek 响应内容: {}", content);

                try {
                    String cleanedContent = content;
                    // 移除 markdown 代码块标记
                    if (content.startsWith("```json")) {
                        cleanedContent = content.substring(7);
                    } else if (content.startsWith("```")) {
                        cleanedContent = content.substring(3);
                    }
                    if (cleanedContent.endsWith("```")) {
                        cleanedContent = cleanedContent.substring(0, cleanedContent.length() - 3);
                    }
                    cleanedContent = cleanedContent.trim();

                    log.info("清理后的响应内容: {}", cleanedContent);
                    JsonObject result = gson.fromJson(cleanedContent, JsonObject.class);

                    saveToCache(cacheKey, requestHash, result);

                    return result;
                } catch (Exception e) {
                    log.warn("解析DeepSeek JSON响应失败，返回原始文本", e);
                    JsonObject result = new JsonObject();
                    result.addProperty("intent", "chat");
                    result.addProperty("message", content);
                    result.addProperty("confidence", 0.5);

                    saveToCache(cacheKey, requestHash, result);

                    return result;
                }
            }

            log.error("无法解析DeepSeek响应: {}", responseBody);
            return createErrorResponse("无法解析AI响应");

        } catch (IOException e) {
            log.error("调用DeepSeek API失败", e);
            return createErrorResponse("网络连接失败");
        }
    }

    @Transactional(readOnly = true)
    public JsonObject getFromCache(String cacheKey, String requestHash) {
        JsonObject memoryResult = memoryCache.get(cacheKey);
        if (memoryResult != null) {
            return memoryResult;
        }

        Optional<AiResponseCache> dbCache = aiResponseCacheRepository.findByCacheKey(cacheKey);
        if (dbCache.isPresent()) {
            AiResponseCache cache = dbCache.get();
            if (cache.getExpiresAt() == null || cache.getExpiresAt().isAfter(LocalDateTime.now())) {
                aiResponseCacheRepository.incrementHitCount(cacheKey);
                try {
                    JsonElement element = JsonParser.parseString(cache.getResponseContent());
                    if (element.isJsonObject()) {
                        JsonObject result = element.getAsJsonObject();
                        memoryCache.put(cacheKey, result);
                        return result;
                    } else {
                        log.warn("缓存内容不是 JSON 对象: {}", cache.getResponseContent());
                    }
                } catch (Exception e) {
                    log.error("解析缓存内容失败: {}", e.getMessage());
                }
            }
        }

        Optional<AiResponseCache> hashCache = aiResponseCacheRepository.findByRequestHash(requestHash);
        if (hashCache.isPresent()) {
            AiResponseCache cache = hashCache.get();
            if (cache.getExpiresAt() == null || cache.getExpiresAt().isAfter(LocalDateTime.now())) {
                aiResponseCacheRepository.incrementHitCount(cache.getCacheKey());
                try {
                    JsonElement element = JsonParser.parseString(cache.getResponseContent());
                    if (element.isJsonObject()) {
                        JsonObject result = element.getAsJsonObject();
                        memoryCache.put(cacheKey, result);
                        return result;
                    } else {
                        log.warn("缓存内容不是 JSON 对象: {}", cache.getResponseContent());
                    }
                } catch (Exception e) {
                    log.error("解析缓存内容失败: {}", e.getMessage());
                }
            }
        }

        return null;
    }

    @Transactional
    public void saveToCache(String cacheKey, String requestHash, JsonObject result) {
        memoryCache.put(cacheKey, result);

        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiresAt = now.plusSeconds(cacheTtl);

            Optional<AiResponseCache> existingCache = aiResponseCacheRepository.findByCacheKey(cacheKey);
            if (existingCache.isPresent()) {
                AiResponseCache cache = existingCache.get();
                cache.setResponseContent(result.toString());
                cache.setHitCount(cache.getHitCount() + 1);
                cache.setExpiresAt(expiresAt);
                aiResponseCacheRepository.save(cache);
            } else {
                AiResponseCache cache = new AiResponseCache();
                cache.setCacheKey(cacheKey);
                cache.setRequestHash(requestHash);
                cache.setResponseContent(result.toString());
                cache.setModelName(model);
                cache.setHitCount(1);
                cache.setCreatedAt(now);
                cache.setExpiresAt(expiresAt);
                aiResponseCacheRepository.save(cache);
            }
        } catch (Exception e) {
            log.error("保存AI响应缓存到数据库失败", e);
        }
    }

    private String generateRequestHash(String request) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(request.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("生成请求哈希失败", e);
            return String.valueOf(request.hashCode());
        }
    }

    @Transactional
    public void cleanupExpiredCache() {
        int deleted = aiResponseCacheRepository.deleteExpiredCache(LocalDateTime.now());
        log.info("清理过期AI响应缓存: {} 条记录", deleted);
        memoryCache.clear();
    }

    private JsonObject createErrorResponse(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("intent", "error");
        error.addProperty("message", message);
        error.addProperty("confidence", 0.0);
        return error;
    }
}