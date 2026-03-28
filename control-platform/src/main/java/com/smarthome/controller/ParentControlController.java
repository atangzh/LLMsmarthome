package com.smarthome.controller;

import com.smarthome.model.entity.ParentControl;
import com.smarthome.security.JwtTokenProvider;
import com.smarthome.service.ParentControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/parent-control")
@CrossOrigin(
    origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002", "http://localhost:3003", "http://127.0.0.1:3000", "http://127.0.0.1:3001", "http://127.0.0.1:3002", "http://127.0.0.1:3003"},
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
    allowedHeaders = {"*"},
    allowCredentials = "true",
    maxAge = 3600
)
@RequiredArgsConstructor
public class ParentControlController {

    private final ParentControlService parentControlService;
    private final JwtTokenProvider jwtTokenProvider;

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtTokenProvider.getUserIdFromToken(token);
        }
        return null;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createControl(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {
        Long parentId = getUserIdFromRequest(request);
        if (parentId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未授权"));
        }

        Long childId = Long.valueOf(requestBody.get("childId").toString());
        String controlTypeStr = requestBody.get("controlType").toString();
        @SuppressWarnings("unchecked")
        Map<String, Object> controlValue = (Map<String, Object>) requestBody.get("controlValue");

        ParentControl.ControlType controlType = ParentControl.ControlType.valueOf(controlTypeStr);

        Map<String, Object> response = parentControlService.createParentControl(
                parentId, childId, controlType, controlValue);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/update/{controlId}")
    public ResponseEntity<Map<String, Object>> updateControl(
            @PathVariable Long controlId,
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {
        Long parentId = getUserIdFromRequest(request);
        if (parentId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未授权"));
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> controlValue = (Map<String, Object>) requestBody.get("controlValue");

        Map<String, Object> response = parentControlService.updateParentControl(
                controlId, parentId, controlValue);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{controlId}")
    public ResponseEntity<Map<String, Object>> deleteControl(
            @PathVariable Long controlId,
            HttpServletRequest request) {
        Long parentId = getUserIdFromRequest(request);
        if (parentId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未授权"));
        }

        Map<String, Object> response = parentControlService.deleteParentControl(controlId, parentId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<List<ParentControl>> getControls(
            @RequestParam Long childId,
            HttpServletRequest request) {
        Long parentId = getUserIdFromRequest(request);
        if (parentId == null) {
            return ResponseEntity.status(401).build();
        }

        List<ParentControl> controls = parentControlService.getParentControls(parentId, childId);

        return ResponseEntity.ok(controls);
    }

    @GetMapping("/check/device")
    public ResponseEntity<Map<String, Object>> checkDeviceControl(
            @RequestParam String deviceId,
            @RequestParam String deviceType,
            HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未授权"));
        }

        boolean canControl = parentControlService.canUserControlDevice(userId, deviceId, deviceType);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "canControl", canControl,
                "message", canControl ? "允许控制" : "家长控制阻止"
        ));
    }

    @GetMapping("/check/time")
    public ResponseEntity<Map<String, Object>> checkTimeLimit(
            HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未授权"));
        }

        boolean withinLimit = parentControlService.isUserWithinTimeLimit(userId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "withinLimit", withinLimit,
                "message", withinLimit ? "在允许时间内" : "超出时间限制"
        ));
    }
}