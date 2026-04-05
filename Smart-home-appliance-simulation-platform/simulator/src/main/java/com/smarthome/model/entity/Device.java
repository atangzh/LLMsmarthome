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
    private Long userId;
    private String name;
    private String type;
    private String status;
    
    @Embedded
    private Position position;
    
    @Convert(converter = MapToJsonConverter.class)
    @Column(columnDefinition = "text")
    private Map<String, Object> properties;
    private boolean isRunning;
    private LocalDateTime createdAt;
    
    @Data
    @Embeddable
    public static class Position {
        private int x;
        private int y;
    }
}
