package com.smarthome.scene;

import com.google.gson.Gson;
import com.smarthome.model.entity.Scene;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class SceneService {

    private final RedisTemplate<String, String> redisTemplate;
    private final Gson gson;

    public SceneService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.gson = new Gson();
    }

    public Scene createScene(String name, String description, String[] deviceIds, String[] actions) {
        String sceneId = UUID.randomUUID().toString();
        Scene scene = new Scene();
        scene.setId(sceneId);
        scene.setName(name);
        scene.setDescription(description);
        scene.setDeviceIds(deviceIds);
        scene.setActions(actions);
        scene.setCreatedAt(LocalDateTime.now());

        saveScene(scene);
        log.info("创建场景: {} - {}", sceneId, name);
        return scene;
    }

    public Scene getScene(String sceneId) {
        Object sceneObj = redisTemplate.opsForHash().get("scenes", sceneId);
        if (sceneObj == null) {
            return null;
        }
        String sceneJson = sceneObj.toString();
        if (sceneJson == null || sceneJson.equals("null")) {
            return null;
        }
        try {
            return gson.fromJson(sceneJson, Scene.class);
        } catch (Exception e) {
            log.error("解析场景数据失败: {}, 数据: {}", e.getMessage(), sceneJson);
            return null;
        }
    }

    public List<Scene> getAllScenes() {
        Map<Object, Object> scenesMap = redisTemplate.opsForHash().entries("scenes");
        List<Scene> scenes = new ArrayList<>();
        for (Object value : scenesMap.values()) {
            try {
                scenes.add(gson.fromJson(value.toString(), Scene.class));
            } catch (Exception e) {
                log.error("解析场景数据失败: {}, 数据: {}", e.getMessage(), value);
            }
        }
        return scenes;
    }

    public void updateScene(String sceneId, String name, String description, String[] deviceIds, String[] actions) {
        Scene scene = getScene(sceneId);
        if (scene != null) {
            scene.setName(name);
            scene.setDescription(description);
            scene.setDeviceIds(deviceIds);
            scene.setActions(actions);
            saveScene(scene);
            log.info("更新场景: {}", sceneId);
        }
    }

    public void deleteScene(String sceneId) {
        redisTemplate.opsForHash().delete("scenes", sceneId);
        log.info("删除场景: {}", sceneId);
    }

    private void saveScene(Scene scene) {
        redisTemplate.opsForHash().put("scenes", scene.getId(), gson.toJson(scene));
    }

    public void executeScene(String sceneId) {
        Scene scene = getScene(sceneId);
        if (scene != null) {
            scene.setLastExecuted(LocalDateTime.now());
            saveScene(scene);
            log.info("执行场景: {} - {}", sceneId, scene.getName());
        }
    }
}
