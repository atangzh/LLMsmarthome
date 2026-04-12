# MQTT配置统一总结

## 修改内容

### 1. 控制平台 ✅
**文件**: `control-platform/src/main/resources/application.yml`

```yaml
mqtt:
  broker:
    url: tcp://localhost:1883
    client-id: control-platform
    username: atang          # 已统一
    password: 123456
```

**状态**: ✅ 已启动并连接成功

### 2. 家电平台（模拟器）✅
**文件**: `Smart-home-appliance-simulation-platform/portal/src/stores/mqtt.ts`

```typescript
const connect = () => {
  client.value = mqtt.connect(brokerUrl.value, {
    username: 'atang',      // 已从 smarthome 改为 atang
    password: '123456'
  })
```

**状态**: ✅ 配置已更新

### 3. MQTT Broker
**地址**: 
- TCP: `tcp://localhost:1883`
- WebSocket: `ws://localhost:8083/mqtt`

**认证信息**:
- 用户名: `atang`
- 密码: `123456`

## 统一后的配置

| 平台 | 用户名 | 密码 | Broker地址 | 状态 |
|------|--------|------|-----------|------|
| 控制平台 | atang | 123456 | tcp://localhost:1883 | ✅ 运行中 |
| 家电平台 | atang | 123456 | ws://localhost:8083/mqtt | ⚠️ 需要启动 |
| MQTT Broker | - | - | localhost:1883/8083 | ✅ 运行中 |

## MQTT主题结构

### 设备状态发布
- **主题**: `smart/home/status/{deviceId}`
- **发布者**: 家电平台
- **订阅者**: 控制平台

### 设备控制命令
- **主题**: `smart/home/control/{deviceId}`
- **发布者**: 控制平台
- **订阅者**: 家电平台

### 命令响应
- **主题**: `smart/home/response`
- **发布者**: 家电平台
- **订阅者**: 控制平台

## 当前服务状态

### 控制平台 ✅
```
✅ 已启动
✅ MQTT已连接 (atang/123456)
✅ 订阅主题: smart/home/status/#
✅ 端口: 8085
✅ 访问地址: http://localhost:8082
```

### 家电平台 ⚠️
```
⚠️ 需要启动
配置: atang/123456
Broker: ws://localhost:8083/mqtt
订阅主题: 
  - smart/home/status/#
  - smart/home/control/#
```

### MQTT Broker ✅
```
✅ EMQX运行中
TCP端口: 1883
WebSocket端口: 8083
认证: atang/123456
```

## 启动家电平台

### 方法1: 使用npm
```bash
cd Smart-home-appliance-simulation-platform/portal
npm run dev
```

### 方法2: 使用终端
```powershell
cd G:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform\portal
npm run dev
```

## 验证MQTT连接

### 1. 检查控制平台日志
应该看到：
```
Connected and subscribed to [smart/home/status/#]
智能家居语音控制系统启动成功！
```

### 2. 检查家电平台日志
应该看到：
```
MQTT 连接成功
📤 Publishing MQTT message: smart/home/status/{deviceId}
```

### 3. 测试设备状态发布
运行测试脚本：
```bash
python publish_device_status.py
```

应该看到：
```
✅ MQTT连接成功！
📤 发布设备状态: 客厅空调 (air_conditioner) -> smart/home/status/20
...
✅ 所有设备状态已发布！
```

### 4. 测试语音控制
在控制平台说"开灯"，应该看到：
```
找到匹配设备 - ID: 22, 类型: light
设备控制成功 - 设备ID: 22, 操作: toggle, 参数: {}
```

## 常见问题

### Q1: 家电平台无法连接MQTT
**原因**: MQTT Broker未启动或端口被占用
**解决**: 检查EMQX是否运行在1883和8083端口

### Q2: 控制平台找不到设备
**原因**: 家电平台未启动或未发布设备状态
**解决**: 
1. 启动家电平台
2. 运行 `publish_device_status.py` 发布设备状态
3. 检查MQTT连接日志

### Q3: 设备控制无响应
**原因**: 
1. 家电平台未订阅控制主题
2. 设备ID不匹配
3. MQTT认证失败

**解决**:
1. 确认家电平台订阅了 `smart/home/control/#`
2. 检查设备ID格式是否一致
3. 确认三个平台都使用 `atang/123456`

## 下一步

1. ✅ 统一MQTT配置为 `atang/123456`
2. ✅ 控制平台已启动
3. ⚠️ 启动家电平台
4. ⚠️ 测试MQTT通信
5. ⚠️ 测试语音控制功能

## 配置文件位置

- **控制平台配置**: `control-platform/src/main/resources/application.yml`
- **家电平台配置**: `Smart-home-appliance-simulation-platform/portal/src/stores/mqtt.ts`
- **MQTT Broker**: EMQX (需要单独安装和配置)
