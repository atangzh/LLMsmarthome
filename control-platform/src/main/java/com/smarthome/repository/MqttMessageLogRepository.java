package com.smarthome.repository;

import com.smarthome.model.entity.MqttMessageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MqttMessageLogRepository extends JpaRepository<MqttMessageLog, Long> {

    List<MqttMessageLog> findByTopicOrderByCreatedAtDesc(String topic);

    List<MqttMessageLog> findByDeviceIdOrderByCreatedAtDesc(String deviceId);

    List<MqttMessageLog> findByMessageTypeOrderByCreatedAtDesc(String messageType);

    List<MqttMessageLog> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime after);

    @Modifying
    @Query("DELETE FROM MqttMessageLog mml WHERE mml.createdAt < :before")
    int deleteByCreatedAtBefore(@Param("before") LocalDateTime before);

    @Query(value = "SELECT * FROM mqtt_message_logs WHERE topic LIKE %:topicPattern% ORDER BY created_at DESC LIMIT :limit", nativeQuery = true)
    List<MqttMessageLog> findByTopicLikeOrderByCreatedAtDesc(@Param("topicPattern") String topicPattern, @Param("limit") int limit);

    List<MqttMessageLog> findTop100ByOrderByCreatedAtDesc();
}
