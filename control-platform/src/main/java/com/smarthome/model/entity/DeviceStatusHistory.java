package com.smarthome.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_status_history", indexes = {
    @Index(name = "idx_device_id", columnList = "deviceId"),
    @Index(name = "idx_device_type", columnList = "deviceType"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_change_reason", columnList = "changeReason"),
    @Index(name = "idx_command_id", columnList = "commandId"),
    @Index(name = "idx_recorded_at", columnList = "recordedAt"),
    @Index(name = "idx_device_time", columnList = "deviceId,recordedAt")
})
@Data
public class DeviceStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(name = "device_name", length = 100)
    private String deviceName;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "previous_status", length = 20)
    private String previousStatus;

    @Column(name = "properties", columnDefinition = "JSON")
    private String properties;

    @Column(name = "previous_properties", columnDefinition = "JSON")
    private String previousProperties;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_reason", nullable = false, length = 20)
    private ChangeReason changeReason = ChangeReason.COMMAND;

    @Column(name = "command_id")
    private Long commandId;

    @Column(name = "triggered_by", length = 100)
    private String triggeredBy;

    @Column(name = "location", length = 50)
    private String location;

    @Column(name = "room", length = 50)
    private String room;

    @CreationTimestamp
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    public enum ChangeReason {
        COMMAND, AUTO, SCHEDULE, MANUAL, SYSTEM, SENSOR
    }
}
