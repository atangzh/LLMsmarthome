package com.smarthome.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.smarthome.ai.DeepSeekService;
import com.smarthome.conversation.ConversationService;
import com.smarthome.mqtt.MqttMessageHandler;
import com.smarthome.mqtt.MqttService;
import com.smarthome.model.dto.DeviceStatus;
import com.smarthome.model.dto.TextResponse;
import com.smarthome.model.entity.Device;
import com.smarthome.model.entity.DeviceStatusHistory;
import com.smarthome.scene.SceneService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class VoiceControlService {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private MqttService mqttService;

    @Autowired
    private MqttMessageHandler mqttMessageHandler;

    @Autowired
    private SceneService sceneService;

    @Autowired
    private DeviceLogService deviceLogService;

    @Autowired
    private ParentControlService parentControlService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CommandRecordService commandRecordService;

    @Autowired
    private Gson gson;

    public TextResponse processTextCommand(String text, String sessionId) {
        // 创建指令记录
        com.smarthome.model.entity.CommandRecord commandRecord = commandRecordService.createCommandRecord(
            text, "TEXT", sessionId, null, null
        );
        Long commandId = commandRecord != null ? commandRecord.getId() : null;

        try {
            if (sessionId == null || !conversationService.sessionExists(sessionId)) {
                sessionId = conversationService.createSession();
            }

            conversationService.addMessage(sessionId, "user", text);

            JsonArray history = conversationService.getConversationHistory(sessionId);
            log.info("当前对话历史（最近{}轮）: {}", history.size() / 2, history);

            // 先尝试本地解析简单指令
            JsonObject localResponse = parseLocalCommand(text);
            if (localResponse != null) {
                log.info("使用本地解析: {}", localResponse);
                conversationService.addMessage(sessionId, "assistant", localResponse.toString());
                
                // 更新 AI 结果（本地解析）
                if (commandId != null) {
                    commandRecordService.updateAIResult(commandId, localResponse, "local");
                }
                
                TextResponse response = processAIResponse(localResponse, sessionId, history, commandId);
                return response;
            }

            JsonObject aiResponse = deepSeekService.generateResponse(text, history);

            if (aiResponse == null) {
                TextResponse errorResponse = new TextResponse();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("AI服务暂时不可用");
                
                // 更新执行状态为失败
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "AI服务暂时不可用");
                }
                
                return errorResponse;
            }

            // 更新 AI 结果
            if (commandId != null) {
                commandRecordService.updateAIResult(commandId, aiResponse, "deepseek");
            }

            // 检查是否是错误响应
            if (aiResponse.has("intent")) {
                try {
                    String intent = aiResponse.get("intent").getAsString();
                    if ("error".equals(intent)) {
                        String errorMessage = aiResponse.has("message") && !aiResponse.get("message").isJsonNull() 
                            ? aiResponse.get("message").getAsString() 
                            : "未知错误";
                        log.warn("AI服务返回错误，尝试本地解析: {}", errorMessage);
                        JsonObject fallbackResponse = parseLocalCommand(text);
                        if (fallbackResponse != null) {
                            conversationService.addMessage(sessionId, "assistant", fallbackResponse.toString());
                            
                            // 更新为本地解析结果
                            if (commandId != null) {
                                commandRecordService.updateAIResult(commandId, fallbackResponse, "local-fallback");
                            }
                            
                            return processAIResponse(fallbackResponse, sessionId, history, commandId);
                        }
                    }
                } catch (Exception e) {
                    log.warn("解析 intent 字段失败: {}", e.getMessage());
                }
            }

            conversationService.addMessage(sessionId, "assistant", aiResponse.toString());

            return processAIResponse(aiResponse, sessionId, history, commandId);

        } catch (Exception e) {
            log.error("处理文本命令失败", e);
            
            // 更新执行状态为失败
            if (commandId != null) {
                commandRecordService.updateExecutionStatus(commandId, 
                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                    null, e.getMessage());
            }
            
            TextResponse response = new TextResponse();
            response.setSuccess(false);
            response.setMessage("处理失败: " + e.getMessage());
            return response;
        }
    }

    /**
     * 本地简单指令解析
     * 支持基本的设备控制指令，不依赖AI服务
     */
    private JsonObject parseLocalCommand(String text) {
        String lowerText = text.toLowerCase().trim();
        
        if (log.isDebugEnabled()) {
            log.debug("本地解析 - 输入文本: '{}'", text);
            log.debug("本地解析 - 处理后文本: '{}'", lowerText);
            log.debug("本地解析 - 包含'灯': {}", lowerText.contains("灯"));
            log.debug("本地解析 - 包含'打开': {}", lowerText.contains("打开"));
        }
        
        JsonObject result = new JsonObject();
        result.addProperty("confidence", 0.9);
        
        // 设备类型映射
        String deviceType = null;
        String deviceName = null;
        String action = null;
        JsonObject parameters = new JsonObject();
        
        // 解析设备类型 - 注意：必须优先匹配更具体的设备类型
        // 照明系统 - 按特异性从高到低排序
        if (lowerText.contains("灯带") || lowerText.contains("灯条")) {
            log.info("本地解析 - 匹配到灯带");
            deviceType = "light_strip";
            deviceName = "灯带";
        } else if (lowerText.contains("台灯") || lowerText.contains("书桌灯")) {
            log.info("本地解析 - 匹配到台灯");
            deviceType = "desk_lamp";
            deviceName = "台灯";
        } else if (lowerText.contains("落地灯") || lowerText.contains("立灯")) {
            log.info("本地解析 - 匹配到落地灯");
            deviceType = "floor_lamp";
            deviceName = "落地灯";
        } else if (lowerText.contains("氛围灯") || lowerText.contains("彩灯")) {
            log.info("本地解析 - 匹配到氛围灯");
            deviceType = "ambilight";
            deviceName = "氛围灯";
        } else if (lowerText.contains("顶灯") || lowerText.contains("吊灯")) {
            log.info("本地解析 - 匹配到顶灯");
            deviceType = "ceiling_light";
            deviceName = "顶灯";
        } else if (lowerText.contains("空调") || lowerText.contains("冷气")) {
            log.info("本地解析 - 匹配到空调");
            deviceType = "air_conditioner";
            deviceName = "空调";
        } else if (lowerText.contains("灯") || lowerText.contains("灯光")) {
            // 只有当没有匹配到具体灯类型时，才使用默认的顶灯
            log.info("本地解析 - 匹配到通用灯，使用默认顶灯");
            deviceType = "ceiling_light";
            deviceName = "顶灯";
        } else if (lowerText.contains("电视") || lowerText.contains("tv")) {
            deviceType = "smart_tv";
            deviceName = "电视";
        } else if (lowerText.contains("窗帘")) {
            deviceType = "curtain";
            deviceName = "窗帘";
        } else if (lowerText.contains("音箱") || lowerText.contains("音响")) {
            deviceType = "smart_speaker";
            deviceName = "音箱";
        } else if (lowerText.contains("净化器") || lowerText.contains("空气净化")) {
            deviceType = "air_purifier";
            deviceName = "空气净化器";
        } else if (lowerText.contains("加湿器")) {
            deviceType = "humidifier";
            deviceName = "加湿器";
        } else if (lowerText.contains("洗衣机")) {
            deviceType = "washing_machine";
            deviceName = "洗衣机";
        } else if (lowerText.contains("冰箱")) {
            deviceType = "refrigerator";
            deviceName = "冰箱";
        } else if (lowerText.contains("门锁") || lowerText.contains("智能锁")) {
            deviceType = "smart_lock";
            deviceName = "智能门锁";
        } else if (lowerText.contains("摄像头") || lowerText.contains("监控")) {
            deviceType = "camera";
            deviceName = "摄像头";
        } else if (lowerText.contains("热水器")) {
            deviceType = "water_heater";
            deviceName = "热水器";
        } else if (lowerText.contains("咖啡机")) {
            deviceType = "coffee_maker";
            deviceName = "咖啡机";
        } else if (lowerText.contains("烤箱")) {
            deviceType = "smart_oven";
            deviceName = "烤箱";
        }
        
        if (deviceType == null) {
            System.out.println("[DEBUG] 本地解析 - 未匹配到设备类型，返回null");
            return null; // 无法本地解析
        }
        
        log.info("本地解析 - 设备类型: {}, 设备名称: {}", deviceType, deviceName);
        
        // 先解析参数（温度、亮度等）
        boolean hasTempParam = false;
        boolean hasBrightnessParam = false;
        
        // 解析温度参数 - 支持 "度"、"°"、"摄氏度" 以及 "调到XX" 格式
        if (lowerText.contains("度") || lowerText.contains("°") || lowerText.contains("摄氏度") || 
            lowerText.contains("调到") || lowerText.contains("设为") || lowerText.contains("设置")) {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+)");
            java.util.regex.Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                int temp = Integer.parseInt(matcher.group(1));
                if (temp >= 16 && temp <= 32) {
                    parameters.addProperty("temp", temp);
                    hasTempParam = true;
                    log.info("本地解析 - 提取到温度: {}°C", temp);
                }
            }
        }
        
        // 解析亮度参数
        if (lowerText.contains("亮度")) {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+)");
            java.util.regex.Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                int brightness = Integer.parseInt(matcher.group(1));
                if (brightness >= 0 && brightness <= 100) {
                    parameters.addProperty("brightness", brightness);
                    hasBrightnessParam = true;
                }
            }
        }
        
        // 判断操作类型
        // 优先检查是否是属性调节操作
        if (hasTempParam || hasBrightnessParam || 
            lowerText.contains("调到") || lowerText.contains("设为") || lowerText.contains("设置")) {
            action = "setProperty";
            log.info("本地解析 - 匹配到属性调节操作: setProperty");
        } else if (lowerText.contains("打开") || lowerText.contains("开启") || lowerText.contains("启动")) {
            action = "turnOn";
            log.info("本地解析 - 匹配到打开操作: turnOn");
        } else if (lowerText.contains("关闭") || lowerText.contains("关掉") || lowerText.contains("停止")) {
            action = "turnOff";
            log.info("本地解析 - 匹配到关闭操作: turnOff");
        } else if (lowerText.contains("切换")) {
            action = "toggle";
            log.info("本地解析 - 匹配到切换操作: toggle");
        } else {
            action = "turnOn"; // 默认操作
            log.info("本地解析 - 使用默认操作: turnOn");
        }
        
        result.addProperty("intent", "device_control");
        result.addProperty("deviceType", deviceType);
        result.addProperty("action", action);
        result.add("parameters", parameters);
        
        // 生成更自然、多样化的响应消息
        String responseMessage = generateNaturalResponse(deviceName, action, deviceType);
        result.addProperty("message", responseMessage);
        
        System.out.println("[DEBUG] 本地解析 - 成功解析: intent=device_control, deviceType=" + deviceType + ", action=" + action);
        
        return result;
    }

    /**
     * 生成自然、多样化的设备控制响应消息
     */
    private String generateNaturalResponse(String deviceName, String action, String deviceType) {
        java.util.Random random = new java.util.Random();
        
        // 打开设备的响应模板
        String[] turnOnResponses = {
            "{device}已开启，希望您使用愉快",
            "{device}已经为您打开了",
            "好的，{device}已启动",
            "{device}开启成功",
            "已为您打开{device}",
            "{device}现在处于开启状态"
        };
        
        // 关闭设备的响应模板
        String[] turnOffResponses = {
            "{device}已关闭",
            "{device}已经为您关掉了",
            "好的，{device}已关闭",
            "{device}关闭成功",
            "已为您关闭{device}",
            "{device}现在处于关闭状态"
        };
        
        // 特殊设备的个性化响应
        if ("air_conditioner".equals(deviceType)) {
            if ("turnOn".equals(action)) {
                String[] acOnResponses = {
                    "空调已开启，正在为您调节室温",
                    "空调启动了，稍等一下就会凉快起来",
                    "好的，空调已打开，正在制冷中",
                    "空调开启成功，享受清凉吧"
                };
                return acOnResponses[random.nextInt(acOnResponses.length)].replace("{device}", deviceName);
            } else {
                String[] acOffResponses = {
                    "空调已关闭，节约能源从我做起",
                    "空调关掉了，需要时再叫我",
                    "好的，空调已停止运行"
                };
                return acOffResponses[random.nextInt(acOffResponses.length)].replace("{device}", deviceName);
            }
        }
        
        // 照明设备的个性化响应
        if (deviceType.contains("light") || deviceType.contains("lamp")) {
            if ("turnOn".equals(action)) {
                String[] lightOnResponses = {
                    "灯已点亮，希望光线让您满意",
                    "灯光已开启，房间亮起来了",
                    "好的，灯已打开",
                    "已为您开灯"
                };
                return lightOnResponses[random.nextInt(lightOnResponses.length)].replace("{device}", deviceName);
            } else {
                String[] lightOffResponses = {
                    "灯已熄灭，祝您休息愉快",
                    "灯光已关闭",
                    "好的，灯已关掉",
                    "已为您关灯"
                };
                return lightOffResponses[random.nextInt(lightOffResponses.length)].replace("{device}", deviceName);
            }
        }
        
        // 窗帘的个性化响应
        if ("curtain".equals(deviceType)) {
            if ("turnOn".equals(action) || "open".equals(action)) {
                String[] curtainOpenResponses = {
                    "窗帘已拉开，阳光照进来了",
                    "窗帘打开了，享受美好景色吧",
                    "好的，窗帘已开启"
                };
                return curtainOpenResponses[random.nextInt(curtainOpenResponses.length)].replace("{device}", deviceName);
            } else {
                String[] curtainCloseResponses = {
                    "窗帘已拉上，保护您的隐私",
                    "窗帘关闭了，营造私密空间",
                    "好的，窗帘已关好"
                };
                return curtainCloseResponses[random.nextInt(curtainCloseResponses.length)].replace("{device}", deviceName);
            }
        }
        
        // 电视的个性化响应
        if ("smart_tv".equals(deviceType)) {
            if ("turnOn".equals(action)) {
                String[] tvOnResponses = {
                    "电视已开启，享受精彩节目吧",
                    "电视打开了，想看什么节目",
                    "好的，电视已启动"
                };
                return tvOnResponses[random.nextInt(tvOnResponses.length)].replace("{device}", deviceName);
            } else {
                String[] tvOffResponses = {
                    "电视已关闭，休息一下眼睛吧",
                    "电视关掉了，做些其他事情吧",
                    "好的，电视已关闭"
                };
                return tvOffResponses[random.nextInt(tvOffResponses.length)].replace("{device}", deviceName);
            }
        }
        
        // 音箱的个性化响应
        if ("smart_speaker".equals(deviceType)) {
            if ("turnOn".equals(action)) {
                String[] speakerOnResponses = {
                    "音箱已开启，来点音乐怎么样",
                    "音响打开了，准备好聆听了吗",
                    "好的，音箱已启动"
                };
                return speakerOnResponses[random.nextInt(speakerOnResponses.length)].replace("{device}", deviceName);
            } else {
                String[] speakerOffResponses = {
                    "音箱已关闭，享受宁静时光",
                    "音响关掉了，需要安静的时候到了",
                    "好的，音箱已关闭"
                };
                return speakerOffResponses[random.nextInt(speakerOffResponses.length)].replace("{device}", deviceName);
            }
        }
        
        // setProperty 操作的响应（属性调整）
        if ("setProperty".equals(action)) {
            // 空调温度调节
            if ("air_conditioner".equals(deviceType)) {
                String[] acTempResponses = {
                    "温度已调节，马上就能感受到变化",
                    "空调温度设置好了，正在为您调节",
                    "温度调整完成，稍等一下就会舒适了",
                    "已按您的要求调节温度"
                };
                return acTempResponses[random.nextInt(acTempResponses.length)];
            }
            // 灯光亮度调节
            if (deviceType.contains("light") || deviceType.contains("lamp")) {
                String[] lightBrightnessResponses = {
                    "亮度已调节，希望这个光线让您满意",
                    "灯光亮度调整好了",
                    "已为您调节灯光亮度",
                    "光线已按您的要求调整"
                };
                return lightBrightnessResponses[random.nextInt(lightBrightnessResponses.length)];
            }
            // 窗帘开合度调节
            if ("curtain".equals(deviceType)) {
                String[] curtainAdjustResponses = {
                    "窗帘位置已调整",
                    "窗帘开合度已调节好",
                    "已为您调整窗帘",
                    "窗帘已按您的要求调整"
                };
                return curtainAdjustResponses[random.nextInt(curtainAdjustResponses.length)];
            }
            // 音箱音量调节
            if ("smart_speaker".equals(deviceType)) {
                String[] volumeAdjustResponses = {
                    "音量已调节",
                    "声音大小已调整",
                    "已为您调节音量",
                    "音量已按您的要求设置"
                };
                return volumeAdjustResponses[random.nextInt(volumeAdjustResponses.length)];
            }
            // 通用属性调整响应
            String[] setPropertyResponses = {
                "{device}已按您的要求调整",
                "{device}设置完成",
                "已为您调节{device}",
                "{device}参数已调整"
            };
            return setPropertyResponses[random.nextInt(setPropertyResponses.length)].replace("{device}", deviceName);
        }
        
        // 默认响应
        String[] responses = "turnOn".equals(action) ? turnOnResponses : turnOffResponses;
        return responses[random.nextInt(responses.length)].replace("{device}", deviceName);
    }

    private TextResponse processAIResponse(JsonObject aiResponse, String sessionId, JsonArray history, Long commandId) {
        // 设置执行开始时间
        if (commandId != null) {
            commandRecordService.setExecutedAt(commandId);
        }
        
        TextResponse response = new TextResponse();
        
        // 安全地获取 message
        String message = "未知响应";
        if (aiResponse.has("message") && !aiResponse.get("message").isJsonNull()) {
            try {
                message = aiResponse.get("message").getAsString();
            } catch (Exception e) {
                log.warn("解析 message 字段失败: {}", e.getMessage());
            }
        }
        response.setResponse(message);
        
        // 安全地获取 confidence
        double confidence = 0.0;
        if (aiResponse.has("confidence") && !aiResponse.get("confidence").isJsonNull()) {
            try {
                confidence = aiResponse.get("confidence").getAsDouble();
            } catch (Exception e) {
                log.warn("解析 confidence 字段失败: {}", e.getMessage());
            }
        }
        response.setSuccess(confidence > 0.3);

        // 安全地获取 intent
        String intent = "chat";
        if (aiResponse.has("intent") && !aiResponse.get("intent").isJsonNull()) {
            try {
                intent = aiResponse.get("intent").getAsString();
            } catch (Exception e) {
                log.warn("解析 intent 字段失败: {}", e.getMessage());
            }
        }

        log.info("AI 响应 - 意图: {}, 置信度: {}, 消息: {}", intent, confidence, message);

        switch (intent) {
            case "device_control":
                handleDeviceControl(aiResponse, response, history, commandId);
                break;
            case "scene_control":
                handleSceneControl(aiResponse, response, commandId);
                break;
            case "query_status":
                handleQueryStatus(response, commandId);
                break;
            case "chat":
                response.setSuccess(true);
                response.setMessage(aiResponse.get("message").getAsString());
                // 更新指令状态为成功
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.SUCCESS, 
                        message, null);
                }
                break;
            case "ambiguous":
                response.setSuccess(false);
                response.setMessage("抱歉，我不太理解您的意思。能否再详细说明一下？");
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "指令不明确");
                }
                break;
            default:
                response.setSuccess(false);
                response.setMessage("无法识别的指令");
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "无法识别的指令");
                }
        }

        return response;
    }

    private void handleDeviceControl(JsonObject aiResponse, TextResponse response, JsonArray history, Long commandId) {
        String targetDeviceId = null;
        String finalDeviceName = null;
        String finalDeviceType = null;
        String action = "";
        JsonObject parameters = new JsonObject();
        
        try {
            log.info("开始处理设备控制 - AI响应: {}", aiResponse);
            
            // 安全地获取 deviceType
            String deviceType = null;
            if (aiResponse.has("deviceType") && !aiResponse.get("deviceType").isJsonNull()) {
                try {
                    deviceType = aiResponse.get("deviceType").getAsString();
                } catch (Exception e) {
                    log.error("解析 deviceType 失败: {}", e.getMessage());
                    response.setSuccess(false);
                    response.setMessage("设备控制失败: deviceType 格式错误");
                    // 更新指令状态为失败
                    if (commandId != null) {
                        commandRecordService.updateExecutionStatus(commandId, 
                            com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                            null, "deviceType 格式错误");
                    }
                    return;
                }
            } else {
                log.error("AI 响应缺少 deviceType 字段");
                response.setSuccess(false);
                response.setMessage("设备控制失败: 缺少 deviceType");
                // 更新指令状态为失败
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "缺少 deviceType");
                }
                return;
            }
            
            action = aiResponse.has("action") && !aiResponse.get("action").isJsonNull() ? aiResponse.get("action").getAsString() : "";
            
            log.info("设备类型: {}, 操作: {}", deviceType, action);
            
            if (action == null || action.trim().isEmpty()) {
                log.warn("AI返回的action为空，根据设备类型推断默认action");
                action = "toggle";
                log.info("使用默认action: {}", action);
            }
            
            if (aiResponse.has("parameters")) {
                try {
                    parameters = aiResponse.getAsJsonObject("parameters");
                } catch (ClassCastException e) {
                    log.warn("parameters不是JsonObject类型，创建空对象: {}", e.getMessage());
                    parameters = new JsonObject();
                }
            }
            
            // 标记是否是新创建的设备
            boolean isNewDevice = false;

            Map<String, JsonObject> allDevices = mqttMessageHandler.getAllDeviceStatuses();
            log.info("MQTT缓存中的设备数量: {}", allDevices.size());
            log.info("MQTT缓存中的设备: {}", allDevices.keySet());
            
            // 打印每个设备的详细信息以便调试
            for (Map.Entry<String, JsonObject> entry : allDevices.entrySet()) {
                JsonObject device = entry.getValue();
                String deviceTypeInCache = device.has("type") && !device.get("type").isJsonNull() 
                    ? device.get("type").getAsString() : "null";
                String deviceNameInCache = device.has("name") && !device.get("name").isJsonNull() 
                    ? device.get("name").getAsString() : "null";
                log.info("MQTT缓存设备详情 - ID: {}, 类型: {}, 名称: {}", entry.getKey(), deviceTypeInCache, deviceNameInCache);
            }
            
            String deviceName = null;

            if (aiResponse.has("deviceId") && !aiResponse.get("deviceId").isJsonNull()) {
                targetDeviceId = aiResponse.get("deviceId").getAsString();
                log.info("AI返回了设备ID: {}", targetDeviceId);
            } else {
                String mappedDeviceType = mapDeviceType(deviceType);
                log.info("查找设备 - AI返回类型: {}, 映射后类型: {}", deviceType, mappedDeviceType);
                
                // 先从MQTT缓存中查找
                for (Map.Entry<String, JsonObject> entry : allDevices.entrySet()) {
                    JsonObject device = entry.getValue();
                    if (device.has("type") && !device.get("type").isJsonNull()) {
                        String typeInCache = device.get("type").getAsString();
                        if (typeInCache.equals(mappedDeviceType)) {
                            targetDeviceId = entry.getKey();
                            deviceName = device.has("name") && !device.get("name").isJsonNull() 
                                ? device.get("name").getAsString() : deviceType;
                            log.info("从MQTT缓存找到匹配设备 - ID: {}, 类型: {}", targetDeviceId, mappedDeviceType);
                            break;
                        }
                    }
                }

                // 如果MQTT缓存中没有找到，从数据库中查找
                if (targetDeviceId == null) {
                    log.info("MQTT缓存中未找到设备，从数据库中查找类型: {}", mappedDeviceType);
                    var devices = deviceService.getDevicesByType(mappedDeviceType);
                    log.info("数据库中找到的设备数量: {}", devices.size());
                    
                    // 打印数据库中所有设备的信息以便调试
                    var allDbDevices = deviceService.getAllDevices();
                    log.info("数据库中所有设备数量: {}", allDbDevices.size());
                    for (var dbDevice : allDbDevices) {
                        log.info("数据库设备 - ID: {}, 类型: {}, 名称: {}", 
                            dbDevice.getId(), dbDevice.getType(), dbDevice.getName());
                    }
                    
                    if (!devices.isEmpty()) {
                        var device = devices.get(0);
                        targetDeviceId = device.getId();
                        deviceName = device.getName();
                        log.info("从数据库找到匹配设备 - ID: {}, 类型: {}", targetDeviceId, mappedDeviceType);
                    } else {
                        log.warn("数据库中也没有找到类型为 {} 的设备，自动创建设备", mappedDeviceType);
                        
                        String defaultDeviceName = getDefaultDeviceName(mappedDeviceType);
                        String newDeviceId = mappedDeviceType + "_" + System.currentTimeMillis();
                        
                        try {
                            // 计算自动排列位置
                            JsonObject position = calculateAutoPosition();
                            log.info("📍 为新设备计算位置: x={}, y={}", position.get("x").getAsInt(), position.get("y").getAsInt());
                            
                            Device newDevice = new Device();
                            newDevice.setId(newDeviceId);
                            newDevice.setName(defaultDeviceName);
                            newDevice.setType(mappedDeviceType);
                            newDevice.setCreatedAt(java.time.LocalDateTime.now());
                            
                            // 设置设备位置
                            java.util.Map<String, Double> positionMap = new java.util.HashMap<>();
                            positionMap.put("x", position.get("x").getAsDouble());
                            positionMap.put("y", position.get("y").getAsDouble());
                            newDevice.setPosition(positionMap);
                            
                            Device createdDevice = deviceService.createDevice(newDevice);
                            targetDeviceId = createdDevice.getId();
                            deviceName = createdDevice.getName();
                            
                            log.info("✅ 自动创建设备成功 - ID: {}, 名称: {}, 类型: {}, 位置: ({}, {})", 
                                    targetDeviceId, deviceName, mappedDeviceType, 
                                    position.get("x").getAsInt(), position.get("y").getAsInt());
                            
                            // 标记为新创建的设备
                            isNewDevice = true;
                            
                            boolean shouldAutoStart = "turnOn".equals(action);
                            mqttService.publishDeviceCreate(newDeviceId, mappedDeviceType, defaultDeviceName, shouldAutoStart, position);
                            
                            // 等待设备在家电平台创建完成
                            log.info("⏳ 等待设备在家电平台创建完成...");
                            try {
                                Thread.sleep(800); // 等待800ms，给家电平台足够时间创建设备
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            
                        } catch (Exception e) {
                            log.error("❌ 自动创建设备失败: {}", e.getMessage(), e);
                            response.setSuccess(false);
                            response.setMessage("创建设备失败: " + e.getMessage());
                            // 更新指令状态为失败
                            if (commandId != null) {
                                commandRecordService.updateExecutionStatus(commandId, 
                                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                                    null, "创建设备失败: " + e.getMessage());
                            }
                            return;
                        }
                    }
                }
            }

            log.info("最终设备ID: {}, 设备名称: {}", targetDeviceId, deviceName);

            if (targetDeviceId != null) {
                finalDeviceName = deviceName != null ? deviceName : deviceType;
                finalDeviceType = mapDeviceType(deviceType);
                
                // 更新指令记录的设备信息
                if (commandId != null) {
                    JsonObject deviceInfo = new JsonObject();
                    deviceInfo.addProperty("deviceId", targetDeviceId);
                    deviceInfo.addProperty("deviceType", finalDeviceType);
                    deviceInfo.addProperty("action", action);
                    deviceInfo.add("parameters", parameters);
                    commandRecordService.updateAIResult(commandId, deviceInfo, null);
                }
                
                if (!parentControlService.isUserWithinTimeLimit(null)) {
                    response.setSuccess(false);
                    response.setMessage("当前时间不允许控制设备");
                    log.warn("用户超出时间限制，无法控制设备");
                    // 更新指令状态为拒绝
                    if (commandId != null) {
                        commandRecordService.updateExecutionStatus(commandId, 
                            com.smarthome.model.entity.CommandRecord.ExecutionStatus.REJECTED, 
                            null, "当前时间不允许控制设备");
                    }
                    return;
                }

                if (!parentControlService.canUserControlDevice(null, targetDeviceId, finalDeviceType)) {
                    response.setSuccess(false);
                    response.setMessage("家长控制阻止了此操作");
                    log.warn("家长控制阻止了设备控制 - 设备ID: {}", targetDeviceId);
                    // 更新指令状态为拒绝
                    if (commandId != null) {
                        commandRecordService.updateExecutionStatus(commandId, 
                            com.smarthome.model.entity.CommandRecord.ExecutionStatus.REJECTED, 
                            null, "家长控制阻止了此操作");
                    }
                    return;
                }

                // 获取设备变更前的状态
                JsonObject previousDeviceState = mqttMessageHandler.getDeviceStatus(targetDeviceId);
                String previousStatus = previousDeviceState != null && previousDeviceState.has("status") 
                    ? previousDeviceState.get("status").getAsString() : "unknown";
                JsonObject previousProperties = previousDeviceState != null && previousDeviceState.has("properties")
                    ? previousDeviceState.getAsJsonObject("properties") : new JsonObject();

                // 发送设备创建消息到家电平台，确保设备存在
                if (!isNewDevice) {
                    log.info("🔄 发送设备创建消息到家电平台，确保设备同步: {}", targetDeviceId);
                    mqttService.publishDeviceCreate(targetDeviceId, finalDeviceType, finalDeviceName, false);
                    try {
                        Thread.sleep(300); // 等待300ms，给家电平台时间创建设备
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }

                // 如果是新创建的设备且操作是打开，家电平台会自动启动，不需要再发送控制命令
                if (isNewDevice && "turnOn".equals(action)) {
                    log.info("✅ 新设备已设置自动启动，跳过发送控制命令");
                    response.setSuccess(true);
                    response.setMessage(aiResponse.get("message").getAsString());
                    
                    Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                    Map<String, Object> paramsMap = gson.fromJson(parameters, mapType);
                    
                    deviceLogService.logDeviceOperation(
                            targetDeviceId, 
                            finalDeviceName, 
                            action, 
                            paramsMap, 
                            "success", 
                            null, 
                            "system"
                    );
                    
                    // 更新指令状态为成功
                    if (commandId != null) {
                        commandRecordService.updateExecutionStatus(commandId, 
                            com.smarthome.model.entity.CommandRecord.ExecutionStatus.SUCCESS, 
                            response.getMessage(), null);
                    }
                    return;
                }

                mqttService.sendCommand(targetDeviceId, action, parameters);
                response.setSuccess(true);

                if (aiResponse.has("message") && !aiResponse.get("message").isJsonNull()) {
                    response.setMessage(aiResponse.get("message").getAsString());
                } else {
                    response.setMessage("设备控制成功");
                }

                log.info("设备控制成功 - 设备ID: {}, 操作: {}, 参数: {}", targetDeviceId, action, parameters);

                // 等待一小段时间获取设备新状态
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                // 添加设备状态到响应
                JsonObject currentDeviceState = null;
                try {
                    DeviceStatus deviceStatus = new DeviceStatus();
                    deviceStatus.setDeviceId(targetDeviceId);
                    deviceStatus.setDeviceName(finalDeviceName);

                    // 从 MQTT 缓存获取最新设备状态
                    currentDeviceState = mqttMessageHandler.getDeviceStatus(targetDeviceId);
                    if (currentDeviceState != null) {
                        String currentStatus = currentDeviceState.has("status") && !currentDeviceState.get("status").isJsonNull()
                            ? currentDeviceState.get("status").getAsString() : "unknown";
                        deviceStatus.setStatus(currentStatus);

                        if (currentDeviceState.has("properties") && !currentDeviceState.get("properties").isJsonNull()) {
                            try {
                                Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                                Map<String, Object> properties = gson.fromJson(currentDeviceState.get("properties"), mapType);
                                deviceStatus.setProperties(properties);
                            } catch (Exception e) {
                                log.warn("解析设备属性失败: {}", e.getMessage());
                                deviceStatus.setProperties(null);
                            }
                        }
                    } else {
                        deviceStatus.setStatus("unknown");
                    }

                    response.setDeviceStatuses(new DeviceStatus[]{deviceStatus});
                    log.info("添加设备状态到响应: {}", deviceStatus);
                    
                    // 更新设备响应到指令记录
                    if (commandId != null) {
                        commandRecordService.updateDeviceResponse(commandId, 
                            currentDeviceState != null ? currentDeviceState.toString() : null, 
                            currentDeviceState);
                    }
                } catch (Exception e) {
                    log.warn("获取设备状态失败: {}", e.getMessage());
                }

                Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                Map<String, Object> paramsMap = gson.fromJson(parameters, mapType);

                deviceLogService.logDeviceOperation(
                        targetDeviceId,
                        finalDeviceName,
                        action,
                        paramsMap,
                        "success",
                        null,
                        "system"
                );
                
                // 记录设备状态变更
                if (currentDeviceState != null) {
                    String currentStatus = currentDeviceState.has("status") 
                        ? currentDeviceState.get("status").getAsString() : "unknown";
                    JsonObject currentProperties = currentDeviceState.has("properties")
                        ? currentDeviceState.getAsJsonObject("properties") : new JsonObject();
                    
                    commandRecordService.recordDeviceStatusChange(
                        targetDeviceId, finalDeviceName, finalDeviceType,
                        currentStatus, previousStatus,
                        currentProperties, previousProperties,
                        DeviceStatusHistory.ChangeReason.COMMAND,
                        commandId, "system"
                    );
                }
                
                // 更新指令状态为成功
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.SUCCESS, 
                        response.getMessage(), null);
                }
            } else {
                response.setSuccess(false);
                response.setMessage("未找到指定的设备: " + deviceType);
                log.warn("未找到设备类型: {} (映射后: {}), 可用设备: {}", deviceType, mapDeviceType(deviceType), allDevices.keySet());
                // 更新指令状态为失败
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "未找到指定的设备: " + deviceType);
                }
            }

        } catch (Exception e) {
            log.error("设备控制失败", e);
            response.setSuccess(false);
            response.setMessage("设备控制失败: " + e.getMessage());
            // 更新指令状态为失败
            if (commandId != null) {
                commandRecordService.updateExecutionStatus(commandId, 
                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                    null, e.getMessage());
            }
        }
    }

    private String mapDeviceType(String aiDeviceType) {
        switch (aiDeviceType) {
            case "ac":
            case "air_conditioner":
            case "air_conditioners":
                return "air_conditioner";
            case "tv":
            case "television":
            case "televisions":
            case "smart_tv":
                return "smart_tv";
            // 灯带 - 独立类型
            case "light_strip":
            case "light_strips":
            case "灯带":
            case "灯条":
                return "light_strip";
            // 氛围灯 - 独立类型
            case "ambilight":
            case "氛围灯":
                return "ambilight";
            // 台灯 - 独立类型
            case "desk_lamp":
            case "desk_lamps":
            case "台灯":
            case "书桌灯":
                return "desk_lamp";
            // 落地灯 - 独立类型
            case "floor_lamp":
            case "floor_lamps":
            case "落地灯":
            case "立灯":
                return "floor_lamp";
            // 普通灯/灯光 - 通用类型
            case "light":
            case "lights":
            case "灯":
            case "灯光":
            case "电灯":
                return "light";
            // 顶灯/吊灯 - 独立类型
            case "ceiling_light":
            case "ceiling_lights":
            case "智能顶灯":
            case "顶灯":
            case "吊灯":
                return "ceiling_light";
            case "curtain":
            case "curtains":
            case "窗帘":
                return "curtain";
            case "washing_machine":
            case "washing_machines":
            case "洗衣机":
                return "washing_machine";
            case "refrigerator":
            case "refrigerators":
            case "冰箱":
                return "refrigerator";
            case "robot_vacuum":
            case "robot_vacuums":
            case "扫地机器人":
            case "扫地机":
                return "robot_vacuum";
            case "smart_lock":
            case "smart_locks":
            case "智能门锁":
            case "门锁":
                return "smart_lock";
            case "smart_speaker":
            case "smart_speakers":
            case "智能音箱":
            case "音箱":
            case "音响":
                return "smart_speaker";
            default:
                return aiDeviceType;
        }
    }

    private void handleSceneControl(JsonObject aiResponse, TextResponse response, Long commandId) {
        try {
            if (!aiResponse.has("sceneId") || aiResponse.get("sceneId").isJsonNull()) {
                log.warn("AI 响应中缺少 sceneId 字段");
                response.setSuccess(false);
                response.setMessage("场景ID缺失");
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "场景ID缺失");
                }
                return;
            }

            String sceneId = null;
            try {
                sceneId = aiResponse.get("sceneId").getAsString();
            } catch (Exception e) {
                log.error("解析 sceneId 失败: {}", e.getMessage());
                response.setSuccess(false);
                response.setMessage("场景ID格式错误");
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "场景ID格式错误");
                }
                return;
            }
            
            if (sceneId == null || sceneId.trim().isEmpty()) {
                log.warn("AI 响应中 sceneId 为空，可能是错误识别");
                response.setSuccess(false);
                response.setMessage("场景ID为空，请明确指定场景名称");
                if (commandId != null) {
                    commandRecordService.updateExecutionStatus(commandId, 
                        com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                        null, "场景ID为空");
                }
                return;
            }
            
            String sceneName = sceneId;
            if (aiResponse.has("sceneName") && !aiResponse.get("sceneName").isJsonNull()) {
                try {
                    sceneName = aiResponse.get("sceneName").getAsString();
                } catch (Exception e) {
                    log.warn("解析 sceneName 失败: {}", e.getMessage());
                }
            }

            sceneService.executeScene(sceneId);
            response.setSuccess(true);
            response.setMessage("场景执行成功: " + sceneName);
            log.info("场景执行成功: {}", sceneId);
            
            // 更新指令状态为成功
            if (commandId != null) {
                commandRecordService.updateExecutionStatus(commandId, 
                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.SUCCESS, 
                    response.getMessage(), null);
            }

        } catch (Exception e) {
            log.error("场景控制失败", e);
            response.setSuccess(false);
            response.setMessage("场景执行失败: " + e.getMessage());
            if (commandId != null) {
                commandRecordService.updateExecutionStatus(commandId, 
                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                    null, e.getMessage());
            }
        }
    }

    private void handleQueryStatus(TextResponse response, Long commandId) {
        try {
            Map<String, JsonObject> allDevices = mqttMessageHandler.getAllDeviceStatuses();
            List<DeviceStatus> deviceStatuses = new ArrayList<>();

            for (Map.Entry<String, JsonObject> entry : allDevices.entrySet()) {
                try {
                    JsonObject device = entry.getValue();
                    DeviceStatus status = new DeviceStatus();
                    status.setDeviceId(entry.getKey());
                    
                    // 安全地获取设备名称
                    String deviceName = "未知设备";
                    if (device.has("name") && !device.get("name").isJsonNull()) {
                        try {
                            deviceName = device.get("name").getAsString();
                        } catch (Exception e) {
                            log.warn("解析设备名称失败: {}", e.getMessage());
                        }
                    }
                    status.setDeviceName(deviceName);
                    
                    // 安全地获取设备状态
                    String deviceStatus = "unknown";
                    if (device.has("status") && !device.get("status").isJsonNull()) {
                        try {
                            deviceStatus = device.get("status").getAsString();
                        } catch (Exception e) {
                            log.warn("解析设备状态失败: {}", e.getMessage());
                        }
                    }
                    status.setStatus(deviceStatus);
                    
                    // 安全地获取设备属性
                    if (device.has("properties") && !device.get("properties").isJsonNull()) {
                        try {
                            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                            Map<String, Object> properties = gson.fromJson(device.get("properties"), mapType);
                            status.setProperties(properties);
                        } catch (Exception e) {
                            log.warn("解析设备属性失败: {}", e.getMessage());
                            status.setProperties(null);
                        }
                    } else {
                        status.setProperties(null);
                    }
                    
                    deviceStatuses.add(status);
                } catch (Exception e) {
                    log.error("处理设备状态失败: {}", e.getMessage());
                }
            }

            response.setDeviceStatuses(deviceStatuses.toArray(new DeviceStatus[0]));
            
            // 更新指令状态为成功
            if (commandId != null) {
                commandRecordService.updateExecutionStatus(commandId, 
                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.SUCCESS, 
                    "查询设备状态成功", null);
            }

        } catch (Exception e) {
            log.error("查询设备状态失败", e);
            if (commandId != null) {
                commandRecordService.updateExecutionStatus(commandId, 
                    com.smarthome.model.entity.CommandRecord.ExecutionStatus.FAILED, 
                    null, e.getMessage());
            }
        }
    }

    /**
     * 计算新设备的自动排列位置
     * 使用网格布局，避免设备重叠
     */
    private JsonObject calculateAutoPosition() {
        // 画布尺寸和网格设置
        final int CANVAS_WIDTH = 800;
        final int CANVAS_HEIGHT = 600;
        final int DEVICE_WIDTH = 80;
        final int DEVICE_HEIGHT = 80;
        final int GAP = 20;
        final int START_X = 50;
        final int START_Y = 50;
        
        // 获取所有现有设备
        var allDevices = deviceService.getAllDevices();
        
        // 如果没有设备，从起始位置开始
        if (allDevices.isEmpty()) {
            JsonObject position = new JsonObject();
            position.addProperty("x", START_X);
            position.addProperty("y", START_Y);
            return position;
        }
        
        // 计算网格列数
        int cols = (CANVAS_WIDTH - 100) / (DEVICE_WIDTH + GAP);
        
        // 尝试找到一个不重叠的位置
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < cols; col++) {
                int x = START_X + col * (DEVICE_WIDTH + GAP);
                int y = START_Y + row * (DEVICE_HEIGHT + GAP);
                
                // 检查这个位置是否与现有设备重叠
                boolean isOverlapping = false;
                for (var device : allDevices) {
                    var devicePos = device.getPosition();
                    if (devicePos != null && devicePos.containsKey("x") && devicePos.containsKey("y")) {
                        int deviceX = devicePos.get("x").intValue();
                        int deviceY = devicePos.get("y").intValue();
                        int dx = Math.abs(deviceX - x);
                        int dy = Math.abs(deviceY - y);
                        if (dx < DEVICE_WIDTH && dy < DEVICE_HEIGHT) {
                            isOverlapping = true;
                            break;
                        }
                    }
                }
                
                if (!isOverlapping) {
                    JsonObject position = new JsonObject();
                    position.addProperty("x", x);
                    position.addProperty("y", y);
                    return position;
                }
            }
        }
        
        // 如果找不到不重叠的位置，使用随机位置
        JsonObject position = new JsonObject();
        position.addProperty("x", START_X + (int)(Math.random() * (CANVAS_WIDTH - 150)));
        position.addProperty("y", START_Y + (int)(Math.random() * (CANVAS_HEIGHT - 150)));
        return position;
    }

    private String getDefaultDeviceName(String deviceType) {
        switch (deviceType) {
            case "air_conditioner":
                return "智能空调";
            case "ceiling_light":
                return "智能顶灯";
            case "light_strip":
                return "智能灯带";
            case "desk_lamp":
                return "智能台灯";
            case "curtain":
                return "智能窗帘";
            case "window_tint":
                return "智能变色玻璃";
            case "sleep_aid_lamp":
                return "智能床头呼吸灯";
            case "floor_strip":
                return "智能感应踢脚灯";
            case "ambilight":
                return "智能氛围灯";
            case "air_purifier":
                return "空气净化器";
            case "humidifier":
                return "加湿器";
            case "heater":
                return "电暖器";
            case "window_actuator":
                return "智能窗户开合器";
            case "air_monitor":
                return "空气质量监测仪";
            case "towel_heater":
                return "智能毛巾加热架";
            case "smart_lock":
                return "智能门锁";
            case "camera":
                return "智能摄像头";
            case "smoke_detector":
                return "烟雾探测器";
            case "motion_sensor":
                return "人体感应器";
            case "water_leak_sensor":
                return "水浸传感器";
            case "door_sensor":
                return "门磁传感器";
            case "smart_doorbell":
                return "智能可视门铃";
            case "smart_safe":
                return "智能保险箱";
            case "vibration_sensor":
                return "震动传感器";
            case "refrigerator":
                return "智能冰箱";
            case "water_heater":
                return "热水器";
            case "washing_machine":
                return "洗衣机";
            case "laundry_center":
                return "智能洗烘一体机";
            case "coffee_maker":
                return "智能咖啡机";
            case "smart_toilet":
                return "智能马桶";
            case "smart_oven":
                return "智能烤箱";
            case "smart_microwave":
                return "智能微波炉";
            case "dishwasher":
                return "智能洗碗机";
            case "smart_bike":
                return "智能健身车";
            case "robot_vacuum":
                return "扫地机器人";
            case "tv":
                return "智能电视";
            default:
                return "智能设备";
        }
    }

    public void clearConversation(String sessionId) {
        conversationService.clearConversation(sessionId);
    }
}
