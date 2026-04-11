package com.smarthome.mqtt;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.smarthome.service.DeviceService;
import com.smarthome.simulator.core.DeviceSimulator;
import com.smarthome.simulator.core.SimulatorManager;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class MqttClientManager {
    
    @Value("${mqtt.broker}")
    private String broker;
    
    @Value("${mqtt.client-id}")
    private String clientId;
    
    @Value("${mqtt.timeout}")
    private int timeout;
    
    @Value("${mqtt.keepalive}")
    private int keepalive;
    
    @Value("${mqtt.username:}")
    private String username;
    
    @Value("${mqtt.password:}")
    private String password;
    
    private MqttClient mqttClient;
    private final Gson gson = new Gson();
    private final Map<String, DeviceSimulator> deviceSimulators = new ConcurrentHashMap<>();
    private final Map<String, String> deviceNames = new ConcurrentHashMap<>();
    private final SimulatorManager simulatorManager;
    private final DeviceService deviceService;
    
    public MqttClientManager(@Lazy SimulatorManager simulatorManager, @Lazy DeviceService deviceService) {
        this.simulatorManager = simulatorManager;
        this.deviceService = deviceService;
    }
    
    @PostConstruct
    public void init() {
        connect();
        
        // 订阅设备创建主题
        subscribe("smart/home/device/create");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        // 从数据库加载设备并注册到MQTT
        loadAndRegisterDevices();
    }
    
    @PreDestroy
    public void destroy() {
        disconnect();
    }
    
    /**
     * 连接 MQTT Broker
     */
    public void connect() {
        try {
            String resolvedBroker = resolveBroker(broker);
            String uniqueClientId = clientId + "_" + java.util.UUID.randomUUID().toString().substring(0, 8);
            mqttClient = new MqttClient(resolvedBroker, uniqueClientId);
            MqttConnectOptions options = new MqttConnectOptions();
            options.setConnectionTimeout(timeout);
            options.setKeepAliveInterval(keepalive);
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);
            
            // 设置 EMQX 认证凭据
            if (username != null && !username.isEmpty()) {
                options.setUserName(username);
            }
            if (password != null && !password.isEmpty()) {
                options.setPassword(password.toCharArray());
            }
            
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.warn("MQTT 连接断开: {}", cause.getMessage());
                }
                
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    handleMessage(topic, message);
                }
                
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // 消息发送完成
                }
            });
            
            mqttClient.connect(options);
            log.info("✅ MQTT 连接成功: {}", resolvedBroker);
        } catch (MqttException e) {
            log.error("❌ MQTT 连接失败: {}", e.getMessage());
        }
    }
    
    /**
     * 断开连接
     */
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                mqttClient.close();
                log.info("MQTT 连接已关闭");
            }
        } catch (MqttException e) {
            log.error("断开 MQTT 连接失败: {}", e.getMessage());
        }
    }
    
    /**
     * 订阅主题
     */
    public void subscribe(String topic) {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.subscribe(topic);
                log.info("📌 已订阅主题: {}", topic);
            } else {
                log.warn("⚠️ 无法订阅主题 {}: MQTT 客户端未连接", topic);
            }
        } catch (MqttException e) {
            log.error("❌ 订阅主题失败: {}", e.getMessage());
        }
    }
    
    /**
     * 发布消息
     */
    public void publish(String topic, String payload) {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                MqttMessage message = new MqttMessage(payload.getBytes());
                message.setQos(1);
                mqttClient.publish(topic, message);
                log.debug("📤 发布消息到 {}: {}", topic, payload);
            }
        } catch (MqttException e) {
            log.error("发布消息失败: {}", e.getMessage());
        }
    }
    
    /**
     * 注册设备仿真器
     */
    public void registerDevice(String deviceId, DeviceSimulator simulator) {
        deviceSimulators.put(deviceId, simulator);
        String controlTopic = "smart/home/control/" + deviceId;
        subscribe(controlTopic);
        log.info("✅ 设备已注册: {} ({})", deviceId, simulator.getDeviceType());
    }
    
    /**
     * 注销设备仿真器
     */
    public void unregisterDevice(String deviceId) {
        deviceSimulators.remove(deviceId);
        log.info("设备已注销: {}", deviceId);
    }
    
    /**
     * 处理接收到的消息
     */
    private void handleMessage(String topic, MqttMessage message) {
        try {
            String payload = new String(message.getPayload());
            log.info("📥 收到消息 [{}]: {}", topic, payload);

            // 处理设备创建请求
            if (topic.equals("smart/home/device/create")) {
                handleDeviceCreate(payload);
                return;
            }

            // 解析主题获取设备ID
            String deviceId = extractDeviceId(topic);
            if (deviceId == null) {
                log.warn("无法从主题中提取设备ID: {}", topic);
                return;
            }

            // 解析指令 - 先检查是否为有效的 JSON 对象
            JsonElement jsonElement;
            try {
                jsonElement = JsonParser.parseString(payload);
            } catch (Exception e) {
                log.error("❌ 无法解析消息内容为 JSON: {}", payload);
                return;
            }

            if (!jsonElement.isJsonObject()) {
                log.error("❌ 消息内容不是 JSON 对象，实际类型: {}，内容: {}",
                    jsonElement.getClass().getSimpleName(), payload);
                return;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> command = gson.fromJson(payload, Map.class);
            
            // 兼容两种命令格式：{"command":"turn_on"} 和 {"cmd":"turn_on","params":{}}
            String cmd = (String) command.get("cmd");
            if (cmd == null) {
                cmd = (String) command.get("command");
            }
            
            // 处理删除命令
            if ("delete".equals(cmd)) {
                handleDeviceDelete(deviceId);
                return;
            }
            
            // 获取设备仿真器
            DeviceSimulator simulator = deviceSimulators.get(deviceId);
            if (simulator == null) {
                log.warn("设备仿真器不存在: {}，尝试自动创建", deviceId);
                
                try {
                    com.smarthome.model.entity.Device device = deviceService.getDeviceById(deviceId);
                    if (device != null) {
                        log.info("从数据库找到设备: {} ({})", deviceId, device.getName());
                        
                        simulator = simulatorManager.createSimulator(deviceId, device.getType());
                        if (simulator != null) {
                            deviceSimulators.put(deviceId, simulator);
                            deviceNames.put(deviceId, device.getName());
                            String controlTopic = "smart/home/control/" + deviceId;
                            subscribe(controlTopic);
                            log.info("✅ 设备仿真器已自动创建并启动: {}", deviceId);
                        } else {
                            log.error("❌ 无法创建设备仿真器: {}", deviceId);
                            return;
                        }
                    } else {
                        log.error("❌ 数据库中未找到设备: {}", deviceId);
                        return;
                    }
                } catch (Exception e) {
                    log.error("❌ 自动创建设备仿真器失败: {}", e.getMessage(), e);
                    return;
                }
            }
            
            // 安全地获取 params，确保它是 Map 类型
            Map<String, Object> params = new HashMap<>();
            Object paramsObj = command.get("params");
            if (paramsObj instanceof Map) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> tempParams = (Map<String, Object>) paramsObj;
                    params = tempParams;
                } catch (ClassCastException e) {
                    log.warn("params 类型转换失败，使用空参数: {}", e.getMessage());
                }
            } else if (paramsObj != null) {
                log.warn("params 不是 Map 类型，实际类型: {}，使用空参数", paramsObj.getClass().getName());
            }
            
            // 执行指令（通过DeviceService以记录日志）
            Map<String, Object> result = deviceService.sendCommand(deviceId, cmd, params);
            
            // 发布状态
            Map<String, Object> status = simulator.getStatus();
            status.put("result", result);
            status.put("name", deviceNames.get(deviceId));
            status.put("isRunning", "on".equals(status.get("status")));
            
            String statusTopic = "smart/home/status/" + deviceId;
            String statusPayload = gson.toJson(status);
            publish(statusTopic, statusPayload);
            
        } catch (Exception e) {
            log.error("处理消息失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 处理设备删除请求
     */
    private void handleDeviceDelete(String deviceId) {
        try {
            log.info("🗑️ 收到设备删除请求: {}", deviceId);
            
            // 从仿真器中移除设备
            DeviceSimulator simulator = deviceSimulators.remove(deviceId);
            if (simulator != null) {
                log.info("✅ 设备仿真器已移除: {}", deviceId);
            }
            
            // 从设备名称映射中移除
            deviceNames.remove(deviceId);
            
            // 从数据库中删除设备
            try {
                deviceService.deleteDevice(deviceId);
                log.info("✅ 设备已从数据库删除: {}", deviceId);
            } catch (Exception e) {
                log.error("❌ 从数据库删除设备失败: {}", e.getMessage());
            }
            
            // 发布删除状态
            Map<String, Object> status = new HashMap<>();
            status.put("status", "deleted");
            status.put("name", deviceNames.get(deviceId));
            status.put("deviceId", deviceId);
            
            String statusTopic = "smart/home/status/" + deviceId;
            String statusPayload = gson.toJson(status);
            publish(statusTopic, statusPayload);
            
            log.info("✅ 设备删除完成: {}", deviceId);
            
        } catch (Exception e) {
            log.error("处理设备删除失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 处理设备创建请求
     */
    private void handleDeviceCreate(String payload) {
        try {
            // 先检查是否为有效的 JSON 对象
            JsonElement jsonElement;
            try {
                jsonElement = JsonParser.parseString(payload);
            } catch (Exception e) {
                log.error("❌ 无法解析设备创建请求为 JSON: {}", payload);
                return;
            }

            if (!jsonElement.isJsonObject()) {
                log.error("❌ 设备创建请求不是 JSON 对象，实际类型: {}，内容: {}",
                    jsonElement.getClass().getSimpleName(), payload);
                return;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> request = gson.fromJson(payload, Map.class);

            String deviceId = (String) request.get("deviceId");
            String deviceType = (String) request.get("deviceType");

            // 处理 deviceName - 可能是字符串或对象 {"value":"名称","action":"confirm"}
            String deviceName = null;
            Object deviceNameObj = request.get("deviceName");
            if (deviceNameObj instanceof String) {
                deviceName = (String) deviceNameObj;
            } else if (deviceNameObj instanceof Map) {
                // 如果是对象，提取 value 字段
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> nameMap = (Map<String, Object>) deviceNameObj;
                    Object valueObj = nameMap.get("value");
                    if (valueObj != null) {
                        deviceName = valueObj.toString();
                    }
                } catch (Exception e) {
                    log.warn("解析 deviceName 对象失败: {}", e.getMessage());
                }
            }

            // 如果 deviceName 为空，使用默认值
            if (deviceName == null || deviceName.isEmpty()) {
                deviceName = deviceType + "_" + deviceId.substring(Math.max(0, deviceId.length() - 4));
                log.warn("deviceName 为空，使用默认值: {}", deviceName);
            }

            Boolean autoStart = request.get("autoStart") != null ?
                Boolean.valueOf(request.get("autoStart").toString()) : false;
            
            log.info("📦 收到设备创建请求: {} ({})", deviceId, deviceName);
            
            // 存储设备名称
            deviceNames.put(deviceId, deviceName);
            
            // 创建设备实体
            com.smarthome.model.entity.Device device = new com.smarthome.model.entity.Device();
            device.setId(deviceId);
            device.setName(deviceName);
            device.setType(deviceType);
            device.setRunning(false);
            device.setCreatedAt(java.time.LocalDateTime.now());
            
            // 处理位置信息
            Object positionObj = request.get("position");
            if (positionObj instanceof Map) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> positionMap = (Map<String, Object>) positionObj;
                    Object xObj = positionMap.get("x");
                    Object yObj = positionMap.get("y");
                    if (xObj != null && yObj != null) {
                        com.smarthome.model.entity.Device.Position position = 
                            new com.smarthome.model.entity.Device.Position();
                        position.setX(((Number) xObj).intValue());
                        position.setY(((Number) yObj).intValue());
                        device.setPosition(position);
                        log.info("📍 设置设备位置: {} (x={}, y={})", deviceId, position.getX(), position.getY());
                    }
                } catch (Exception e) {
                    log.warn("解析位置信息失败: {}", e.getMessage());
                }
            }
            
            // 保存设备到数据库
            try {
                com.smarthome.model.entity.Device savedDevice = deviceService.createDevice(device);
                log.info("✅ 设备已保存到数据库: {} ({})", savedDevice.getId(), savedDevice.getName());
            } catch (Exception e) {
                log.error("❌ 保存设备到数据库失败: {}", e.getMessage());
            }
            
            // 创建设备仿真器
            DeviceSimulator simulator = simulatorManager.createSimulator(deviceId, deviceType);
            if (simulator != null) {
                // 注册设备仿真器
                deviceSimulators.put(deviceId, simulator);
                String controlTopic = "smart/home/control/" + deviceId;
                subscribe(controlTopic);
                
                // 如果需要自动启动，则执行turn_on命令
                if (autoStart) {
                    log.info("🔄 自动启动设备: {}", deviceId);
                    Map<String, Object> startResult = deviceService.sendCommand(deviceId, "turn_on", Map.of());
                    log.info("✅ 设备自动启动结果: {}", startResult);
                }
                
                // 发布设备状态
                Map<String, Object> status = simulator.getStatus();
                status.put("name", deviceName);
                
                // 添加位置信息到状态消息
                if (device.getPosition() != null) {
                    Map<String, Object> positionMap = new HashMap<>();
                    positionMap.put("x", device.getPosition().getX());
                    positionMap.put("y", device.getPosition().getY());
                    status.put("position", positionMap);
                    log.info("📍 发布设备状态包含位置: {} (x={}, y={})", 
                        deviceId, device.getPosition().getX(), device.getPosition().getY());
                }
                
                String statusTopic = "smart/home/status/" + deviceId;
                String statusPayload = gson.toJson(status);
                publish(statusTopic, statusPayload);
                
                log.info("✅ 设备创建成功: {} ({})", deviceId, deviceName);
            } else {
                log.error("❌ 无法创建设备仿真器: {} ({})", deviceId, deviceType);
            }
        } catch (Exception e) {
            log.error("处理设备创建请求失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 从主题中提取设备ID
     */
    private String extractDeviceId(String topic) {
        // smart/home/control/{device_id}
        String[] parts = topic.split("/");
        if (parts.length >= 4) {
            return parts[3];
        }
        return null;
    }
    
    /**
     * 检查连接状态
     */
    public boolean isConnected() {
        return mqttClient != null && mqttClient.isConnected();
    }
    
    /**
     * 获取所有注册的设备ID
     */
    public Map<String, DeviceSimulator> getDeviceSimulators() {
        return deviceSimulators;
    }

    private String resolveBroker(String broker) {
        if (broker == null || broker.isBlank()) {
            return broker;
        }
        try {
            URI uri = new URI(broker);
            String host = uri.getHost();
            if (host == null) {
                return broker;
            }
            if (!isAutoHost(host)) {
                return broker;
            }
            String localIp = findLocalIpv4();
            if (localIp == null) {
                return broker;
            }
            URI replaced = new URI(
                uri.getScheme(),
                uri.getUserInfo(),
                localIp,
                uri.getPort(),
                uri.getPath(),
                uri.getQuery(),
                uri.getFragment()
            );
            return replaced.toString();
        } catch (URISyntaxException e) {
            return broker;
        }
    }

    private boolean isAutoHost(String host) {
        return "auto".equalsIgnoreCase(host)
            || "localhost".equalsIgnoreCase(host)
            || "127.0.0.1".equals(host);
    }

    private String findLocalIpv4() {
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                    continue;
                }
                for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                    if (address instanceof Inet4Address
                        && !address.isLoopbackAddress()
                        && address.isSiteLocalAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                    continue;
                }
                for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                    if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            return null;
        }
        return null;
    }

    /**
     * 从数据库加载设备并注册到MQTT
     */
    private void loadAndRegisterDevices() {
        try {
            java.util.List<com.smarthome.model.entity.Device> devices = deviceService.getAllDevices();
            log.info("从数据库加载了 {} 个设备", devices.size());
            
            for (com.smarthome.model.entity.Device device : devices) {
                String deviceId = device.getId();
                String deviceType = device.getType();
                String deviceName = device.getName();
                
                log.info("注册设备: {} ({})", deviceId, deviceName);
                
                // 存储设备名称
                deviceNames.put(deviceId, deviceName);
                
                // 创建设备仿真器
                DeviceSimulator simulator = simulatorManager.createSimulator(deviceId, deviceType);
                if (simulator != null) {
                    // 注册设备仿真器
                    deviceSimulators.put(deviceId, simulator);
                    String controlTopic = "smart/home/control/" + deviceId;
                    subscribe(controlTopic);
                    
                    // 发布设备状态
                    Map<String, Object> status = simulator.getStatus();
                    status.put("name", deviceName);
                    status.put("isRunning", "on".equals(status.get("status")));
                    String statusTopic = "smart/home/status/" + deviceId;
                    String statusPayload = gson.toJson(status);
                    publish(statusTopic, statusPayload);
                    
                    log.info("✅ 设备已注册: {} ({})", deviceId, deviceName);
                } else {
                    log.error("❌ 无法创建设备仿真器: {} ({})", deviceId, deviceType);
                }
            }
        } catch (Exception e) {
            log.error("加载设备失败: {}", e.getMessage(), e);
        }
    }
}
