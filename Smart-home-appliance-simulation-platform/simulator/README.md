# Smart Home Backend

智能家居仿真平台后端服务

## 技术栈

- Spring Boot 3.2.2
- Java 17
- Eclipse Paho MQTT Client
- Lombok
- Maven

## 项目结构

```
src/main/java/com/smarthome/
├── SmartHomeApplication.java      # 启动类
├── controller/                    # REST API 控制器
│   └── DeviceController.java
├── service/                       # 业务逻辑层
│   └── DeviceService.java
├── simulator/                     # 设备仿真引擎
│   ├── core/
│   │   ├── DeviceSimulator.java   # 仿真器基类
│   │   └── SimulatorManager.java  # 仿真器管理
│   └── devices/
│       ├── AirConditionerSimulator.java  # 空调仿真
│       └── LightSimulator.java           # 灯光仿真
├── mqtt/                          # MQTT 管理
│   └── MqttClientManager.java
├── model/                         # 数据模型
│   ├── entity/
│   │   └── Device.java
│   └── dto/
│       └── CommandDTO.java
├── config/                        # 配置类
│   ├── CorsConfig.java
│   └── MqttConfig.java
└── common/                        # 公共类
    └── Result.java
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- EMQX 5.x

### 2. 配置

编辑 `src/main/resources/application.yml`：

```yaml
mqtt:
  broker: tcp://localhost:1883
  client-id: smart-home-backend
```

### 3. 构建

```bash
mvn clean install
```

### 4. 运行

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/smart-home-backend-1.0.0.jar
```

服务将在 http://localhost:8080 启动

## API 文档

### 设备管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/devices | 获取所有设备 |
| GET | /api/devices/{id} | 获取设备详情 |
| POST | /api/devices | 创建设备 |
| PUT | /api/devices/{id} | 更新设备 |
| DELETE | /api/devices/{id} | 删除设备 |
| POST | /api/devices/{id}/start | 启动设备仿真 |
| POST | /api/devices/{id}/stop | 停止设备仿真 |
| GET | /api/devices/{id}/status | 获取设备状态 |
| POST | /api/devices/{id}/command | 发送控制指令 |

### 示例

**创建设备：**

```bash
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{
    "id": "ac_001",
    "name": "客厅空调",
    "type": "air_conditioner",
    "status": "off",
    "position": {"x": 100, "y": 200},
    "properties": {}
  }'
```

**启动设备仿真：**

```bash
curl -X POST http://localhost:8080/api/devices/ac_001/start
```

**发送控制指令：**

```bash
curl -X POST http://localhost:8080/api/devices/ac_001/command \
  -H "Content-Type: application/json" \
  -d '{
    "cmd": "adjust_temp",
    "params": {"delta": 2}
  }'
```

## 支持的设备类型

### 空调 (air_conditioner)

**指令：**
- `toggle` - 开关
- `adjust_temp` - 调节温度
  - params: `{"delta": 2}`
- `set_mode` - 设置模式
  - params: `{"mode": "cool"}` (cool/heat/fan)

### 灯光 (light)

**指令：**
- `toggle` - 开关
- `set_brightness` - 设置亮度
  - params: `{"brightness": 80}`
- `set_color` - 设置颜色
  - params: `{"color": "warm"}` (white/warm/cool/red/green/blue)

## MQTT 主题

- 控制主题：`smart/home/control/{device_id}`
- 状态主题：`smart/home/status/{device_id}`

## 开发

### 添加新设备类型

1. 在 `simulator/devices/` 下创建新的仿真器类，继承 `DeviceSimulator`
2. 在 `SimulatorManager.createSimulatorByType()` 中添加新类型的创建逻辑

### 日志

日志级别可在 `application.yml` 中配置：

```yaml
logging:
  level:
    com.smarthome: DEBUG
```
