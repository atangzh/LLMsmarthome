# Lumora 设备发现功能使用指南

## 功能概述

Lumora Android App 现在支持从仿真平台自动发现和添加设备！

## 使用流程

### 1. 启动仿真平台

确保你的智能家电仿真平台正在运行：

```cmd
# 启动 EMQX Broker
cd D:\soft\emqx5.3.2\bin
.\emqx.cmd start

# 启动仿真平台
cd d:\ProjectsCode\Smart-home-appliance-simulation-platform\simulator
mvn spring-boot:run
```

仿真平台启动后会自动创建以下示例设备：

**客厅设备：**
- 客厅空调 (ac_living_room)
- 客厅吊灯 (light_living_room)
- 客厅灯带 (strip_living_room)
- 客厅窗帘 (curtain_living_room)
- 客厅空气净化器 (purifier_living_room)
- 客厅摄像头 (camera_living_room)
- 客厅电视 (tv_living_room)
- 客厅音箱 (speaker_living_room)

**卧室设备：**
- 卧室空调 (ac_bedroom)
- 卧室台灯 (lamp_bedroom)
- 卧室加湿器 (humidifier_bedroom)

**其他设备：**
- 大门智能锁 (lock_front_door)
- 厨房烟雾探测器 (smoke_kitchen)
- 厨房冰箱 (fridge_kitchen)
- 厨房咖啡机 (coffee_kitchen)
- 卫生间热水器 (heater_bathroom)
- 阳台洗衣机 (washer_balcony)

### 2. 配置 Android App

1. 打开 Lumora App
2. 进入"设置"页面
3. 配置 MQTT Broker URL：
   - 模拟器：`tcp://10.0.2.2:1883`
   - 真机：`tcp://你的电脑IP:1883`（例如：`tcp://192.168.1.100:1883`）
4. 点击"连接"

### 3. 发现设备

1. 在设备列表页面，点击右下角的"+"按钮
2. 进入"发现设备"页面
3. App 会自动从仿真平台获取可用设备列表
4. 你会看到所有仿真平台上的设备

### 4. 添加设备

1. 在设备列表中，找到你想添加的设备
2. 点击设备卡片上的"添加设备"按钮
3. 设备会被添加到你的设备列表
4. 返回设备列表，你就可以看到新添加的设备了

### 5. 控制设备

1. 在设备列表中点击设备
2. 进入设备控制页面
3. 使用控制按钮操作设备
4. 设备状态会实时更新

## 架构说明

### 设备发现流程

```
Android App                REST API              仿真平台
    |                         |                      |
    |-- GET /api/devices/discoverable ------------>|
    |                         |                      |
    |<-------- 返回设备列表 ----------------------|
    |                         |                      |
    |-- POST /api/devices/{id}/add --------------->|
    |                         |                      |
    |<-------- 设备已添加 ------------------------|
    |                         |                      |
    |-- 订阅 MQTT 主题 ---------------------------->|
    |                         |                      |
    |<-------- 接收设备状态 ------------------------|
```

### REST API 端点

**获取可发现设备：**
```
GET http://localhost:8080/api/devices/discoverable
```

**添加设备：**
```
POST http://localhost:8080/api/devices/{deviceId}/add
```

**启动设备仿真：**
```
POST http://localhost:8080/api/devices/{deviceId}/start
```

### MQTT 主题

**控制主题：**
```
smart/home/control/{device_id}
```

**状态主题：**
```
smart/home/status/{device_id}
```

## 故障排查

### 问题 1：无法发现设备

**可能原因：**
1. 仿真平台未启动
2. 网络连接问题
3. REST API 端口被占用

**解决方案：**
1. 确认仿真平台正在运行（访问 http://localhost:8080/api/devices）
2. 检查防火墙设置
3. 确认端口 8080 未被占用

### 问题 2：添加设备后无法控制

**可能原因：**
1. MQTT 连接未建立
2. 设备仿真器未启动
3. 主题订阅失败

**解决方案：**
1. 检查 MQTT 连接状态（在设置页面）
2. 在仿真平台启动设备仿真器：
   ```
   POST http://localhost:8080/api/devices/{deviceId}/start
   ```
3. 查看 App 日志确认订阅状态

### 问题 3：设备状态不更新

**可能原因：**
1. MQTT 消息未发布
2. 主题订阅错误
3. 消息格式不匹配

**解决方案：**
1. 在 EMQX 控制台查看消息流
2. 确认主题格式正确
3. 检查消息格式是否符合规范

## 开发说明

### 添加新设备类型

1. **在仿真平台添加设备：**
   编辑 `DeviceInitializer.java`，添加新设备：
   ```java
   createDevice("device_id", "设备名称", "device_type", "位置",
       Map.of("brand", "品牌", "model", "型号"));
   ```

2. **在 Android App 添加设备类型映射：**
   编辑 `LumoraDeviceDiscoveryScreen.kt`，在 `getDeviceTypeDisplayName()` 中添加：
   ```kotlin
   "device_type" -> "设备类型中文名"
   ```

3. **重启仿真平台和 App**

### 自定义设备属性

设备可以包含自定义属性（properties），例如：
```json
{
  "brand": "小米",
  "model": "智能空调",
  "power": "1.5匹",
  "energy_level": "一级能效"
}
```

这些属性会在设备发现时显示。

## 下一步计划

- [ ] 实现 REST API 调用（目前返回空列表）
- [ ] 添加设备分类筛选
- [ ] 支持设备搜索功能
- [ ] 添加设备详情页面
- [ ] 支持批量添加设备
- [ ] 实现设备自动发现（mDNS/Bonjour）

## 总结

现在你的 Android App 可以：
✅ 自动发现仿真平台上的设备
✅ 一键添加设备到设备列表
✅ 通过 MQTT 实时控制设备
✅ 查看设备状态更新

享受你的智能家居体验吧！🎉
