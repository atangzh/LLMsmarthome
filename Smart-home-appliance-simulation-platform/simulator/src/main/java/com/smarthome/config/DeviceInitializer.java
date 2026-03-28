package com.smarthome.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 设备初始化器
 * 在应用启动时自动创建示例设备
 */
@Slf4j
@Component
public class DeviceInitializer implements CommandLineRunner {
    
    @Override
    public void run(String... args) {
        log.info("设备初始化器已禁用 - 设备将由用户手动创建");
    }
}
