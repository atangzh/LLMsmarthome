package com.smarthome.model.dto;

import lombok.Data;

@Data
public class TextRequest {
    private String text;
    private String sessionId;
}
