package com.smarthome.controller;

import com.smarthome.model.dto.LoginRequest;
import com.smarthome.model.dto.RegisterRequest;
import com.smarthome.model.entity.User;
import com.smarthome.service.AuthService;
import com.smarthome.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(
    origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002", "http://localhost:3003", "http://127.0.0.1:3000", "http://127.0.0.1:3001", "http://127.0.0.1:3002", "http://127.0.0.1:3003"},
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
    allowedHeaders = {"*"},
    allowCredentials = "true",
    maxAge = 3600
)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        log.info("健康检查请求");
        return ResponseEntity.ok(Map.of("status", "ok", "service", "auth"));
    }

    @GetMapping("/generate-password/{password}")
    public ResponseEntity<Map<String, String>> generatePassword(@PathVariable String password) {
        String hash = passwordEncoder.encode(password);
        return ResponseEntity.ok(Map.of("password", password, "hash", hash));
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        log.info("用户注册请求: {}", request.getUsername());
        
        Map<String, Object> response = authService.register(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getFullName()
        );
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        log.info("用户登录请求: {}", request.getUsername());
        
        Map<String, Object> response = authService.login(
                request.getUsername(),
                request.getPassword()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            Map<String, Object> error = Map.of(
                    "success", false,
                    "message", "未授权访问"
            );
            return ResponseEntity.status(401).body(error);
        }
        
        String token = authHeader.substring(7);
        
        if (!jwtTokenProvider.validateToken(token)) {
            Map<String, Object> error = Map.of(
                    "success", false,
                    "message", "无效的令牌"
            );
            return ResponseEntity.status(401).body(error);
        }
        
        String username = jwtTokenProvider.getUsernameFromToken(token);
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        String role = jwtTokenProvider.getRoleFromToken(token);
        
        User user = authService.getUserByUsername(username);
        
        Map<String, Object> response = Map.of(
                "success", true,
                "id", userId,
                "username", username,
                "fullName", user != null ? user.getFullName() : username,
                "email", user != null ? user.getEmail() : "",
                "role", role
        );
        
        return ResponseEntity.ok(response);
    }
}