# 中文本地化说明

## 概述
已将 Android app 的设备状态信息全部改为中文显示,提升用户体验。

## 修改内容

### 1. 设备状态翻译工具 (DeviceStateTranslator.kt)
创建了专门的翻译工具类,负责将英文的设备状态键值转换为中文:

**支持的状态键翻译:**
- status → 状态
- power → 电源
- brightness → 亮度
- temperature → 温度
- humidity → 湿度
- pm25 → PM2.5
- locked → 锁定状态
- motion_detected → 运动检测
- 等等...

**支持的状态值翻译:**
- on/off → 开启/关闭
- true/false → 是/否
- online/offline → 在线/离线
- running/stopped → 运行中/已停止
- locked/unlocked → 已锁定/已解锁
- 等等...

### 2. 设备控制界面 (LumoraDeviceControlScreen.kt)
- 设备状态信息使用 `DeviceStateTranslator` 进行中文翻译
- 状态显示采用左右布局,键名在左,值在右
- 添加了设备类型的中文显示
- 支持 38 种设备类型的中文名称

### 3. 设备列表界面 (LumoraDeviceListScreen.kt)
- 设备类型显示为中文名称
- 支持所有设备类型的翻译

### 4. 设备发现界面 (LumoraDeviceDiscoveryScreen.kt)
- 设备类型显示为中文名称
- 添加了设备运行状态的显示(运行中/未运行)
- 运行状态使用彩色标签显示,更加醒目

## 支持的设备类型

### 照明设备
- ceiling_light → 吊灯
- desk_lamp → 台灯
- light_strip → 灯带
- floor_strip → 地脚灯带
- sleep_aid_lamp → 助眠灯
- ambilight → 氛围灯

### 环境控制
- air_conditioner → 空调
- air_purifier → 空气净化器
- humidifier → 加湿器
- heater → 加热器
- air_monitor → 空气监测器

### 安防设备
- smart_lock → 智能锁
- camera → 摄像头
- smoke_detector → 烟雾探测器
- motion_sensor → 运动传感器
- door_sensor → 门窗传感器
- water_leak_sensor → 漏水传感器
- vibration_sensor → 震动传感器
- smart_doorbell → 智能门铃
- smart_safe → 智能保险箱

### 娱乐设备
- smart_tv → 智能电视
- smart_speaker → 智能音箱
- projector_screen → 投影幕布
- smart_mirror → 智能镜子

### 厨房设备
- refrigerator → 冰箱
- coffee_maker → 咖啡机
- smart_oven → 智能烤箱

### 浴室设备
- water_heater → 热水器
- smart_toilet → 智能马桶
- towel_heater → 毛巾加热器
- smart_bathtub → 智能浴缸

### 洗衣设备
- washing_machine → 洗衣机
- laundry_center → 洗衣中心

### 其他
- curtain → 窗帘
- window_tint → 智能调光玻璃
- window_actuator → 窗户执行器
- smart_bike → 智能单车

## 使用示例

### 设备状态显示
```kotlin
// 原始状态数据
val deviceState = mapOf(
    "status" to "on",
    "brightness" to 80,
    "temperature" to 25.5
)

// 翻译后显示
状态: 开启
亮度: 80%
温度: 25.5°C
```

### 设备类型显示
```kotlin
// 原始类型
device.type = "air_conditioner"

// 显示为
设备类型: 空调
```

## 扩展说明

如需添加新的翻译:

1. **添加状态键翻译**: 在 `DeviceStateTranslator.kt` 的 `keyTranslations` 中添加
2. **添加状态值翻译**: 在 `DeviceStateTranslator.kt` 的 `valueTranslations` 中添加
3. **添加设备类型翻译**: 在各界面的 `getDeviceTypeDisplayName()` 函数中添加

## 注意事项

- 所有翻译都是在客户端进行,不影响后端 API
- 数字值会自动添加适当的单位(%, °C 等)
- 未知的键值会保持原样显示
- 翻译逻辑集中管理,便于维护和扩展
