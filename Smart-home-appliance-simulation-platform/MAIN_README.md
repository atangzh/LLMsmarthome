# 智能家居仿真平台

一个基于 Vue3 + Spring Boot + MQTT 的可视化智能家居设备仿真平台。

## 项目简介

本项目实现了一个完整的智能家居仿真系统，支持：
- 🏠 可视化房间设计与设备布局
- 🔌 多种智能设备仿真（空调、灯光、窗帘等）
- 📱 实时设备控制与状态监控
- 🔄 基于 MQTT 的消息通信
- ⚡ 设备动态创建与管理

## 项目架构

- **portal** - 可视化控制台，提供用户交互界面
- **simulator** - 设备仿真引擎，模拟真实智能设备行为

## 项目结构

```
smart-home-platform/
├── portal/                     # 可视化控制台（Vue3）
│   ├── src/
│   │   ├── views/             # 页面组件
│   │   ├── stores/            # 状态管理
│   │   ├── api/               # API 封装
│   │   └── router/            # 路由配置
│   └── package.json
│
├── simulator/                  # 设备仿真引擎（Spring Boot）
│   ├── src/main/java/
│   │   ├── controller/        # REST API
│   │   ├── service/           # 业务逻辑
│   │   ├── simulator/         # 设备仿真核心
│   │   ├── mqtt/              # MQTT 管理
│   │   └── model/             # 数据模型
│   └── pom.xml
│
└── docs/                       # 文档
```

## 技术栈

### 技术栈

**Portal (控制台):**
- Vue 3.4 + TypeScript
- Vite
- Pinia (状态管理)
- Element Plus (UI 组件)
- MQTT.js (WebSocket)
- Konva.js (2D 画布)

**Simulator (仿真引擎):**
- Spring Boot 3.2
- Java 17
- Eclipse Paho MQTT
- Maven

**基础设施:**
- EMQX 5.x (MQTT Broker)

## 快速开始

### 1. 环境要求

- Node.js 18+
- JDK 17+
- Maven 3.8+
- EMQX 5.x

### 2. 启动 EMQX

```bash
# Windows
cd D:\soft\emqx\bin
.\emqx.cmd start

# 访问控制台
http://localhost:18083
# 账号: admin / 密码: public
```

### 3. 启动仿真引擎

```bash
cd simulator
mvn clean install
mvn spring-boot:run
```

后端服务：http://localhost:8080

### 4. 启动控制台

```bash
cd portal
npm install
npm run dev
```

前端服务：http://localhost:3000

## 功能特性

### ✅ 已实现

- [x] 设备管理（创建、删除、更新）
- [x] 设备仿真引擎（空调、灯光）
- [x] MQTT 消息通信
- [x] 实时设备控制
- [x] 设备状态监控
- [x] 仪表盘统计
- [x] REST API

### 🚧 开发中

- [ ] 房间设计器（拖拽布局）
- [ ] 场景联动
- [ ] 更多设备类型（窗帘、电视、冰箱）
- [ ] 数据持久化
- [ ] 用户认证

## 支持的设备

### 空调 (Air Conditioner)
- 开关控制
- 温度调节 (16-30℃)
- 模式切换 (制冷/制热/送风)

### 灯光 (Light)
- 开关控制
- 亮度调节 (0-100%)
- 颜色切换 (白光/暖光/冷光/彩色)

## API 文档

### 设备管理

```
GET    /api/devices              # 获取所有设备
POST   /api/devices              # 创建设备
GET    /api/devices/{id}         # 获取设备详情
PUT    /api/devices/{id}         # 更新设备
DELETE /api/devices/{id}         # 删除设备
POST   /api/devices/{id}/start   # 启动设备仿真
POST   /api/devices/{id}/stop    # 停止设备仿真
POST   /api/devices/{id}/command # 发送控制指令
GET    /api/devices/{id}/status  # 获取设备状态
```

## MQTT 主题

```
smart/home/control/{device_id}   # 控制主题
smart/home/status/{device_id}    # 状态主题
```

## 开发指南

### 添加新设备类型

#### Simulator (仿真引擎)

1. 在 `simulator/devices/` 创建新的仿真器类：

```java
public class YourDeviceSimulator extends DeviceSimulator {
    public YourDeviceSimulator(String deviceId) {
        super(deviceId, "your_device_type");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        // 实现设备指令处理
    }
    
    @Override
    public Map<String, Object> getStatus() {
        // 返回设备状态
    }
}
```

2. 在 `SimulatorManager` 中注册新设备类型

#### Portal (控制台)

1. 在 `types/device.ts` 中添加类型定义
2. 在 `DeviceControl.vue` 中添加控制面板
3. 在 `DeviceManage.vue` 中添加设备类型选项

## 项目截图

（待添加）

## 贡献指南

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License

## 联系方式

如有问题，请提交 Issue。
