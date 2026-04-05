package com.smarthome.model.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Conversation {
    private String sessionId;
    private String userId;
    private Message[] messages;
    private LocalDateTime lastUpdated;
}
