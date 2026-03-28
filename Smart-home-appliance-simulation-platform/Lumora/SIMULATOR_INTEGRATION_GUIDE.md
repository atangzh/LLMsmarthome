# Lumora Android App - 仿真平台集成指南

## 概述

Lumora Android App 完全兼容你的智能家电仿真模拟平台！两者都使用 MQTT 协议进行通信，可以无缝对接。

## 架构兼容性

### ✅ 完全兼容的部分

1. **MQTT 协议**
   - 仿真平台：EMQX Broker (端口 1883)
   - Android App：Eclipse Paho MQTT 客户端
   - 两者使用标准 MQTT 3.1.1 协议

2. **主题格式**
   - 控制主题：`smart/home/control/{device_id}`
   - 状态主题：`smart/home/status/{device_id}`
   - 完全一致！

3. **设备类型**
   - 仿真平台支持：空调、灯光等
   - Android App 支持：35+ 种设备类型（包括空调、灯光）

### 🔧 需要适配的部分

**消息格式转换**：已通过 `LumoraSimulatorAdapter` 实现自动转换

- 仿真平台格式：
  ```json
  {
    "cmd": "toggle",
    "params": { "delta": 2 }
  }
  ```

- Android App 格式：
  ```kotlin
  SetTemperature(deviceId, temperature, timestamp)
  ```

## 快速开始

### 1. 启动仿真平台

```cmd
# 启动 EMQX Broker
cd D:\soft\emqx5.3.2\bin
.\emqx.cmd start

# 启动仿真平台
cd d:\ProjectsCode\Smart-home-appliance-simulation-platform
python main.py
```

### 2. 配置 Android App

#### 方法 A：使用 Android 模拟器

1. 在 Android Studio 中运行 Lumora App
2. 进入设置界面
3. MQTT Broker URL 设置为：`tcp://10.0.2.2:1883`
   - `10.0.2.2` 是模拟器访问宿主机的特殊 IP

#### 方法 B：使用真实设备

1. 查找你电脑的 IP 地址：
   ```cmd
   ipconfig
   ```
   找到 IPv4 地址（例如：`192.168.1.100`）

2. 确保手机和电脑在同一 WiFi 网络

3. 在 Lumora App 设置中输入：`tcp://192.168.1.100:1883`

### 3. 添加设备

在 Android App 中添加设备时，使用仿真平台中的设备 ID：

**仿真平台默认设备：**
- 设备 ID：`ac_001`
- 设备类型：`air_conditioner`
- 设备名称：客厅空调

**在 App 中添加：**
1. 点击"添加设备"
2. 输入设备 ID：`ac_001`
3. 选择设备类型：空调
4. 输入设备名称：客厅空调
5. 保存

### 4. 控制设备

现在你可以通过 Android App 控制仿真平台中的设备了！

## 支持的命令映射

### 空调 (Air Conditioner)

| Android App 命令 | 仿真平台命令 | 参数 |
|-----------------|-------------|------|
| `TurnOn/TurnOff` | `toggle` | 无 |
| `SetTemperature(temp)` | `set_temp` | `temperature: int` |
| `SetMode(mode)` | `set_mode` | `mode: "cool"/"heat"/"fan"` |

### 灯光 (Light)

| Android App 命令 | 仿真平台命令 | 参数 |
|-----------------|-------------|------|
| `TurnOn/TurnOff` | `toggle` | 无 |
| `SetBrightness(value)` | `set_brightness` | `brightness: 0-100` |
| `CustomCommand("set_color")` | `set_color` | `color: "warm"/"cool"/"white"` |

## 添加新设备到仿真平台

### 1. 在仿真平台添加设备

编辑 `config.py`：

```python
DEVICES = {
    "air_conditioner": {
        "device_id": "ac_001",
        "name": "客厅空调"
    },
    "light": {
        "device_id": "light_001",
        "name": "客厅灯"
    }
}
```

### 2. 在 Android App 中添加

使用相同的 `device_id` 在 App 中添加设备即可。

## 网络配置

### 防火墙设置

确保 Windows 防火墙允许 EMQX 端口：

```cmd
# 以管理员身份运行
netsh advfirewall firewall add rule name="EMQX MQTT" dir=in action=allow protocol=TCP localport=1883
```

### 检查连接

1. **检查 EMQX 是否运行：**
   ```cmd
   cd D:\soft\emqx5.3.2\bin
   .\emqx.cmd ping
   ```

2. **访问 EMQX 控制台：**
   浏览器打开：http://localhost:18083
   - 用户名：`admin`
   - 密码：`public`

3. **查看连接的客户端：**
   在 EMQX 控制台的"连接"页面可以看到 Android App 的连接

## 故障排查

### 问题 1：Android App 无法连接

**症状：** 显示"连接失败"或"ECONNREFUSED"

**解决方案：**
1. 确认 EMQX 正在运行
2. 检查 IP 地址是否正确
3. 确认防火墙设置
4. 如果使用模拟器，确认使用 `10.0.2.2`
5. 如果使用真机，确认手机和电脑在同一网络

### 问题 2：设备不响应命令

**症状：** App 已连接，但设备不响应

**解决方案：**
1. 确认仿真平台正在运行
2. 检查设备 ID 是否匹配
3. 在 EMQX 控制台查看消息是否发送成功
4. 检查仿真平台日志

### 问题 3：收不到设备状态

**症状：** 可以发送命令，但看不到设备状态更新

**解决方案：**
1. 确认 App 已订阅状态主题：`smart/home/status/{device_id}`
2. 检查仿真平台是否发布状态消息
3. 在 EMQX 控制台的"订阅"页面检查订阅情况

## 开发建议

### 调试技巧

1. **使用 EMQX 控制台监控：**
   - 实时查看所有 MQTT 消息
   - 检查主题订阅情况
   - 查看客户端连接状态

2. **查看 Android App 日志：**
   ```cmd
   adb logcat | findstr "Lumora"
   ```

3. **查看仿真平台日志：**
   仿真平台会在控制台输出所有接收和发送的消息

### 扩展设备类型

要添加新的设备类型：

1. 在仿真平台创建新的设备类（继承 `BaseDevice`）
2. 在 `LumoraSimulatorAdapter` 中添加命令转换逻辑
3. 在 Android App 中使用 `CustomCommand` 发送特殊命令

## 示例代码

### 发送自定义命令

```kotlin
// 在 Android App 中发送自定义命令
val command = LumoraDeviceCommand.CustomCommand(
    deviceId = "ac_001",
    command = "adjust_temp",
    parameters = mapOf("delta" to 2)
)

commandSender.sendCommand(command)
```

### 解析设备状态

```kotlin
// 解析仿真平台返回的状态
val status = simulatorAdapter.parseSimulatorStatus(jsonString)
val temperature = status["temperature"] as? Double
val mode = status["mode"] as? String
```

## 总结

✅ Lumora Android App 与你的仿真平台完全兼容！
✅ 使用相同的 MQTT 协议和主题格式
✅ 已提供适配层自动转换消息格式
✅ 支持所有仿真平台的设备类型

现在你可以用手机 App 控制仿真平台中的所有智能设备了！
