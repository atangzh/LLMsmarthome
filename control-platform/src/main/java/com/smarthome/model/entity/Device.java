package com.smarthome.model.entity;

import com.smarthome.model.converter.MapToJsonConverter;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Entity
@Table(name = "devices")
public class Device {
    @Id
    private String id;
    private String name;
    private String type;
    private String status;
    
    @Convert(converter = MapToJsonConverter.class)
    @Column(columnDefinition = "text")
    private Map<String, Object> properties;
    private Boolean isRunning;
    
    @Convert(converter = MapToJsonConverter.class)
    @Column(columnDefinition = "text")
    private Map<String, Double> position;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;
    
    @Column(name = "user_id")
    private Long userId;
}
