package com.smarthome.controller;

import com.smarthome.model.entity.CommandRecord;
import com.smarthome.model.entity.DeviceStatusHistory;
import com.smarthome.repository.CommandRecordRepository;
import com.smarthome.repository.DeviceStatusHistoryRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/database")
@CrossOrigin(origins = "*")
public class DatabaseController {

    @Autowired
    private CommandRecordRepository commandRecordRepository;

    @Autowired
    private DeviceStatusHistoryRepository deviceStatusHistoryRepository;

    // ==================== 指令记录 API ====================

    /**
     * 获取指令记录列表
     */
    @GetMapping("/commands")
    public ResponseEntity<Map<String, Object>> getCommands(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String intent,
            @RequestParam(required = false) String status) {
        
        try {
            PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
            
            CommandRecord.ExecutionStatus executionStatus = null;
            if (status != null && !status.isEmpty()) {
                try {
                    executionStatus = CommandRecord.ExecutionStatus.valueOf(status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    log.warn("无效的状态参数: {}", status);
                }
            }
            
            Page<CommandRecord> commandPage = commandRecordRepository.searchCommands(
                deviceId, null, intent, executionStatus, null, null, pageRequest
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("content", commandPage.getContent());
            response.put("totalElements", commandPage.getTotalElements());
            response.put("totalPages", commandPage.getTotalPages());
            response.put("currentPage", commandPage.getNumber());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取指令记录失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取指定设备的指令记录
     */
    @GetMapping("/commands/device/{deviceId}")
    public ResponseEntity<List<CommandRecord>> getDeviceCommands(@PathVariable String deviceId) {
        try {
            List<CommandRecord> commands = commandRecordRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId);
            return ResponseEntity.ok(commands);
        } catch (Exception e) {
            log.error("获取设备指令记录失败", e);
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * 获取指令统计信息
     */
    @GetMapping("/commands/statistics")
    public ResponseEntity<Map<String, Object>> getCommandStatistics() {
        try {
            LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            
            Long totalSuccess = commandRecordRepository.countByExecutionStatusAndCreatedAtAfter(
                CommandRecord.ExecutionStatus.SUCCESS, oneDayAgo
            );
            Long totalFailed = commandRecordRepository.countByExecutionStatusAndCreatedAtAfter(
                CommandRecord.ExecutionStatus.FAILED, oneDayAgo
            );
            Double avgExecutionTime = commandRecordRepository.findAverageExecutionTime(oneDayAgo);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalSuccess24h", totalSuccess != null ? totalSuccess : 0);
            stats.put("totalFailed24h", totalFailed != null ? totalFailed : 0);
            stats.put("successRate24h", calculateSuccessRate(totalSuccess, totalFailed));
            stats.put("avgExecutionTimeMs", avgExecutionTime != null ? avgExecutionTime : 0);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("获取指令统计失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ==================== 设备状态历史 API ====================

    /**
     * 获取设备状态历史
     */
    @GetMapping("/status-history/{deviceId}")
    public ResponseEntity<Map<String, Object>> getDeviceStatusHistory(
            @PathVariable String deviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        try {
            PageRequest pageRequest = PageRequest.of(page, size, Sort.by("recordedAt").descending());
            Page<DeviceStatusHistory> historyPage = deviceStatusHistoryRepository.findByDeviceIdOrderByRecordedAtDesc(deviceId, pageRequest);
            
            Map<String, Object> response = new HashMap<>();
            response.put("content", historyPage.getContent());
            response.put("totalElements", historyPage.getTotalElements());
            response.put("totalPages", historyPage.getTotalPages());
            response.put("currentPage", historyPage.getNumber());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取设备状态历史失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取所有设备状态历史
     */
    @GetMapping("/status-history")
    public ResponseEntity<Map<String, Object>> getAllStatusHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) String status) {
        
        try {
            PageRequest pageRequest = PageRequest.of(page, size, Sort.by("recordedAt").descending());
            
            Page<DeviceStatusHistory> historyPage = deviceStatusHistoryRepository.searchStatusHistory(
                null, deviceType, status, null, null, null, pageRequest
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("content", historyPage.getContent());
            response.put("totalElements", historyPage.getTotalElements());
            response.put("totalPages", historyPage.getTotalPages());
            response.put("currentPage", historyPage.getNumber());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取状态历史失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取设备状态统计
     */
    @GetMapping("/status-history/statistics/{deviceId}")
    public ResponseEntity<Map<String, Object>> getDeviceStatusStatistics(@PathVariable String deviceId) {
        try {
            LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
            
            Long statusChanges = deviceStatusHistoryRepository.countStatusChangesByDevice(deviceId, oneDayAgo);
            List<DeviceStatusHistory> recentHistory = deviceStatusHistoryRepository.findRecentByDeviceId(deviceId, oneDayAgo);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("statusChanges24h", statusChanges != null ? statusChanges : 0);
            stats.put("recentHistoryCount", recentHistory.size());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("获取设备状态统计失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ==================== 综合统计 API ====================

    /**
     * 获取系统概览统计
     */
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        try {
            LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            
            // 指令统计
            Long successCommands = commandRecordRepository.countByExecutionStatusAndCreatedAtAfter(
                CommandRecord.ExecutionStatus.SUCCESS, oneDayAgo
            );
            Long failedCommands = commandRecordRepository.countByExecutionStatusAndCreatedAtAfter(
                CommandRecord.ExecutionStatus.FAILED, oneDayAgo
            );
            
            Map<String, Object> overview = new HashMap<>();
            overview.put("commands24h", Map.of(
                "success", successCommands != null ? successCommands : 0,
                "failed", failedCommands != null ? failedCommands : 0,
                "successRate", calculateSuccessRate(successCommands, failedCommands)
            ));
            
            // 平均执行时间
            Double avgTime = commandRecordRepository.findAverageExecutionTime(oneDayAgo);
            overview.put("avgExecutionTimeMs", avgTime != null ? Math.round(avgTime) : 0);
            
            return ResponseEntity.ok(overview);
        } catch (Exception e) {
            log.error("获取系统概览失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ==================== 辅助方法 ====================

    private double calculateSuccessRate(Long success, Long failed) {
        long s = success != null ? success : 0;
        long f = failed != null ? failed : 0;
        long total = s + f;
        return total > 0 ? Math.round((double) s / total * 10000) / 100.0 : 0;
    }
}
