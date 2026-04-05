# 设备控制页面修复

## 问题
点击设备进入设备控制页面后，一直显示加载状态（CircularProgressIndicator），无法显示设备信息和控制界面。

## 根本原因
1. **数据源不匹配**：
   - 设备列表从数据库读取 `LumoraDeviceEntity`
   - 设备控制页面从 `deviceManager.observeDevice()` 读取 `LumoraBaseDevice`
   - `deviceManager` 中没有设备数据，因为设备只保存到数据库，没有通过MQTT订阅

2. **缺少API集成**：
   - 设备添加后没有获取设备状态
   - 控制命令没有通过REST API发送到后端

## 解决方案

### 1. 重构 DeviceControlViewModel
**修改前**：
- 从 `deviceManager.observeDevice()` 获取设备
- 使用 MQTT 命令（但MQTT未连接）
- 依赖 `LumoraBaseDevice` 和设备状态类

**修改后**：
- 从数据库读取设备基本信息（`LumoraDeviceEntity`）
- 通过REST API获取设备状态
- 通过REST API发送控制命令
- 使用通用的 Map 存储设备状态

### 2. 更新 DeviceControlScreen
**修改前**：
- 等待 `device: LumoraBaseDevice?` 不为null
- 使用类型安全的状态类（`LumoraLightState`, `LumoraAirConditionerState`）

**修改后**：
- 显示三种状态：加载中、设备信息、设备未找到
- 使用 `deviceEntity` 和 `deviceState` 分别显示基本信息和状态
- 根据设备类型显示不同的控制界面

## 新的工作流程

### 加载设备
1. 从数据库读取设备基本信息（id, name, type, room）
2. 调用 REST API `/api/devices/{id}` 获取设备状态
3. 显示设备信息和控制界面

### 控制设备
1. 用户点击控制按钮（开启/关闭/调节）
2. 调用 REST API `/api/devices/{id}/command` 发送命令
3. 更新本地状态显示
4. 重新加载设备状态

## 支持的设备类型和控制

### 照明设备
- 类型：`ceiling_light`, `desk_lamp`, `light_strip`, `floor_strip`, `sleep_aid_lamp`
- 控制：开关、亮度调节（0-100%）

### 空调
- 类型：`air_conditioner`
- 控制：开关、温度调节（16-30°C）

### 其他设备
- 控制：仅支持开关
- 提示："该设备类型暂不支持更多控制"

## API 接口

### 获取设备信息
```
GET /api/devices/{id}
Response: LumoraDeviceDto {
  id: String
  name: String
  type: String
  properties: Map<String, Any>
}
```

### 发送控制命令
```
POST /api/devices/{id}/command
Body: LumoraCommandDto {
  command: String
  params: Map<String, Any>
}
Response: Map<String, Any> (新的设备状态)
```

### 命令示例
- 开启：`{ "command": "turn_on" }`
- 关闭：`{ "command": "turn_off" }`
- 设置亮度：`{ "command": "set_brightness", "params": { "brightness": 80 } }`
- 设置温度：`{ "command": "set_temperature", "params": { "temperature": 25 } }`

## 修改的文件

### LumoraDeviceControlViewModel.kt
- 添加依赖：`LumoraDeviceDao`, `LumoraApiService`, `LumoraLogger`
- 新增状态：`deviceEntity`, `deviceState`, `isLoading`
- 新增方法：`loadDevice()`, `sendCommand()`
- 修改方法：`turnOn()`, `turnOff()`, `setBrightness()`, `setTemperature()`

### LumoraDeviceControlScreen.kt
- 移除依赖：`LumoraLightState`, `LumoraAirConditionerState`
- 使用新的状态：`deviceEntity`, `deviceState`, `isLoading`
- 添加加载状态显示
- 添加设备未找到状态
- 根据设备类型显示不同控制界面

## 测试步骤

1. **添加设备**：
   - 在设备列表点击 "+"
   - 添加一个照明设备（如 ceiling_light）
   - 添加一个空调设备（air_conditioner）

2. **进入控制页面**：
   - 点击设备列表中的设备
   - 应该能看到设备信息（不再一直加载）

3. **测试控制**：
   - 点击"开启"按钮
   - 点击"关闭"按钮
   - 对于照明设备：拖动亮度滑块
   - 对于空调：点击 +/- 调节温度

4. **查看日志**：
   - 查看 Logcat 中的 "Lumora" 标签
   - 应该能看到命令发送和状态更新的日志

## 优势

✅ 不依赖MQTT连接即可控制设备  
✅ 直接使用REST API，响应更快  
✅ 支持多种设备类型  
✅ 清晰的加载和错误状态  
✅ 易于扩展新的设备类型  

## 后续改进

1. **添加错误处理**：显示命令失败的提示
2. **实时状态更新**：通过MQTT订阅设备状态变化
3. **更多设备类型**：支持窗帘、门锁等设备的特定控制
4. **状态缓存**：避免频繁请求API
5. **离线模式**：在网络断开时显示上次的状态
