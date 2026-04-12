package com.smarthome.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class BaiduVoiceService {

    @Value("${baidu.voice.api-key:}")
    private String apiKey;

    @Value("${baidu.voice.secret-key:}")
    private String secretKey;

    private final RestTemplate restTemplate = new RestTemplate();

    private String accessToken;
    private long tokenExpireTime = 0;

    /**
     * 获取百度语音 API 访问令牌
     */
    public synchronized String getAccessToken() {
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken;
        }

        try {
            String url = "https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id=" + apiKey + "&client_secret=" + secretKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonObject jsonResponse = JsonParser.parseString(response.getBody()).getAsJsonObject();
                accessToken = jsonResponse.get("access_token").getAsString();
                long expiresIn = jsonResponse.get("expires_in").getAsLong();
                tokenExpireTime = System.currentTimeMillis() + expiresIn * 1000;
                log.info("获取百度语音令牌成功");
                return accessToken;
            } else {
                log.error("获取百度语音令牌失败: {}", response.getBody());
                throw new RuntimeException("获取语音令牌失败");
            }
        } catch (Exception e) {
            log.error("获取百度语音令牌异常", e);
            throw new RuntimeException("获取语音令牌失败: " + e.getMessage());
        }
    }

    /**
     * 语音识别
     * @param audioData 音频数据 (Base64编码)
     * @param format 音频格式
     * @param len 音频长度
     * @return 识别结果
     */
    public String recognizeSpeech(String audioData, String format, int len, int rate, int channel) {
        try {
            String token = getAccessToken();
            String url = "https://vop.baidu.com/server_api";

            log.info("语音识别请求 - format: {}, rate: {}, channel: {}, len: {}, audioData长度: {}",
                    format, rate, channel, len, audioData.length());

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("format", format);
            requestBody.addProperty("rate", rate);
            requestBody.addProperty("channel", channel);
            requestBody.addProperty("cuid", "control-platform");
            requestBody.addProperty("token", token);
            requestBody.addProperty("speech", audioData);
            requestBody.addProperty("len", len);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonObject jsonResponse = JsonParser.parseString(response.getBody()).getAsJsonObject();
                int errNo = jsonResponse.get("err_no").getAsInt();
                if (errNo == 0) {
                    return jsonResponse.getAsJsonArray("result").get(0).getAsString();
                } else {
                    String errMsg = jsonResponse.get("err_msg").getAsString();
                    log.error("语音识别失败: {}", errMsg);
                    throw new RuntimeException("语音识别失败: " + errMsg);
                }
            } else {
                log.error("语音识别请求失败: {}", response.getBody());
                throw new RuntimeException("语音识别请求失败");
            }
        } catch (Exception e) {
            log.error("语音识别异常", e);
            throw new RuntimeException("语音识别失败: " + e.getMessage());
        }
    }
}
