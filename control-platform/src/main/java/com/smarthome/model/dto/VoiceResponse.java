package com.smarthome.model.dto;

import lombok.Data;

@Data
public class VoiceResponse {
    private String text;
    private String audioUrl;
    private boolean success;
    private String message;
}
