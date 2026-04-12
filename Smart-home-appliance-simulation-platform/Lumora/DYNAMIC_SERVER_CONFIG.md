# 动态服务器配置功能

## 问题
- 在真机上运行app时，电脑IP地址会变化
- 每次IP变化都需要修改代码、重新编译，非常麻烦

## 解决方案
现在可以在app的设置界面动态配置服务器地址，无需重新编译！

## 功能说明

### 1. 设置界面新增配置项
- **API 服务器地址**：配置后端REST API地址（默认：`http://192.168.0.101:8080/`）
- **MQTT Broker 地址**：配置MQTT服务器地址（默认：`tcp://192.168.0.101:1883`）

### 2. 动态URL拦截器
创建了 `LumoraDynamicBaseUrlInterceptor`，它会：
- 从用户配置中读取API服务器地址
- 在每次网络请求时动态替换base URL
- 如果没有配置，使用默认地址

### 3. 配置持久化
- 使用 DataStore 保存配置
- 配置在app重启后依然有效
- 可以随时在设置界面修改

## 使用方法

### 第一步：查看电脑IP地址
在电脑上打开命令行，运行：
```cmd
ipconfig
```

找到你的局域网IP地址，例如：`192.168.0.101`

### 第二步：在app中配置
1. 打开app，进入设置界面
2. 在 "API 服务器地址" 输入框中输入：`http://你的IP:8080/`
   - 例如：`http://192.168.0.101:8080/`
3. 在 "MQTT Broker 地址" 输入框中输入：`tcp://你的IP:1883`
   - 例如：`tcp://192.168.0.101:1883`
4. 点击 "保存并连接" 按钮

### 第三步：测试连接
- 如果连接成功，状态会显示 "CONNECTED"
- 然后可以点击 "进入设备列表" 开始使用

## IP地址变化时
当你的电脑IP地址变化时（例如重新连接WiFi）：
1. 在电脑上运行 `ipconfig` 查看新IP
2. 打开app设置界面
3. 修改服务器地址为新IP
4. 点击 "保存并连接"
5. 无需重新编译app！

## 技术实现

### 修改的文件
1. **LumoraDynamicBaseUrlInterceptor.kt** (新建)
   - OkHttp拦截器，动态修改请求URL
   - 从preferences读取配置的base URL
   - 在每次请求时替换host和port

2. **LumoraNetworkModule.kt**
   - 添加 `LumoraDynamicBaseUrlInterceptor` 到OkHttp客户端
   - 拦截器顺序：dynamic URL -> auth -> error -> logging

3. **LumoraSettingsScreen.kt**
   - 添加API服务器地址输入框
   - 添加提示文字，引导用户输入正确格式
   - 保存两个配置：API地址和MQTT地址

4. **LumoraSettingsViewModel.kt**
   - 添加 `apiBaseUrl` StateFlow
   - 添加 `saveApiBaseUrl()` 方法

5. **LumoraPreferences.kt**
   - 已有 `apiBaseUrl` 和 `saveApiBaseUrl()` 方法
   - 使用DataStore持久化存储

### 工作流程
```
用户输入新IP
    ↓
保存到 DataStore
    ↓
网络请求发起
    ↓
DynamicBaseUrlInterceptor 拦截
    ↓
从 DataStore 读取配置的URL
    ↓
替换请求的 host 和 port
    ↓
发送到新的服务器地址
```

## 注意事项

1. **URL格式要求**：
   - API地址必须以 `http://` 开头，以 `/` 结尾
   - MQTT地址必须以 `tcp://` 开头
   - 端口号必须正确（API: 8080, MQTT: 1883）

2. **网络要求**：
   - 手机和电脑必须在同一个WiFi网络
   - 电脑防火墙必须允许端口 8080 和 1883
   - 仿真平台必须正在运行

3. **首次使用**：
   - 首次打开app时，会使用默认IP（192.168.0.101）
   - 如果你的电脑IP不同，需要先配置正确的IP

## 测试步骤

1. 确保仿真平台正在运行
2. 打开app，进入设置
3. 输入正确的IP地址
4. 点击 "保存并连接"
5. 查看连接状态
6. 进入设备列表，点击 "+" 添加设备
7. 应该能看到所有38个设备
8. 添加设备后，应该出现在设备列表中

## 优势

✅ 无需重新编译app  
✅ IP变化时快速切换  
✅ 配置持久化保存  
✅ 用户友好的界面  
✅ 支持真机和模拟器  
