package com.smarthome.config;

import com.smarthome.model.entity.User;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initializeDefaultUsers();
    }

    private void initializeDefaultUsers() {
        try {
            if (userRepository.count() == 0) {
                log.info("数据库为空，开始初始化默认用户...");

                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@smarthome.com");
                admin.setCreatedAt(LocalDateTime.now());
                userRepository.save(admin);
                log.info("✅ 创建默认管理员用户: admin / admin123");

                User parent = new User();
                parent.setUsername("parent");
                parent.setPassword(passwordEncoder.encode("parent123"));
                parent.setEmail("parent@smarthome.com");
                parent.setCreatedAt(LocalDateTime.now());
                userRepository.save(parent);
                log.info("✅ 创建默认家长用户: parent / parent123");

                User child = new User();
                child.setUsername("child");
                child.setPassword(passwordEncoder.encode("child123"));
                child.setEmail("child@smarthome.com");
                child.setCreatedAt(LocalDateTime.now());
                userRepository.save(child);
                log.info("✅ 创建默认小孩用户: child / child123");

                log.info("默认用户初始化完成！");
            } else {
                log.info("数据库中已有用户，跳过初始化");
            }
        } catch (Exception e) {
            log.error("初始化用户失败", e);
        }
    }
}
