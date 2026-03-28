# 项目结构说明

## 已创建的文件

### 前端项目 (frontend/)

```
frontend/
├── package.json                    # 项目依赖配置
├── vite.config.ts                  # Vite 配置
├── tsconfig.json                   # TypeScript 配置
├── index.html                      # HTML 入口
└── src/
    ├── main.ts                     # 应用入口
    ├── App.vue                     # 根组件
    ├── router/
    │   └── index.ts                # 路由配置
    ├── stores/
    │   ├── mqtt.ts                 # MQTT 状态管理
    │   └── device.ts               # 设备状态管理
    ├── types/
    │   └── device.ts               # TypeScript 类型定义
    ├── api/
    │   └── device.ts               # 设备 API 封装
    └── views/
        ├── Dashboard.vue           # 仪表盘页面
        ├── RoomDesigner.vue        # 房间设计器（待完善）
        ├── DeviceManage.vue        # 设备管理页面
        └── DeviceControl.vue       # 设备控制页面
```

### 后端项目 (backend/)

```
backend/
├── pom.xml                         # Maven 配置
├── src/main/
│   ├── java/com/smarthome/
│   │   ├── SmartHomeApplication.java           # 启动类
│   │   ├── model/
│   │   │   └── entity/
│   │   │       └── Device.java                 # 设备实体
│   │   └── simulator/
│   │       ├── core/
│   │       │   └── DeviceSimulator.java        # 设备仿真器基类
│   │       └── devices/
│   │           ├── AirConditionerSimulator.java # 空调仿真器
│   │           └── LightSimulator.java          # 灯光仿真器
│   └── resources/
│       └── application.yml         # 应用配置
```

## 下一步需要创建的文件

### 后端核心功能

1. **MQTT 管理**
   - `MqttClientManager.java` - MQTT 客户端管理
   - `MqttMessageHandler.java` - 消息处理器
   - `MqttConfig.java` - MQTT 配置类

2. **设备管理服务**
   - `DeviceService.java` - 设备业务逻辑
   - `SimulatorManager.java` - 仿真器管理
   - `DeviceController.java` - REST API 控制器

3. **配置类**
   - `CorsConfig.java` - 跨域配置
   - `WebConfig.java` - Web 配置

4. **公共类**
   - `Result.java` - 统一返回结果
   - `Constants.java` - 常量定义

## 如何运行

### 前端

```bash
cd frontend
npm install
npm run dev
```

访问：http://localhost:3000

### 后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

访问：http://localhost:8080

## 技术栈对照

| 功能 | Python 版本 | Java 版本 |
|------|------------|-----------|
| 设备基类 | `devices/base.py` | `DeviceSimulator.java` |
| 空调仿真 | `devices/air_conditioner.py` | `AirConditionerSimulator.java` |
| 灯光仿真 | `devices/light.py` | `LightSimulator.java` |
| MQTT 管理 | `utils/mqtt_client.py` | `MqttClientManager.java` |
| 网络工具 | `utils/network.py` | `NetworkUtils.java` |
| 配置 | `config.py` | `application.yml` |

## API 接口设计

### 设备管理

- `GET /api/devices` - 获取所有设备
- `POST /api/devices` - 创建设备
- `GET /api/devices/{id}` - 获取设备详情
- `PUT /api/devices/{id}` - 更新设备
- `DELETE /api/devices/{id}` - 删除设备
- `POST /api/devices/{id}/start` - 启动设备仿真
- `POST /api/devices/{id}/stop` - 停止设备仿真
- `POST /api/devices/{id}/command` - 发送控制指令

## 待完成功能

1. ✅ 前端基础框架
2. ✅ 后端设备仿真器
3. ⏳ MQTT 客户端管理
4. ⏳ 设备管理 API
5. ⏳ 房间设计器（拖拽功能）
6. ⏳ 设备动态创建/销毁
7. ⏳ WebSocket 实时通信

## 注意事项

1. 需要先安装 Node.js 18+ 和 JDK 17+
2. 需要启动 EMQX 服务器
3. 前端需要运行 `npm install` 安装依赖
4. 后端需要运行 `mvn clean install` 构建项目
