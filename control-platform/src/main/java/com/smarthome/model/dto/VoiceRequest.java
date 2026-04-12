package com.smarthome.model.dto;

import lombok.Data;

@Data
public class VoiceRequest {
    private String audioData;
    private String sessionId;
}
