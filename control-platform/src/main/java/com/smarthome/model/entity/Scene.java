package com.smarthome.model.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Scene {
    private String id;
    private String name;
    private String description;
    private String[] deviceIds;
    private String[] actions;
    private LocalDateTime createdAt;
    private LocalDateTime lastExecuted;
}
