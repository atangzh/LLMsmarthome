package com.smarthome.service;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.smarthome.model.entity.ParentControl;
import com.smarthome.model.entity.User;
import com.smarthome.repository.ParentControlRepository;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParentControlService {

    private final ParentControlRepository parentControlRepository;
    private final UserRepository userRepository;
    private final Gson gson = new Gson();

    public boolean canUserControlDevice(Long userId, String deviceId, String deviceType) {
        if (userId == null) {
            log.info("userId为null，允许控制设备");
            return true;
        }
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return false;
        }

        if (user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.PARENT) {
            return true;
        }

        List<ParentControl> controls = parentControlRepository.findByChildIdAndIsActive(userId, true);
        
        for (ParentControl control : controls) {
            if (control.getControlType() == ParentControl.ControlType.DEVICE_LIMIT) {
                try {
                    JsonObject value = gson.fromJson(control.getControlValue(), JsonObject.class);
                    
                    if (value == null) {
                        log.warn("家长控制值解析为空: {}", control.getControlValue());
                        continue;
                    }
                    
                    if (value.has("blockedDevices")) {
                        String[] blockedDevices = gson.fromJson(value.get("blockedDevices"), String[].class);
                        for (String blocked : blockedDevices) {
                            if (deviceId.equals(blocked) || deviceType.equals(blocked)) {
                                log.warn("设备 {} 被家长控制阻止", deviceId);
                                return false;
                            }
                        }
                    }
                    
                    if (value.has("allowedDevices")) {
                        String[] allowedDevices = gson.fromJson(value.get("allowedDevices"), String[].class);
                        boolean isAllowed = false;
                        for (String allowed : allowedDevices) {
                            if (deviceId.equals(allowed) || deviceType.equals(allowed)) {
                                isAllowed = true;
                                break;
                            }
                        }
                        if (!isAllowed) {
                            log.warn("设备 {} 不在允许列表中", deviceId);
                            return false;
                        }
                    }
                } catch (Exception e) {
                    log.error("解析家长控制值失败: {}, 值: {}", e.getMessage(), control.getControlValue());
                    // 继续处理下一个控制规则
                }
            }
        }

        return true;
    }

    public boolean isUserWithinTimeLimit(Long userId) {
        if (userId == null) {
            log.info("userId为null，允许在当前时间控制设备");
            return true;
        }
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return false;
        }

        if (user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.PARENT) {
            return true;
        }

        List<ParentControl> controls = parentControlRepository.findByChildIdAndIsActive(userId, true);
        
        for (ParentControl control : controls) {
            if (control.getControlType() == ParentControl.ControlType.TIME_LIMIT) {
                try {
                    JsonElement element = JsonParser.parseString(control.getControlValue());
                    if (!element.isJsonObject()) {
                        log.warn("家长控制值不是 JSON 对象: {}", control.getControlValue());
                        continue;
                    }
                    JsonObject value = element.getAsJsonObject();

                    if (value.has("startTime") && value.has("endTime")) {
                        LocalTime startTime = LocalTime.parse(value.get("startTime").getAsString());
                        LocalTime endTime = LocalTime.parse(value.get("endTime").getAsString());
                        LocalTime now = LocalTime.now();

                        if (now.isBefore(startTime) || now.isAfter(endTime)) {
                            log.warn("用户 {} 超出时间限制", userId);
                            return false;
                        }
                    }
                } catch (Exception e) {
                    log.error("解析家长控制时间限制失败: {}, 值: {}", e.getMessage(), control.getControlValue());
                }
            }
        }

        return true;
    }

    public Map<String, Object> createParentControl(Long parentId, Long childId, 
                                                  ParentControl.ControlType controlType, 
                                                  Map<String, Object> controlValue) {
        User parent = userRepository.findById(parentId).orElse(null);
        User child = userRepository.findById(childId).orElse(null);
        
        if (parent == null || child == null) {
            return createErrorResponse("用户不存在");
        }
        
        if (parent.getRole() == User.UserRole.CHILD) {
            return createErrorResponse("小孩不能设置家长控制");
        }
        
        if (child.getRole() != User.UserRole.CHILD) {
            return createErrorResponse("只能为小孩设置家长控制");
        }

        ParentControl control = new ParentControl();
        control.setParentId(parentId);
        control.setChildId(childId);
        control.setControlType(controlType);
        control.setControlValue(gson.toJson(controlValue));
        control.setIsActive(true);
        control.setCreatedAt(LocalDateTime.now());
        control.setUpdatedAt(LocalDateTime.now());

        parentControlRepository.save(control);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "家长控制规则创建成功");
        response.put("control", control);
        
        log.info("家长控制规则创建成功 - 家长: {}, 小孩: {}, 类型: {}", 
                parent.getUsername(), child.getUsername(), controlType);
        
        return response;
    }

    public Map<String, Object> updateParentControl(Long controlId, Long parentId, 
                                                  Map<String, Object> controlValue) {
        ParentControl control = parentControlRepository.findById(controlId).orElse(null);
        
        if (control == null) {
            return createErrorResponse("控制规则不存在");
        }
        
        if (!control.getParentId().equals(parentId)) {
            return createErrorResponse("无权修改此控制规则");
        }

        control.setControlValue(gson.toJson(controlValue));
        control.setUpdatedAt(LocalDateTime.now());

        parentControlRepository.save(control);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "家长控制规则更新成功");
        response.put("control", control);
        
        return response;
    }

    public Map<String, Object> deleteParentControl(Long controlId, Long parentId) {
        ParentControl control = parentControlRepository.findById(controlId).orElse(null);
        
        if (control == null) {
            return createErrorResponse("控制规则不存在");
        }
        
        if (!control.getParentId().equals(parentId)) {
            return createErrorResponse("无权删除此控制规则");
        }

        parentControlRepository.delete(control);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "家长控制规则删除成功");
        
        return response;
    }

    public List<ParentControl> getParentControls(Long parentId, Long childId) {
        return parentControlRepository.findByParentIdAndChildIdAndIsActive(parentId, childId, true);
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}