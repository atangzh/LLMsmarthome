# 智能家居语音控制系统

## 项目概述

基于 Java Spring Boot 的智能家居语音控制系统，通过 DeepSeek 大模型实现自然语言理解，通过 EMQX MQTT 代理服务器与家电仿真平台进行通信。

## 系统架构

```
┌─────────────────┐         ┌─────────────────┐         ┌─────────────────┐
│   Web 界面      │────────▶│  控制平台       │────────▶│  DeepSeek AI    │
│  (语音/文字)    │         │  (Spring Boot)  │         │  (本地部署)     │
└─────────────────┘         └────────┬────────┘         └─────────────────┘
                                     │
                                     │ MQTT
                                     │
                                     ▼
                            ┌─────────────────┐
                            │  EMQX Broker    │
                            └────────┬────────┘
                                     │
                                     ▼
                            ┌─────────────────┐
                            │  家电仿真平台   │
                            │  (Python/Java)  │
                            └─────────────────┘
```

## 核心功能

### 1. 语音交互
- 支持语音输入（使用浏览器 Web Speech API）
- 支持文字输入
- 实时语音转文字

### 2. AI 意图理解
- 集成 DeepSeek 大模型进行本地化部署
- 支持自然语言指令理解
- 支持多轮对话和上下文理解（5轮记忆）

### 3. 设备控制
- 通过 MQTT 协议与家电仿真平台通信
- 支持多种设备类型：灯具、空调、电视、窗帘等
- 实时设备状态监控

### 4. 场景管理
- 支持场景自定义
- 支持一键执行场景
- 场景执行记录

### 5. 模糊指令消歧
- 智能理解模糊指令（如"再低一点"）
- 基于上下文的指令解析

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.2
- Spring Integration MQTT
- Redis（对话上下文存储）
- OkHttp（HTTP 客户端）
- Gson（JSON 处理）

### 前端
- HTML5
- CSS3
- JavaScript (ES6+)
- Web Speech API（语音识别）

### AI 模型
- DeepSeek-R1 1.5B（量化版本）
- 本地部署（Ollama）

### 通信协议
- MQTT 3.1.1
- WebSocket（实时通信）

## 快速开始

### 前置要求

1. Java 17 或更高版本
2. Maven 3.6+
3. Redis 6.0+
4. EMQX 5.0+
5. Ollama（用于 DeepSeek 模型）

### 安装步骤

#### 1. 安装 Ollama 和 DeepSeek 模型

```bash
# 安装 Ollama
# Windows: 下载安装包 https://ollama.ai/download

# 下载 DeepSeek 模型
ollama pull deepseek-r1:1.5b

# 启动 Ollama 服务
ollama serve
```

#### 2. 安装 EMQX

```bash
# Windows: 下载安装包 https://www.emqx.com/zh/downloads
# 默认端口: 1883 (MQTT), 8083 (WebSocket)
# 默认用户名: admin
# 默认密码: public
```

#### 3. 安装 Redis

```bash
# Windows: 下载安装包 https://redis.io/download
# 默认端口: 6379
```

#### 4. 启动家电仿真平台

```bash
cd Smart-home-appliance-simulation-platform
python main.py
```

#### 5. 启动控制平台

```bash
cd control-platform
mvn spring-boot:run
```

### 访问系统

打开浏览器访问: http://localhost:8082

## 使用示例

### 文字指令

```
用户: 打开客厅的灯
助手: 正在打开客厅的灯

用户: 把空调温度调到26度
助手: 已将空调温度设置为26度

用户: 关闭所有设备
助手: 正在关闭所有设备

用户: 查看设备状态
助手: [显示所有设备状态]
```

### 语音指令

点击"语音输入"按钮，说出指令即可。

## 配置说明

### application.yml

```yaml
mqtt:
  broker:
    url: tcp://localhost:1883
    client-id: control-platform
    username: admin
    password: public

deepseek:
  api:
    url: http://localhost:11434/api/generate
    model: deepseek-r1:1.5b
    max-tokens: 512
    temperature: 0.7

redis:
  host: localhost
  port: 6379
  database: 0

conversation:
  max-history: 5
  context-ttl: 3600
```

## API 接口

### POST /api/text
发送文本指令

请求体:
```json
{
  "text": "打开客厅的灯",
  "sessionId": "session-id"
}
```

响应:
```json
{
  "response": "正在打开客厅的灯",
  "success": true,
  "message": "指令已发送",
  "deviceStatuses": []
}
```

### POST /api/voice
发送语音指令（预留接口）

### POST /api/session/new
创建新会话

### DELETE /api/conversation/{sessionId}
清除对话历史

## 性能指标

| 指标 | 目标值 | 测试方法 |
|------|--------|----------|
| DeepSeek 量化后体积 | ≤2GB | 文件大小检查 |
| 推理速度 | ≥1句/秒 | 100次请求平均 |
| 上下文理解正确率 | ≥65% | 50组对话测试 |
| 意图识别准确率 | ≥60% | 100条指令测试 |
| 语音转文字准确率 | ≥80% | 50条语音测试 |
| 模糊指令消歧准确率 | ≥65% | 30条模糊指令 |
| 基础设备控制识别率 | ≥60% | 50条控制指令 |
| 场景执行成功率 | ≥60% | 20次场景执行 |
| 单设备控制响应时间 | ≤2秒 | 平均响应时间 |
| 并发会话数 | ≥10个 | 压力测试 |
| MQTT 消息吞吐量 | ≥100条/秒 | 消息测试 |
| 系统 CPU 使用率 | ≤70% | 正常运行时 |
| 系统内存使用 | ≤4GB | 正常运行 |

## 项目结构

```
control-platform/
├── src/
│   ├── main/
│   │   ├── java/com/smarthome/
│   │   │   ├── ai/                    # AI 服务
│   │   │   │   └── DeepSeekService.java
│   │   │   ├── config/                # 配置类
│   │   │   │   ├── MqttConfig.java
│   │   │   │   └── RedisConfig.java
│   │   │   ├── controller/            # REST API
│   │   │   │   └── VoiceControlController.java
│   │   │   ├── conversation/          # 对话管理
│   │   │   │   └── ConversationService.java
│   │   │   ├── mqtt/                  # MQTT 通信
│   │   │   │   ├── MqttConfig.java
│   │   │   │   ├── MqttMessageHandler.java
│   │   │   │   └── MqttService.java
│   │   │   ├── scene/                 # 场景管理
│   │   │   │   └── SceneService.java
│   │   │   ├── service/               # 业务逻辑
│   │   │   │   └── VoiceControlService.java
│   │   │   ├── model/                 # 数据模型
│   │   │   │   ├── dto/
│   │   │   │   └── entity/
│   │   │   └── ControlPlatformApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── static/
│   │           └── index.html
│   └── test/
└── pom.xml
```

## 故障排除

### 问题 1: 无法连接到 MQTT Broker

检查 EMQX 是否正在运行：
```bash
# Windows
netstat -an | findstr 1883
```

### 问题 2: DeepSeek API 调用失败

检查 Ollama 是否正在运行：
```bash
# 测试 API
curl http://localhost:11434/api/generate -d "{
  \"model\": \"deepseek-r1:1.5b\",
  \"prompt\": \"Hello\"
}"
```

### 问题 3: Redis 连接失败

检查 Redis 是否正在运行：
```bash
# Windows
redis-cli ping
```

## 许可证

MIT License

## 联系方式

如有问题，请联系项目维护者。
