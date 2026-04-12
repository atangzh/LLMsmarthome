package com.smarthome.controller;

import com.smarthome.service.BaiduVoiceService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/voice")
@CrossOrigin(origins = "*")
public class VoiceRecognitionController {

    @Autowired
    private BaiduVoiceService baiduVoiceService;

    @PostMapping("/recognize")
    public ResponseEntity<?> recognizeSpeech(@RequestBody VoiceRecognitionRequest request) {
        try {
            log.info("收到语音识别请求, 音频长度: {} bytes", request.getLen());

            String result = baiduVoiceService.recognizeSpeech(
                    request.getSpeech(),
                    request.getFormat(),
                    request.getLen(),
                    request.getRate(),
                    request.getChannel()
            );

            log.info("语音识别成功: {}", result);
            return ResponseEntity.ok(new VoiceRecognitionResponse(true, result, null));
        } catch (Exception e) {
            log.error("语音识别失败", e);
            return ResponseEntity.ok(new VoiceRecognitionResponse(false, null, e.getMessage()));
        }
    }

    @Data
    public static class VoiceRecognitionRequest {
        private String speech;  // Base64编码的音频数据
        private String format;  // 音频格式
        private int len;        // 音频长度
        private int rate;       // 采样率
        private int channel;    // 声道数
    }

    @Data
    public static class VoiceRecognitionResponse {
        private boolean success;
        private String result;
        private String error;

        public VoiceRecognitionResponse(boolean success, String result, String error) {
            this.success = success;
            this.result = result;
            this.error = error;
        }
    }
}
