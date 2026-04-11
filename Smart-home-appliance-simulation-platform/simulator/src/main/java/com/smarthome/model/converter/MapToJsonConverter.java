package com.smarthome.model.converter;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Type;
import java.util.Map;

@Slf4j
@Converter
public class MapToJsonConverter implements AttributeConverter<Map<String, Object>, String> {
    
    private final Gson gson = new Gson();
    private final Type type = new TypeToken<Map<String, Object>>() {}.getType();
    
    @Override
    public String convertToDatabaseColumn(Map<String, Object> attribute) {
        if (attribute == null) {
            return null;
        }
        return gson.toJson(attribute);
    }
    
    @Override
    public Map<String, Object> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            // 先解析为 JsonElement 检查类型
            JsonElement element = JsonParser.parseString(dbData);
            if (element.isJsonObject()) {
                return gson.fromJson(dbData, type);
            } else {
                log.warn("数据库中的数据不是 JSON 对象，实际类型: {}，数据: {}", 
                    element.getClass().getSimpleName(), dbData);
                return null;
            }
        } catch (Exception e) {
            log.error("解析 JSON 数据失败: {}，数据: {}", e.getMessage(), dbData);
            return null;
        }
    }
}
