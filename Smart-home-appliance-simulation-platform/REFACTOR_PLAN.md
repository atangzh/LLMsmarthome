# 智能家居仿真平台 - 重构计划

## 项目重构目标

将现有 Python 单体项目重构为前后端分离的企业级架构：
- Vue3 前端（可视化控制平台）
- Spring Boot 后端（设备管理 + 仿真引擎）
- EMQX 消息代理

## 新项目结构

```
smart-home-platform/                    # 父目录
│
├── frontend/                           # Vue3 前端项目
│   ├── src/
│   │   ├── views/                     # 页面
│   │   │   ├── Dashboard.vue          # 仪表盘
│   │   │   ├── RoomDesigner.vue       # 房间设计器（拖拽布局）
│   │   │   ├── DeviceManage.vue       # 设备管理
│   │   │   └── DeviceControl.vue      # 设备控制面板
│   │   ├── components/                # 公共组件
│   │   │   ├── DeviceCard.vue         # 设备卡片
│   │   │   ├── RoomCanvas.vue         # 房间画布
│   │   │   └── DeviceIcon.vue         # 设备图标
│   │   ├── stores/                    # Pinia 状态管理
│   │   │   ├── device.ts              # 设备状态
│   │   │   └── mqtt.ts                # MQTT 连接状态
│   │   ├── api/                       # API 封装
│   │   │   ├── device.ts              # 设备 API
│   │   │   └── mqtt.ts                # MQTT API
│   │   ├── utils/                     # 工具函数
│   │   │   └── mqtt.ts                # MQTT 客户端
│   │   ├── App.vue
│   │   └── main.ts
│   ├── package.json
│   ├── vite.config.ts
│   └── tsconfig.json
│
├── backend/                            # Spring Boot 后端项目
│   ├── src/main/java/com/smarthome/
│   │   ├── SmartHomeApplication.java  # 启动类
│   │   ├── controller/                # REST API 控制器
│   │   │   ├── DeviceController.java  # 设备管理 API
│   │   │   └── MqttController.java    # MQTT 管理 API
│   │   ├── service/                   # 业务逻辑层
│   │   │   ├── DeviceService.java     # 设备服务
│   │   │   ├── MqttService.java       # MQTT 服务
│   │   │   └── SimulatorService.java  # 仿真服务
│   │   ├── simulator/                 # 设备仿真引擎
│   │   │   ├── core/
│   │   │   │   ├── DeviceSimulator.java      # 仿真器基类
│   │   │   │   └── SimulatorManager.java     # 仿真器管理
│   │   │   └── devices/
│   │   │       ├── AirConditionerSimulator.java  # 空调仿真
│   │   │       └── LightSimulator.java           # 灯光仿真
│   │   ├── mqtt/                      # MQTT 管理
│   │   │   ├── MqttClientManager.java # MQTT 客户端管理
│   │   │   └── MqttMessageHandler.java # 消息处理
│   │   ├── model/                     # 实体类
│   │   │   ├── entity/
│   │   │   │   └── Device.java        # 设备实体
│   │   │   ├── dto/
│   │   │   │   ├── DeviceDTO.java     # 设备 DTO
│   │   │   │   └── CommandDTO.java    # 指令 DTO
│   │   │   └── vo/
│   │   │       └── DeviceVO.java      # 设备 VO
│   │   ├── config/                    # 配置类
│   │   │   ├── MqttConfig.java        # MQTT 配置
│   │   │   └── CorsConfig.java        # 跨域配置
│   │   └── common/                    # 公共类
│   │       ├── Result.java            # 统一返回结果
│   │       └── Constants.java         # 常量
│   ├── src/main/resources/
│   │   ├── application.yml            # 配置文件
│   │   └── application-dev.yml        # 开发环境配置
│   ├── pom.xml                        # Maven 配置
│   └── README.md
│
├── docs/                               # 文档目录
│   ├── API.md                         # API 文档
│   ├── ARCHITECTURE.md                # 架构设计
│   └── DEPLOYMENT.md                  # 部署文档
│
└── README.md                          # 项目总说明
```

## 技术栈

### 前端
- Vue 3.4+
- TypeScript
- Vite
- Pinia（状态管理）
- Vue Router
- Element Plus（UI 组件库）
- Konva.js（2D 画布，用于拖拽布局）
- MQTT.js（WebSocket 连接）
- Axios（HTTP 请求）

### 后端
- Spring Boot 3.2+
- Java 17+
- Maven
- Eclipse Paho MQTT Client
- Lombok
- Spring Web
- Spring WebSocket

### 基础设施
- EMQX 5.x（MQTT Broker）

## API 设计

### 设备管理 API

```
GET    /api/devices              # 获取所有设备
GET    /api/devices/{id}         # 获取设备详情
POST   /api/devices              # 创建设备
PUT    /api/devices/{id}         # 更新设备
DELETE /api/devices/{id}         # 删除设备
POST   /api/devices/{id}/start   # 启动设备仿真
POST   /api/devices/{id}/stop    # 停止设备仿真
```

### 设备控制 API

```
POST   /api/devices/{id}/command # 发送控制指令
GET    /api/devices/{id}/status  # 获取设备状态
```

### MQTT 管理 API

```
GET    /api/mqtt/status          # 获取 MQTT 连接状态
POST   /api/mqtt/connect         # 连接 MQTT
POST   /api/mqtt/disconnect      # 断开 MQTT
```

## 数据模型

### Device（设备）
```json
{
  "id": "ac_001",
  "name": "客厅空调",
  "type": "air_conditioner",
  "status": "on",
  "position": {
    "x": 100,
    "y": 200
  },
  "properties": {
    "temp": 25,
    "mode": "cool"
  },
  "isRunning": true,
  "createdAt": "2026-02-12T15:00:00Z"
}
```

### Command（指令）
```json
{
  "deviceId": "ac_001",
  "cmd": "adjust_temp",
  "params": {
    "delta": 2
  }
}
```

## MQTT 主题设计

```
smart/home/control/{device_id}   # 控制主题
smart/home/status/{device_id}    # 状态主题
smart/home/register              # 设备注册主题
smart/home/unregister            # 设备注销主题
```

## 重构步骤

### 阶段 1：项目初始化
1. 创建父目录 `smart-home-platform`
2. 初始化 Vue3 前端项目
3. 创建 Spring Boot 后端项目
4. 配置 Git 仓库

### 阶段 2：后端开发
1. 实现设备管理 API
2. 实现 MQTT 客户端管理
3. 迁移设备仿真逻辑（Python → Java）
4. 实现设备动态创建/销毁

### 阶段 3：前端开发
1. 搭建基础页面结构
2. 实现设备列表和管理
3. 实现房间设计器（拖拽功能）
4. 实现设备控制面板
5. 集成 MQTT WebSocket

### 阶段 4：联调测试
1. 前后端联调
2. MQTT 通信测试
3. 设备仿真测试

### 阶段 5：优化部署
1. 性能优化
2. 编写部署文档
3. Docker 容器化

## 迁移对照表

### Python → Java 类映射

| Python 文件 | Java 类 | 说明 |
|------------|---------|------|
| `devices/base.py` | `DeviceSimulator.java` | 设备基类 |
| `devices/air_conditioner.py` | `AirConditionerSimulator.java` | 空调仿真 |
| `devices/light.py` | `LightSimulator.java` | 灯光仿真 |
| `utils/network.py` | `NetworkUtils.java` | 网络工具 |
| `utils/mqtt_client.py` | `MqttClientManager.java` | MQTT 管理 |
| `config.py` | `application.yml` | 配置文件 |

## 开发环境要求

- Node.js 18+
- JDK 17+
- Maven 3.8+
- EMQX 5.x
- Git

## 预计工作量

- 后端开发：3-5 天
- 前端开发：5-7 天
- 联调测试：2-3 天
- 总计：10-15 天

## 下一步行动

1. 确认技术栈选择
2. 创建项目目录结构
3. 初始化前端项目（Vue3 + Vite）
4. 初始化后端项目（Spring Boot）
5. 开始迁移核心逻辑
