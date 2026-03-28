package com.smarthome.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.smarthome.ai.DeepSeekService;
import com.smarthome.conversation.ConversationService;
import com.smarthome.mqtt.MqttMessageHandler;
import com.smarthome.mqtt.MqttService;
import com.smarthome.model.dto.DeviceStatus;
import com.smarthome.model.dto.TextResponse;
import com.smarthome.model.entity.Device;
import com.smarthome.scene.SceneService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class VoiceControlService {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private MqttService mqttService;

    @Autowired
    private MqttMessageHandler mqttMessageHandler;

    @Autowired
    private SceneService sceneService;

    @Autowired
    private DeviceLogService deviceLogService;

    @Autowired
    private ParentControlService parentControlService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private Gson gson;

    public TextResponse processTextCommand(String text, String sessionId) {
        try {
            if (sessionId == null || !conversationService.sessionExists(sessionId)) {
                sessionId = conversationService.createSession();
            }

            conversationService.addMessage(sessionId, "user", text);

            JsonArray history = conversationService.getConversationHistory(sessionId);
            log.info("当前对话历史（最近{}轮）: {}", history.size() / 2, history);

            JsonObject aiResponse = deepSeekService.generateResponse(text, history);

            if (aiResponse == null) {
                TextResponse errorResponse = new TextResponse();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("AI服务暂时不可用");
                return errorResponse;
            }

            conversationService.addMessage(sessionId, "assistant", aiResponse.toString());

            return processAIResponse(aiResponse, sessionId, history);

        } catch (Exception e) {
            log.error("处理文本命令失败", e);
            TextResponse response = new TextResponse();
            response.setSuccess(false);
            response.setMessage("处理失败: " + e.getMessage());
            return response;
        }
    }

    private TextResponse processAIResponse(JsonObject aiResponse, String sessionId, JsonArray history) {
        TextResponse response = new TextResponse();
        
        if (!aiResponse.has("message") || aiResponse.get("message").isJsonNull()) {
            response.setSuccess(false);
            response.setMessage("AI响应格式错误");
            return response;
        }
        
        response.setResponse(aiResponse.get("message").getAsString());
        
        if (!aiResponse.has("confidence")) {
            response.setSuccess(false);
            return response;
        }
        
        response.setSuccess(aiResponse.get("confidence").getAsDouble() > 0.3);

        if (!aiResponse.has("intent")) {
            response.setSuccess(false);
            return response;
        }
        
        String intent = aiResponse.get("intent").getAsString();

        log.info("AI 响应 - 意图: {}, 置信度: {}, 消息: {}", 
                intent, aiResponse.get("confidence").getAsDouble(), aiResponse.get("message").getAsString());

        switch (intent) {
            case "device_control":
                handleDeviceControl(aiResponse, response, history);
                break;
            case "scene_control":
                handleSceneControl(aiResponse, response);
                break;
            case "query_status":
                handleQueryStatus(response);
                break;
            case "chat":
                response.setSuccess(true);
                response.setMessage(aiResponse.get("message").getAsString());
                break;
            case "ambiguous":
                response.setSuccess(false);
                response.setMessage("抱歉，我不太理解您的意思。能否再详细说明一下？");
                break;
            default:
                response.setSuccess(false);
                response.setMessage("无法识别的指令");
        }

        return response;
    }

    private void handleDeviceControl(JsonObject aiResponse, TextResponse response, JsonArray history) {
        try {
            log.info("开始处理设备控制 - AI响应: {}", aiResponse);
            
            String deviceType = aiResponse.get("deviceType").getAsString();
            String action = aiResponse.has("action") && !aiResponse.get("action").isJsonNull() ? aiResponse.get("action").getAsString() : "";
            
            log.info("设备类型: {}, 操作: {}", deviceType, action);
            
            if (action == null || action.trim().isEmpty()) {
                log.warn("AI返回的action为空，根据设备类型推断默认action");
                action = "toggle";
                log.info("使用默认action: {}", action);
            }
            
            JsonObject parameters = new JsonObject();
            if (aiResponse.has("parameters")) {
                try {
                    parameters = aiResponse.getAsJsonObject("parameters");
                } catch (ClassCastException e) {
                    log.warn("parameters不是JsonObject类型，创建空对象: {}", e.getMessage());
                    parameters = new JsonObject();
                }
            }

            Map<String, JsonObject> allDevices = mqttMessageHandler.getAllDeviceStatuses();
            log.info("MQTT缓存中的设备数量: {}", allDevices.size());
            log.info("MQTT缓存中的设备: {}", allDevices.keySet());
            
            String targetDeviceId = null;
            String deviceName = null;

            if (aiResponse.has("deviceId") && !aiResponse.get("deviceId").isJsonNull()) {
                targetDeviceId = aiResponse.get("deviceId").getAsString();
                log.info("AI返回了设备ID: {}", targetDeviceId);
            } else {
                String mappedDeviceType = mapDeviceType(deviceType);
                log.info("查找设备 - AI返回类型: {}, 映射后类型: {}", deviceType, mappedDeviceType);
                
                for (Map.Entry<String, JsonObject> entry : allDevices.entrySet()) {
                    JsonObject device = entry.getValue();
                    if (device.has("type") && device.get("type").getAsString().equals(mappedDeviceType)) {
                        targetDeviceId = entry.getKey();
                        deviceName = device.has("name") ? device.get("name").getAsString() : deviceType;
                        log.info("找到匹配设备 - ID: {}, 类型: {}", targetDeviceId, mappedDeviceType);
                        break;
                    }
                }

                if (targetDeviceId == null) {
                    log.info("MQTT缓存中未找到设备，从数据库中查找");
                    var devices = deviceService.getDevicesByType(mappedDeviceType);
                    log.info("数据库中找到的设备数量: {}", devices.size());
                    if (!devices.isEmpty()) {
                        var device = devices.get(0);
                        targetDeviceId = device.getId();
                        deviceName = device.getName();
                        log.info("从数据库找到匹配设备 - ID: {}, 类型: {}", targetDeviceId, mappedDeviceType);
                    } else {
                        log.warn("数据库中也没有找到类型为 {} 的设备，自动创建设备", mappedDeviceType);
                        
                        String defaultDeviceName = getDefaultDeviceName(mappedDeviceType);
                        String newDeviceId = mappedDeviceType + "_" + System.currentTimeMillis();
                        
                        try {
                            Device newDevice = new Device();
                            newDevice.setId(newDeviceId);
                            newDevice.setName(defaultDeviceName);
                            newDevice.setType(mappedDeviceType);
                            newDevice.setCreatedAt(java.time.LocalDateTime.now());
                            
                            Device createdDevice = deviceService.createDevice(newDevice);
                            targetDeviceId = createdDevice.getId();
                            deviceName = createdDevice.getName();
                            
                            log.info("✅ 自动创建设备成功 - ID: {}, 名称: {}, 类型: {}", targetDeviceId, deviceName, mappedDeviceType);
                            
                            boolean shouldAutoStart = "turnOn".equals(action);
                            mqttService.publishDeviceCreate(newDeviceId, mappedDeviceType, defaultDeviceName, shouldAutoStart);
                            
                        } catch (Exception e) {
                            log.error("❌ 自动创建设备失败: {}", e.getMessage(), e);
                            response.setSuccess(false);
                            response.setMessage("创建设备失败: " + e.getMessage());
                            return;
                        }
                    }
                }
            }

            log.info("最终设备ID: {}, 设备名称: {}", targetDeviceId, deviceName);

            if (targetDeviceId != null) {
                String finalDeviceName = deviceName != null ? deviceName : deviceType;
                String finalDeviceType = mapDeviceType(deviceType);
                
                if (!parentControlService.isUserWithinTimeLimit(null)) {
                    response.setSuccess(false);
                    response.setMessage("当前时间不允许控制设备");
                    log.warn("用户超出时间限制，无法控制设备");
                    return;
                }

                if (!parentControlService.canUserControlDevice(null, targetDeviceId, finalDeviceType)) {
                    response.setSuccess(false);
                    response.setMessage("家长控制阻止了此操作");
                    log.warn("家长控制阻止了设备控制 - 设备ID: {}", targetDeviceId);
                    return;
                }

                mqttService.sendCommand(targetDeviceId, action, parameters);
                response.setSuccess(true);
                
                if (aiResponse.has("message") && !aiResponse.get("message").isJsonNull()) {
                    response.setMessage(aiResponse.get("message").getAsString());
                } else {
                    response.setMessage("设备控制成功");
                }
                
                log.info("设备控制成功 - 设备ID: {}, 操作: {}, 参数: {}", targetDeviceId, action, parameters);

                Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                Map<String, Object> paramsMap = gson.fromJson(parameters, mapType);
                
                deviceLogService.logDeviceOperation(
                        targetDeviceId, 
                        finalDeviceName, 
                        action, 
                        paramsMap, 
                        "success", 
                        null, 
                        "system"
                );
            } else {
                response.setSuccess(false);
                response.setMessage("未找到指定的设备: " + deviceType);
                log.warn("未找到设备类型: {} (映射后: {}), 可用设备: {}", deviceType, mapDeviceType(deviceType), allDevices.keySet());
            }

        } catch (Exception e) {
            log.error("设备控制失败", e);
            response.setSuccess(false);
            response.setMessage("设备控制失败: " + e.getMessage());
        }
    }

    private String mapDeviceType(String aiDeviceType) {
        switch (aiDeviceType) {
            case "ac":
            case "air_conditioner":
            case "air_conditioners":
                return "air_conditioner";
            case "tv":
            case "television":
            case "televisions":
            case "smart_tv":
                return "smart_tv";
            case "light":
            case "lights":
            case "light_strip":
            case "light_strips":
            case "desk_lamp":
            case "desk_lamps":
            case "floor_lamp":
            case "floor_lamps":
            case "ambilight":
            case "灯带":
            case "氛围灯":
            case "灯条":
            case "台灯":
            case "书桌灯":
            case "落地灯":
            case "立灯":
            case "灯":
            case "灯光":
            case "电灯":
                return "light";
            case "ceiling_light":
            case "ceiling_lights":
            case "智能顶灯":
            case "顶灯":
            case "吊灯":
                return "ceiling_light";
            case "curtain":
            case "curtains":
            case "窗帘":
                return "curtain";
            case "washing_machine":
            case "washing_machines":
            case "洗衣机":
                return "washing_machine";
            case "refrigerator":
            case "refrigerators":
            case "冰箱":
                return "refrigerator";
            case "robot_vacuum":
            case "robot_vacuums":
            case "扫地机器人":
            case "扫地机":
                return "robot_vacuum";
            case "smart_lock":
            case "smart_locks":
            case "智能门锁":
            case "门锁":
                return "smart_lock";
            case "smart_speaker":
            case "smart_speakers":
            case "智能音箱":
            case "音箱":
            case "音响":
                return "smart_speaker";
            default:
                return aiDeviceType;
        }
    }

    private void handleSceneControl(JsonObject aiResponse, TextResponse response) {
        try {
            if (!aiResponse.has("sceneId")) {
                log.warn("AI 响应中缺少 sceneId 字段");
                response.setSuccess(false);
                response.setMessage("场景ID缺失");
                return;
            }

            String sceneId = aiResponse.get("sceneId").getAsString();
            
            if (sceneId == null || sceneId.trim().isEmpty()) {
                log.warn("AI 响应中 sceneId 为空，可能是错误识别");
                response.setSuccess(false);
                response.setMessage("场景ID为空，请明确指定场景名称");
                return;
            }
            
            String sceneName = aiResponse.has("sceneName") ? aiResponse.get("sceneName").getAsString() : sceneId;

            sceneService.executeScene(sceneId);
            response.setSuccess(true);
            response.setMessage("场景执行成功: " + sceneName);
            log.info("场景执行成功: {}", sceneId);

        } catch (Exception e) {
            log.error("场景控制失败", e);
            response.setSuccess(false);
            response.setMessage("场景执行失败: " + e.getMessage());
        }
    }

    private void handleQueryStatus(TextResponse response) {
        try {
            Map<String, JsonObject> allDevices = mqttMessageHandler.getAllDeviceStatuses();
            List<DeviceStatus> deviceStatuses = new ArrayList<>();

            for (Map.Entry<String, JsonObject> entry : allDevices.entrySet()) {
                JsonObject device = entry.getValue();
                DeviceStatus status = new DeviceStatus();
                status.setDeviceId(entry.getKey());
                status.setDeviceName(device.has("name") ? device.get("name").getAsString() : "未知设备");
                status.setStatus(device.has("status") ? device.get("status").getAsString() : "unknown");
                
                if (device.has("properties")) {
                    Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
                    Map<String, Object> properties = gson.fromJson(device.get("properties"), mapType);
                    status.setProperties(properties);
                } else {
                    status.setProperties(null);
                }
                
                deviceStatuses.add(status);
            }

            response.setDeviceStatuses(deviceStatuses.toArray(new DeviceStatus[0]));

        } catch (Exception e) {
            log.error("查询设备状态失败", e);
        }
    }

    private String getDefaultDeviceName(String deviceType) {
        switch (deviceType) {
            case "air_conditioner":
                return "智能空调";
            case "ceiling_light":
                return "智能顶灯";
            case "light_strip":
                return "智能灯带";
            case "desk_lamp":
                return "智能台灯";
            case "curtain":
                return "智能窗帘";
            case "window_tint":
                return "智能变色玻璃";
            case "sleep_aid_lamp":
                return "智能床头呼吸灯";
            case "floor_strip":
                return "智能感应踢脚灯";
            case "ambilight":
                return "智能氛围灯";
            case "air_purifier":
                return "空气净化器";
            case "humidifier":
                return "加湿器";
            case "heater":
                return "电暖器";
            case "window_actuator":
                return "智能窗户开合器";
            case "air_monitor":
                return "空气质量监测仪";
            case "towel_heater":
                return "智能毛巾加热架";
            case "smart_lock":
                return "智能门锁";
            case "camera":
                return "智能摄像头";
            case "smoke_detector":
                return "烟雾探测器";
            case "motion_sensor":
                return "人体感应器";
            case "water_leak_sensor":
                return "水浸传感器";
            case "door_sensor":
                return "门磁传感器";
            case "smart_doorbell":
                return "智能可视门铃";
            case "smart_safe":
                return "智能保险箱";
            case "vibration_sensor":
                return "震动传感器";
            case "refrigerator":
                return "智能冰箱";
            case "water_heater":
                return "热水器";
            case "washing_machine":
                return "洗衣机";
            case "laundry_center":
                return "智能洗烘一体机";
            case "coffee_maker":
                return "智能咖啡机";
            case "smart_toilet":
                return "智能马桶";
            case "smart_oven":
                return "智能烤箱";
            case "smart_microwave":
                return "智能微波炉";
            case "dishwasher":
                return "智能洗碗机";
            case "smart_bike":
                return "智能健身车";
            case "robot_vacuum":
                return "扫地机器人";
            case "tv":
                return "智能电视";
            default:
                return "智能设备";
        }
    }

    public void clearConversation(String sessionId) {
        conversationService.clearConversation(sessionId);
    }
}
