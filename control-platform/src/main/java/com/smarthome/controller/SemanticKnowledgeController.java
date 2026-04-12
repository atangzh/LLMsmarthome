package com.smarthome.controller;

import com.smarthome.model.entity.SemanticKnowledge;
import com.smarthome.service.SemanticKnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/semantic-knowledge")
@CrossOrigin(origins = "*")
public class SemanticKnowledgeController {

    @Autowired
    private SemanticKnowledgeService semanticKnowledgeService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createKnowledge(@RequestBody Map<String, Object> request) {
        try {
            String category = (String) request.get("category");
            String keyword = (String) request.get("keyword");
            String query = (String) request.get("query");
            String response = (String) request.get("response");
            String context = (String) request.get("context");
            String deviceType = (String) request.get("deviceType");
            String actionType = (String) request.get("actionType");
            String intent = (String) request.get("intent");
            Double confidenceScore = request.get("confidenceScore") != null ? 
                Double.parseDouble(request.get("confidenceScore").toString()) : 0.8;

            SemanticKnowledge knowledge = semanticKnowledgeService.createKnowledge(
                category, keyword, query, response, context, 
                deviceType, actionType, intent, confidenceScore
            );

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "创建语义知识成功");
            result.put("data", knowledge);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "创建语义知识失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateKnowledge(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            String query = (String) request.get("query");
            String response = (String) request.get("response");
            String context = (String) request.get("context");
            Double confidenceScore = request.get("confidenceScore") != null ? 
                Double.parseDouble(request.get("confidenceScore").toString()) : null;

            SemanticKnowledge knowledge = semanticKnowledgeService.updateKnowledge(
                id, query, response, context, confidenceScore
            );

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "更新语义知识成功");
            result.put("data", knowledge);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "更新语义知识失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @PostMapping("/{id}/increment-usage")
    public ResponseEntity<Map<String, Object>> incrementUsage(@PathVariable Long id) {
        try {
            SemanticKnowledge knowledge = semanticKnowledgeService.incrementUsage(id);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "更新使用次数成功");
            result.put("data", knowledge);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "更新使用次数失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateKnowledge(@PathVariable Long id) {
        try {
            SemanticKnowledge knowledge = semanticKnowledgeService.deactivateKnowledge(id);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "停用语义知识成功");
            result.put("data", knowledge);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "停用语义知识失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllKnowledge() {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getAllKnowledge();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveKnowledge() {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getActiveKnowledge();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取活跃语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getKnowledgeById(@PathVariable Long id) {
        Optional<SemanticKnowledge> knowledge = semanticKnowledgeService.getKnowledgeById(id);
        Map<String, Object> result = new HashMap<>();
        if (knowledge.isPresent()) {
            result.put("code", 200);
            result.put("message", "获取语义知识成功");
            result.put("data", knowledge.get());
        } else {
            result.put("code", 404);
            result.put("message", "语义知识不存在");
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getKnowledgeByCategory(@PathVariable String category) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByCategory(category);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取分类语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchByKeyword(@RequestParam String keyword) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.searchByKeyword(keyword);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "搜索语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/device-type/{deviceType}")
    public ResponseEntity<Map<String, Object>> getKnowledgeByDeviceType(@PathVariable String deviceType) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByDeviceType(deviceType);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取设备类型语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/action-type/{actionType}")
    public ResponseEntity<Map<String, Object>> getKnowledgeByActionType(@PathVariable String actionType) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByActionType(actionType);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取操作类型语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/intent/{intent}")
    public ResponseEntity<Map<String, Object>> getKnowledgeByIntent(@PathVariable String intent) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByIntent(intent);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取意图语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/device/{deviceType}/action/{actionType}")
    public ResponseEntity<Map<String, Object>> getKnowledgeByDeviceTypeAndActionType(
            @PathVariable String deviceType, @PathVariable String actionType) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByDeviceTypeAndActionType(deviceType, actionType);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取设备和操作语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/intent/{intent}/confidence")
    public ResponseEntity<Map<String, Object>> getKnowledgeByIntentOrderByConfidence(@PathVariable String intent) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByIntentOrderByConfidence(intent);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取意图按置信度排序成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/confidence/{minScore}")
    public ResponseEntity<Map<String, Object>> getKnowledgeByMinConfidenceScore(@PathVariable Double minScore) {
        List<SemanticKnowledge> knowledgeList = semanticKnowledgeService.getKnowledgeByMinConfidenceScore(minScore);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取高置信度语义知识成功");
        result.put("data", knowledgeList);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/count/active")
    public ResponseEntity<Map<String, Object>> getActiveKnowledgeCount() {
        long count = semanticKnowledgeService.getActiveKnowledgeCount();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取活跃语义知识数量成功");
        result.put("data", count);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteKnowledge(@PathVariable Long id) {
        try {
            semanticKnowledgeService.deleteKnowledge(id);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "删除语义知识成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "删除语义知识失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
}
