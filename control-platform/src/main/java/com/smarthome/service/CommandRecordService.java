package com.smarthome.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smarthome.model.entity.CommandRecord;
import com.smarthome.model.entity.DeviceStatusHistory;
import com.smarthome.repository.CommandRecordRepository;
import com.smarthome.repository.DeviceStatusHistoryRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
public class CommandRecordService {

    @Autowired
    private CommandRecordRepository commandRecordRepository;

    @Autowired
    private DeviceStatusHistoryRepository deviceStatusHistoryRepository;

    @Autowired
    private Gson gson;

    /**
     * 创建指令记录
     */
    @Transactional
    public CommandRecord createCommandRecord(String commandText, String commandType, String sessionId, Long userId, String username) {
        try {
            CommandRecord record = new CommandRecord();
            record.setCommandId(UUID.randomUUID().toString());
            record.setCommandText(commandText);
            record.setCommandType(CommandRecord.CommandType.valueOf(commandType));
            record.setSessionId(sessionId);
            record.setUserId(userId);
            record.setUsername(username);
            record.setExecutionStatus(CommandRecord.ExecutionStatus.PENDING);

            // 获取请求信息
            setRequestInfo(record);

            CommandRecord saved = commandRecordRepository.save(record);
            log.info("✅ 指令记录已创建: {}", saved.getCommandId());
            return saved;
        } catch (Exception e) {
            log.error("❌ 创建指令记录失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 更新 AI 解析结果
     */
    @Transactional
    public void updateAIResult(Long commandId, JsonObject aiResponse, String aiModel) {
        try {
            CommandRecord record = commandRecordRepository.findById(commandId).orElse(null);
            if (record == null) {
                log.warn("未找到指令记录: {}", commandId);
                return;
            }

            if (aiResponse != null) {
                record.setAiResponse(aiResponse.toString());

                if (aiResponse.has("intent") && !aiResponse.get("intent").isJsonNull()) {
                    record.setIntent(aiResponse.get("intent").getAsString());
                }

                if (aiResponse.has("deviceType") && !aiResponse.get("deviceType").isJsonNull()) {
                    record.setDeviceType(aiResponse.get("deviceType").getAsString());
                }

                if (aiResponse.has("deviceId") && !aiResponse.get("deviceId").isJsonNull()) {
                    record.setDeviceId(aiResponse.get("deviceId").getAsString());
                }

                if (aiResponse.has("action") && !aiResponse.get("action").isJsonNull()) {
                    record.setAction(aiResponse.get("action").getAsString());
                }

                if (aiResponse.has("parameters")) {
                    record.setParameters(aiResponse.get("parameters").toString());
                }

                if (aiResponse.has("confidence") && !aiResponse.get("confidence").isJsonNull()) {
                    record.setAiConfidence(aiResponse.get("confidence").getAsDouble());
                }

                record.setAiModel(aiModel);
            }

            commandRecordRepository.save(record);
            log.debug("✅ 指令记录 AI 结果已更新: {}", commandId);
        } catch (Exception e) {
            log.error("❌ 更新 AI 结果失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 更新指令执行状态
     */
    @Transactional
    public void updateExecutionStatus(Long commandId, CommandRecord.ExecutionStatus status, String result, String errorMessage) {
        try {
            CommandRecord record = commandRecordRepository.findById(commandId).orElse(null);
            if (record == null) {
                log.warn("未找到指令记录: {}", commandId);
                return;
            }

            record.setExecutionStatus(status);
            record.setExecutionResult(result);
            record.setErrorMessage(errorMessage);

            if (status == CommandRecord.ExecutionStatus.SUCCESS || 
                status == CommandRecord.ExecutionStatus.FAILED ||
                status == CommandRecord.ExecutionStatus.TIMEOUT) {
                record.setCompletedAt(LocalDateTime.now());
                
                // 计算执行时长
                if (record.getExecutedAt() != null) {
                    record.setExecutionDurationMs(
                        (int) java.time.Duration.between(record.getExecutedAt(), record.getCompletedAt()).toMillis()
                    );
                }
            }

            commandRecordRepository.save(record);
            log.debug("✅ 指令执行状态已更新: {} -> {}", commandId, status);
        } catch (Exception e) {
            log.error("❌ 更新执行状态失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 更新设备响应
     */
    @Transactional
    public void updateDeviceResponse(Long commandId, String deviceResponse, JsonObject deviceStatus) {
        try {
            CommandRecord record = commandRecordRepository.findById(commandId).orElse(null);
            if (record == null) {
                log.warn("未找到指令记录: {}", commandId);
                return;
            }

            record.setDeviceResponse(deviceResponse);
            if (deviceStatus != null) {
                record.setDeviceStatusAfter(deviceStatus.toString());
            }

            commandRecordRepository.save(record);
            log.debug("✅ 设备响应已更新: {}", commandId);
        } catch (Exception e) {
            log.error("❌ 更新设备响应失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 记录设备状态变更
     */
    @Transactional
    public void recordDeviceStatusChange(String deviceId, String deviceName, String deviceType, 
                                         String status, String previousStatus, 
                                         JsonObject properties, JsonObject previousProperties,
                                         DeviceStatusHistory.ChangeReason reason, Long commandId, String triggeredBy) {
        try {
            DeviceStatusHistory history = new DeviceStatusHistory();
            history.setDeviceId(deviceId);
            history.setDeviceName(deviceName);
            history.setDeviceType(deviceType);
            history.setStatus(status);
            history.setPreviousStatus(previousStatus);
            
            if (properties != null) {
                history.setProperties(properties.toString());
            }
            if (previousProperties != null) {
                history.setPreviousProperties(previousProperties.toString());
            }
            
            history.setChangeReason(reason);
            history.setCommandId(commandId);
            history.setTriggeredBy(triggeredBy);

            deviceStatusHistoryRepository.save(history);
            log.debug("✅ 设备状态变更已记录: {} -> {}", deviceId, status);
        } catch (Exception e) {
            log.error("❌ 记录设备状态变更失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 设置执行时间
     */
    @Transactional
    public void setExecutedAt(Long commandId) {
        try {
            CommandRecord record = commandRecordRepository.findById(commandId).orElse(null);
            if (record != null) {
                record.setExecutedAt(LocalDateTime.now());
                commandRecordRepository.save(record);
            }
        } catch (Exception e) {
            log.error("❌ 设置执行时间失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取请求信息
     */
    private void setRequestInfo(CommandRecord record) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                record.setIpAddress(getClientIpAddress(request));
                record.setUserAgent(request.getHeader("User-Agent"));
            }
        } catch (Exception e) {
            log.debug("获取请求信息失败: {}", e.getMessage());
        }
    }

    /**
     * 获取客户端 IP 地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
        };

        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // 如果有多個 IP，取第一個
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        return request.getRemoteAddr();
    }
}
