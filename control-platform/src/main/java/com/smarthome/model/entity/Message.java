package com.smarthome.model.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Message {
    private String role;
    private String content;
    private LocalDateTime timestamp;
}
