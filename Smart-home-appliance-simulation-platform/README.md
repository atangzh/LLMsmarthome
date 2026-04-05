# 智能家电仿真平台

基于 MQTT 协议的智能家电仿真系统，支持多种智能设备的远程控制与状态监控。

## 项目简介

本项目实现了一个模块化的智能家电仿真平台，通过 MQTT 协议与 EMQX 消息代理进行通信。

**当前支持设备：**
- 空调（温度调节、模式切换）
- 灯光（亮度调节、颜色切换）- 示例

**核心特性：**
- 模块化架构，易于扩展新设备
- 自动探测可用的 EMQX Broker IP
- 断线自动重连机制
- Web 控制界面

## 项目结构

```
├── devices/              # 设备模块
│   ├── __init__.py
│   ├── base.py          # 设备基类
│   ├── air_conditioner.py  # 空调设备
│   └── light.py         # 灯光设备（示例）
├── utils/               # 工具模块
│   ├── __init__.py
│   ├── mqtt_client.py   # MQTT 连接管理
│   └── network.py       # 网络探测
├── web/                 # Web 界面
│   └── index.html       # 控制界面
├── config.py            # 配置文件
├── main.py              # 主程序入口
└── README.md            # 项目文档
```

## 环境要求

- Python 3.7+
- paho-mqtt 库
- EMQX 消息代理服务器

## 快速开始

### 1. 安装依赖

```cmd
pip install paho-mqtt
```

### 2. 启动 EMQX 服务

确保 EMQX 服务已启动（详见下方 EMQX 安装配置章节）

### 3. 运行仿真平台

```cmd
python main.py
```

### 4. 打开 Web 控制界面

用浏览器打开 `web/index.html` 即可控制设备

## 添加新设备

### 1. 创建设备类

在 `devices/` 目录下创建新设备文件，继承 `BaseDevice`：

```python
# devices/your_device.py
from devices.base import BaseDevice
import time

class YourDevice(BaseDevice):
    def __init__(self, device_id):
        super().__init__(device_id, "your_device_type")
        # 添加设备特有属性
        
    def handle_command(self, cmd, params):
        # 处理设备指令
        pass
        
    def get_status(self):
        # 返回设备状态
        return {
            "device_id": self.device_id,
            "type": self.device_type,
            "status": self.status,
            "timestamp": time.time()
        }
```

### 2. 更新配置

在 `config.py` 中添加设备配置：

```python
DEVICES = {
    "your_device": {
        "device_id": "device_001",
        "name": "设备名称"
    }
}
```

### 3. 在主程序中注册

在 `main.py` 中导入并创建设备实例。

## EMQX 安装与配置

### 1. 下载

- 官网下载链接：https://www.emqx.io/downloads
- 选择 Windows 系统安装包（示例：`emqx-5.3.2-windows-amd64.zip`）

### 2. 安装

**解压安装包：**
- 解压目录需避免中文、空格及特殊字符
- 示例路径：`D:\soft\emqx5.3.2`

**安装 EMQX 服务：**
1. 以管理员身份打开 CMD 命令提示符
2. 跳转至 bin 目录：
   ```cmd
   cd /d D:\soft\emqx5.3.2\bin
   ```
3. 执行安装命令：
   ```cmd
   .\emqx.cmd install
   ```

### 3. 启动与停止

**启动命令：**
- 前台启动（显示日志）：
  ```cmd
  .\emqx.cmd console
  ```
- 后台启动：
  ```cmd
  .\emqx.cmd start
  ```

**停止命令：**
- 正常停止：
  ```cmd
  .\emqx.cmd stop
  ```
- 重启服务：
  ```cmd
  .\emqx.cmd restart
  ```

### 4. 控制台访问

- 浏览器输入地址：http://localhost:18083
- 初始账号：`admin`
- 初始密码：`public`

### 5. 常见问题

- **权限错误**：必须以管理员身份运行 CMD
- **端口占用**：检查端口 1883、8083、18083 是否被占用

## EMQX 常用命令

| 命令 | 功能描述 |
|------|---------|
| `.\emqx.cmd install` | 安装 EMQX 服务 |
| `.\emqx.cmd uninstall` | 卸载 EMQX 服务 |
| `.\emqx.cmd start` | 后台启动 EMQX 服务 |
| `.\emqx.cmd stop` | 停止 EMQX 服务 |
| `.\emqx.cmd restart` | 重启 EMQX 服务 |
| `.\emqx.cmd console` | 前台启动（显示日志）|
| `.\emqx.cmd ping` | 检查节点是否运行 |

## MQTT 主题说明

### 控制主题
- 格式：`smart/home/control/{device_id}`
- 示例：`smart/home/control/ac_001`

### 状态主题
- 格式：`smart/home/status/{device_id}`
- 示例：`smart/home/status/ac_001`

## 控制指令格式

### 空调指令

**开关控制：**
```json
{
  "cmd": "toggle",
  "params": {}
}
```

**温度调节：**
```json
{
  "cmd": "adjust_temp",
  "params": {
    "delta": 2
  }
}
```

**模式切换：**
```json
{
  "cmd": "set_mode",
  "params": {
    "mode": "cool"
  }
}
```

### 灯光指令

**开关控制：**
```json
{
  "cmd": "toggle",
  "params": {}
}
```

**亮度调节：**
```json
{
  "cmd": "set_brightness",
  "params": {
    "brightness": 80
  }
}
```

**颜色切换：**
```json
{
  "cmd": "set_color",
  "params": {
    "color": "warm"
  }
}
```

## 许可证

MIT License
