package com.smarthome.repository;

import com.smarthome.model.entity.DeviceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeviceLogRepository extends JpaRepository<DeviceLog, Long> {

    List<DeviceLog> findByDeviceIdOrderByCreatedAtDesc(String deviceId);

    List<DeviceLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<DeviceLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<DeviceLog> findByDeviceIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            String deviceId, LocalDateTime start, LocalDateTime end);
}