package com.smarthome;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ControlPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(ControlPlatformApplication.class, args);
        System.out.println("智能家居语音控制系统启动成功！");
        System.out.println("访问地址: http://localhost:8085");
    }
}
