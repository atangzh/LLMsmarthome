package com.smarthome.controller;

import com.smarthome.model.dto.TextRequest;
import com.smarthome.model.dto.TextResponse;
import com.smarthome.model.dto.VoiceRequest;
import com.smarthome.model.dto.VoiceResponse;
import com.smarthome.service.VoiceControlService;
import com.smarthome.conversation.ConversationService;
import com.smarthome.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(
    origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002", "http://localhost:3003", "http://127.0.0.1:3000", "http://127.0.0.1:3001", "http://127.0.0.1:3002", "http://127.0.0.1:3003"},
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
    allowedHeaders = {"*"},
    allowCredentials = "true",
    maxAge = 3600
)
public class VoiceControlController {

    @Autowired
    private VoiceControlService voiceControlService;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private DeviceService deviceService;

    @PostMapping("/voice")
    public ResponseEntity<VoiceResponse> processVoice(@RequestBody VoiceRequest request) {
        log.info("收到语音请求: SessionId={}", request.getSessionId());

        VoiceResponse response = new VoiceResponse();
        try {
            TextRequest textRequest = new TextRequest();
            textRequest.setText("");
            textRequest.setSessionId(request.getSessionId());

            TextResponse textResponse = voiceControlService.processTextCommand("", request.getSessionId());
            response.setText(textResponse.getResponse());
            response.setSuccess(textResponse.isSuccess());
            response.setMessage(textResponse.getMessage());

        } catch (Exception e) {
            log.error("处理语音请求失败", e);
            response.setSuccess(false);
            response.setMessage("语音处理失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/text", consumes = "application/json;charset=UTF-8")
    public ResponseEntity<TextResponse> processText(@RequestBody TextRequest request) {
        log.info("收到文本请求: Text={}, SessionId={}", request.getText(), request.getSessionId());

        TextResponse response = voiceControlService.processTextCommand(request.getText(), request.getSessionId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/conversation/{sessionId}")
    public ResponseEntity<Void> clearConversation(@PathVariable String sessionId) {
        log.info("清除对话: SessionId={}", sessionId);
        voiceControlService.clearConversation(sessionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/session/new")
    public ResponseEntity<String> createSession() {
        try {
            String sessionId = conversationService.createSession();
            log.info("创建会话成功: {}", sessionId);
            return ResponseEntity.ok(sessionId);
        } catch (Exception e) {
            log.error("创建会话失败", e);
            return ResponseEntity.status(500).body("创建会话失败: " + e.getMessage());
        }
    }

    @PostMapping("/command")
    public ResponseEntity<Void> sendCommand(@RequestBody Map<String, Object> request) {
        log.info("收到命令请求: {}", request);
        
        try {
            String deviceId = (String) request.get("deviceId");
            String action = (String) request.get("action");
            @SuppressWarnings("unchecked")
            Map<String, Object> params = (Map<String, Object>) request.get("params");
            
            if (deviceId == null || action == null) {
                log.error("命令参数不完整: deviceId={}, action={}", deviceId, action);
                return ResponseEntity.badRequest().build();
            }
            
            Map<String, Object> command = new java.util.HashMap<>();
            String cmd = convertActionToCommand(action);
            command.put("cmd", cmd);
            if (params != null) {
                command.put("params", params);
            } else {
                command.put("params", new java.util.HashMap<>());
            }
            
            deviceService.sendCommand(deviceId, command);
            log.info("命令发送成功: deviceId={}, action={}, cmd={}", deviceId, action, cmd);
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            log.error("发送命令失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private String convertActionToCommand(String action) {
        switch (action) {
            case "on":
                return "on";
            case "off":
                return "off";
            case "setProperty":
                return "set_property";
            default:
                return action;
        }
    }
}
