# 真实 Android 设备连接设置

## 问题说明

你使用的是真实 Android 设备（IP: 192.168.0.104），而不是模拟器。真实设备无法使用 `10.0.2.2` 访问主机，需要使用电脑的实际 IP 地址。

## 已完成的修改

1. **更新了 base URL**: 从 `http://10.0.2.2:8080/` 改为 `http://192.168.0.101:8080/`
2. **更新了网络安全配置**: 添加了 `192.168.0.101` 到允许列表

## 需要手动完成的步骤

### 1. 配置 Windows 防火墙

需要允许端口 8080 的入站连接。以**管理员身份**运行 PowerShell 或 CMD，执行：

```powershell
netsh advfirewall firewall add rule name="Smart Home Simulator" dir=in action=allow protocol=TCP localport=8080
```

或者通过 Windows 防火墙界面：
1. 打开"Windows Defender 防火墙"
2. 点击"高级设置"
3. 选择"入站规则" → "新建规则"
4. 选择"端口" → 下一步
5. 选择"TCP"，输入端口 `8080` → 下一步
6. 选择"允许连接" → 下一步
7. 全选（域、专用、公用）→ 下一步
8. 输入名称"Smart Home Simulator" → 完成

### 2. 确保设备和电脑在同一网络

- 电脑 IP: `192.168.0.101`
- 手机 IP: `192.168.0.104`
- 两者都在 `192.168.0.x` 网段，应该可以互相访问

### 3. 测试连接

在手机浏览器中访问：
```
http://192.168.0.101:8080/api/devices/discoverable
```

应该能看到 JSON 响应，包含38个设备。

### 4. 重新编译并运行 App

1. 在 Android Studio 中重新编译 App
2. 安装到真实设备
3. 打开 App，进入设备发现页面
4. 应该能看到所有38个设备

## 故障排除

### 如果还是连接失败

1. **检查仿真平台是否运行**
   ```bash
   curl http://localhost:8080/api/devices/discoverable
   ```

2. **检查防火墙规则**
   ```powershell
   netsh advfirewall firewall show rule name="Smart Home Simulator"
   ```

3. **检查端口是否被占用**
   ```powershell
   netstat -ano | findstr :8080
   ```

4. **在手机上测试连接**
   - 打开手机浏览器
   - 访问 `http://192.168.0.101:8080/api/devices/discoverable`
   - 如果能看到 JSON 数据，说明网络连接正常

5. **查看 App 日志**
   - 在 Android Studio 的 Logcat 中搜索 "Lumora" 或 "OkHttp"
   - 查看具体的错误信息

## 切换回模拟器

如果以后要使用模拟器，需要将 `LumoraNetworkModule.kt` 中的 base URL 改回：

```kotlin
.baseUrl("http://10.0.2.2:8080/")
```

## 更好的解决方案（未来改进）

建议在设置页面添加一个"服务器地址"配置项，让用户可以自己输入服务器 IP，这样就可以灵活切换模拟器和真实设备了。
