package com.smarthome.service;

import com.smarthome.model.entity.User;
import com.smarthome.repository.UserRepository;
import com.smarthome.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private UserActivityService userActivityService;

    public Map<String, Object> register(String username, String email, String password, String fullName) {
        if (userRepository.existsByUsername(username)) {
            return createErrorResponse("用户名已存在");
        }

        if (userRepository.existsByEmail(email)) {
            return createErrorResponse("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(User.UserRole.CHILD);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        userActivityService.logActivity(
            user.getId(),
            username,
            "REGISTER",
            "用户注册成功"
        );

        String token = jwtTokenProvider.generateToken(username, user.getId(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "注册成功");
        response.put("token", token);
        response.put("user", getUserInfo(user));

        log.info("用户注册成功: {}", username);
        return response;
    }

    public Map<String, Object> login(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isEmpty()) {
            return createErrorResponse("用户名或密码错误");
        }

        User user = userOptional.get();

        if (!user.getIsActive()) {
            return createErrorResponse("账户已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return createErrorResponse("用户名或密码错误");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        userActivityService.logActivity(
            user.getId(),
            username,
            "LOGIN",
            "用户登录成功"
        );

        String token = jwtTokenProvider.generateToken(username, user.getId(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "登录成功");
        response.put("token", token);
        response.put("user", getUserInfo(user));

        log.info("用户登录成功: {}", username);
        return response;
    }

    public Map<String, Object> getUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("fullName", user.getFullName());
        userInfo.put("role", user.getRole().name());
        userInfo.put("avatar", user.getAvatar());
        return userInfo;
    }

    public User getUserByUsername(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}