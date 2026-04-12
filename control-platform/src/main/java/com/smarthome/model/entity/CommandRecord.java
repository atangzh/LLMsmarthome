package com.smarthome.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "command_records", indexes = {
    @Index(name = "idx_command_id", columnList = "commandId"),
    @Index(name = "idx_device_id", columnList = "deviceId"),
    @Index(name = "idx_user_id", columnList = "userId"),
    @Index(name = "idx_session_id", columnList = "sessionId"),
    @Index(name = "idx_intent", columnList = "intent"),
    @Index(name = "idx_execution_status", columnList = "executionStatus"),
    @Index(name = "idx_command_type", columnList = "commandType"),
    @Index(name = "idx_created_at", columnList = "createdAt")
})
@Data
public class CommandRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "command_id", nullable = false, unique = true, length = 100)
    private String commandId;

    @Enumerated(EnumType.STRING)
    @Column(name = "command_type", nullable = false, length = 20)
    private CommandType commandType = CommandType.MANUAL;

    @Column(name = "command_text", columnDefinition = "TEXT")
    private String commandText;

    @Column(name = "intent", length = 50)
    private String intent;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "device_id", length = 100)
    private String deviceId;

    @Column(name = "action", length = 50)
    private String action;

    @Column(name = "parameters", columnDefinition = "JSON")
    private String parameters;

    @Column(name = "ai_response", columnDefinition = "TEXT")
    private String aiResponse;

    @Column(name = "ai_confidence")
    private Double aiConfidence;

    @Column(name = "ai_model", length = 50)
    private String aiModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "execution_status", nullable = false, length = 20)
    private ExecutionStatus executionStatus = ExecutionStatus.PENDING;

    @Column(name = "execution_result", columnDefinition = "TEXT")
    private String executionResult;

    @Column(name = "execution_duration_ms")
    private Integer executionDurationMs;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "device_response", columnDefinition = "TEXT")
    private String deviceResponse;

    @Column(name = "device_status_after", columnDefinition = "JSON")
    private String deviceStatusAfter;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public enum CommandType {
        VOICE, TEXT, MANUAL, AUTO, SCENE
    }

    public enum ExecutionStatus {
        PENDING, SUCCESS, FAILED, TIMEOUT, REJECTED
    }
}
