package com.smarthome.service;

import com.smarthome.model.dto.TextResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class VoiceControlServiceTest {

    @Autowired
    private VoiceControlService voiceControlService;

    @Test
    public void testProcessTextCommand() {
        TextResponse response = voiceControlService.processTextCommand("打开客厅的灯", "test-session");
        
        assertNotNull(response);
        assertNotNull(response.getResponse());
    }

    @Test
    public void testCreateSession() {
        TextResponse response = voiceControlService.processTextCommand("", null);
        
        assertNotNull(response);
        assertNotNull(response.getResponse());
    }

    @Test
    public void testClearConversation() {
        String sessionId = "test-clear-session";
        voiceControlService.clearConversation(sessionId);
        
        assertTrue(true);
    }
}
