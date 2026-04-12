package com.smarthome.config;

import com.smarthome.model.entity.User;
import com.smarthome.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {
        initializeDefaultUsers();
    }

    private void initializeDefaultUsers() {
        if (userRepository.count() == 0) {
            log.info("数据库为空，开始初始化默认用户...");

            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@smarthome.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("系统管理员");
            admin.setRole(User.UserRole.ADMIN);
            admin.setIsActive(true);
            userRepository.save(admin);
            log.info("✅ 创建默认管理员用户: admin / admin123");

            User parent = new User();
            parent.setUsername("parent");
            parent.setEmail("parent@smarthome.com");
            parent.setPassword(passwordEncoder.encode("parent123"));
            parent.setFullName("家长");
            parent.setRole(User.UserRole.PARENT);
            parent.setIsActive(true);
            userRepository.save(parent);
            log.info("✅ 创建默认家长用户: parent / parent123");

            User child = new User();
            child.setUsername("child");
            child.setEmail("child@smarthome.com");
            child.setPassword(passwordEncoder.encode("child123"));
            child.setFullName("小孩");
            child.setRole(User.UserRole.CHILD);
            child.setIsActive(true);
            userRepository.save(child);
            log.info("✅ 创建默认小孩用户: child / child123");

            log.info("默认用户初始化完成！");
        } else {
            log.info("数据库中已有用户，跳过初始化");
        }
    }
}
