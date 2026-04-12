# 智能家居语音控制系统 - 部署指南

## 系统要求

### 硬件要求
- CPU: 4核心或更高
- 内存: 8GB 或更高
- 硬盘: 20GB 可用空间
- 网络: 本地网络连接

### 软件要求
- Windows 10/11 或 Linux
- Java 17+
- Maven 3.6+
- Redis 6.0+
- EMQX 5.0+
- Python 3.8+（用于家电仿真平台）

## 详细安装步骤

### 1. 安装 Java 17

#### Windows
1. 下载 JDK 17: https://www.oracle.com/java/technologies/downloads/#java17
2. 运行安装程序
3. 配置环境变量:
   ```
   JAVA_HOME=C:\Program Files\Java\jdk-17
   Path=%JAVA_HOME%\bin
   ```
4. 验证安装:
   ```bash
   java -version
   ```

#### Linux
```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

### 2. 安装 Maven

#### Windows
1. 下载 Maven: https://maven.apache.org/download.cgi
2. 解压到 `C:\Program Files\Apache\maven`
3. 配置环境变量:
   ```
   MAVEN_HOME=C:\Program Files\Apache\maven
   Path=%MAVEN_HOME%\bin
   ```
4. 验证安装:
   ```bash
   mvn -version
   ```

#### Linux
```bash
sudo apt install maven
mvn -version
```

### 3. 安装 Redis

#### Windows
1. 下载 Redis for Windows: https://github.com/microsoftarchive/redis/releases
2. 解压并运行 `redis-server.exe`
3. 验证安装:
   ```bash
   redis-cli ping
   ```

#### Linux
```bash
sudo apt install redis-server
sudo systemctl start redis
sudo systemctl enable redis
redis-cli ping
```

### 4. 安装 EMQX

#### Windows
1. 下载 EMQX: https://www.emqx.com/zh/downloads
2. 运行安装程序
3. 访问控制台: http://localhost:18083
   - 默认用户名: admin
   - 默认密码: public

#### Linux
```bash
wget https://www.emqx.com/en/downloads/broker/5.0.0/emqx-5.0.0-ubuntu20.04-amd64.deb
sudo dpkg -i emqx-5.0.0-ubuntu20.04-amd64.deb
sudo systemctl start emqx
sudo systemctl enable emqx
```

### 5. 安装 Ollama 和 DeepSeek 模型

#### Windows
1. 下载 Ollama: https://ollama.ai/download
2. 运行安装程序
3. 打开命令行，下载模型:
   ```bash
   ollama pull deepseek-r1:1.5b
   ```
4. 启动 Ollama 服务:
   ```bash
   ollama serve
   ```
5. 验证安装:
   ```bash
   curl http://localhost:11434/api/tags
   ```

#### Linux
```bash
curl -fsSL https://ollama.ai/install.sh | sh
ollama pull deepseek-r1:1.5b
ollama serve &
```

### 6. 配置家电仿真平台

1. 进入仿真平台目录:
   ```bash
   cd Smart-home-appliance-simulation-platform
   ```

2. 安装 Python 依赖:
   ```bash
   pip install -r requirements.txt
   ```

3. 启动仿真平台:
   ```bash
   python main.py
   ```

### 7. 启动控制平台

1. 进入控制平台目录:
   ```bash
   cd control-platform
   ```

2. 编译项目:
   ```bash
   mvn clean package
   ```

3. 运行项目:
   ```bash
   mvn spring-boot:run
   ```

或使用启动脚本:
```bash
start.bat
```

## 系统配置

### 修改 MQTT 配置

编辑 `src/main/resources/application.yml`:

```yaml
mqtt:
  broker:
    url: tcp://localhost:1883
    client-id: control-platform
    username: admin
    password: public
```

### 修改 DeepSeek 配置

```yaml
deepseek:
  api:
    url: http://localhost:11434/api/generate
    model: deepseek-r1:1.5b
    max-tokens: 512
    temperature: 0.7
```

### 修改 Redis 配置

```yaml
redis:
  host: localhost
  port: 6379
  database: 0
```

## 系统测试

### 1. 测试 MQTT 连接

```bash
# 使用 MQTT 客户端工具连接到 localhost:1883
# 订阅主题: smarthome/status
# 发布消息到: smarthome/command
```

### 2. 测试 DeepSeek API

```bash
curl http://localhost:11434/api/generate -d "{
  \"model\": \"deepseek-r1:1.5b\",
  \"prompt\": \"Hello, how are you?\",
  \"stream\": false
}"
```

### 3. 测试 Redis 连接

```bash
redis-cli ping
# 应返回: PONG
```

### 4. 测试控制平台 API

```bash
# 创建会话
curl -X POST http://localhost:8082/api/session/new

# 发送文本指令
curl -X POST http://localhost:8082/api/text \
  -H "Content-Type: application/json" \
  -d "{\"text\":\"打开客厅的灯\",\"sessionId\":\"test-session\"}"
```

## 性能优化

### 1. DeepSeek 模型优化

- 使用量化模型减少内存占用
- 调整 `max-tokens` 参数平衡速度和质量
- 使用 GPU 加速（如果可用）

### 2. MQTT 优化

- 增加 QoS 级别提高可靠性
- 调整连接超时时间
- 启用消息持久化

### 3. Redis 优化

- 启用持久化
- 调整内存限制
- 使用连接池

### 4. JVM 优化

编辑 `start.bat` 或启动命令:

```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xms512m -Xmx2g"
```

## 监控和日志

### 日志文件位置

- 应用日志: `logs/application.log`
- MQTT 日志: `logs/mqtt.log`
- AI 日志: `logs/ai.log`

### 监控指标

- CPU 使用率
- 内存使用量
- MQTT 消息吞吐量
- API 响应时间
- DeepSeek 推理时间

## 故障排除

### 常见问题

#### 1. 端口冲突

如果端口被占用，修改 `application.yml` 中的端口配置。

#### 2. 内存不足

增加 JVM 堆内存:
```bash
java -Xms1g -Xmx4g -jar control-platform.jar
```

#### 3. MQTT 连接失败

检查 EMQX 是否正在运行:
```bash
netstat -an | findstr 1883
```

#### 4. DeepSeek 响应慢

- 检查 Ollama 是否正常运行
- 考虑使用更小的模型
- 增加硬件资源

## 安全建议

1. 修改默认密码（EMQX、Redis）
2. 启用 SSL/TLS 加密 MQTT 连接
3. 配置防火墙规则
4. 定期更新依赖包
5. 启用访问日志

## 备份和恢复

### Redis 数据备份

```bash
redis-cli BGSAVE
```

### 配置文件备份

定期备份 `application.yml` 和其他配置文件。

## 升级指南

1. 停止所有服务
2. 备份数据和配置
3. 更新代码
4. 重新编译和部署
5. 测试功能
6. 启动服务

## 联系支持

如有问题，请参考:
- README.md
- 项目文档
- GitHub Issues
