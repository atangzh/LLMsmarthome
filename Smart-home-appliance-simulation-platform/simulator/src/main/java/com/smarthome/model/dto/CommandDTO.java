package com.smarthome.model.dto;

import lombok.Data;
import java.util.Map;

@Data
public class CommandDTO {
    private String cmd;
    private Map<String, Object> params;
}
