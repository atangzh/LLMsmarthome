package com.smarthome.repository;

import com.smarthome.model.entity.DeviceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeviceLogRepository extends JpaRepository<DeviceLog, Long> {

    List<DeviceLog> findByDeviceIdOrderByCreatedAtDesc(String deviceId);

    List<DeviceLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<DeviceLog> findByActionOrderByCreatedAtDesc(String action);

    @Query("SELECT dl FROM DeviceLog dl WHERE dl.createdAt BETWEEN :startDate AND :endDate ORDER BY dl.createdAt DESC")
    List<DeviceLog> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT dl FROM DeviceLog dl WHERE dl.deviceId = :deviceId AND dl.createdAt BETWEEN :startDate AND :endDate ORDER BY dl.createdAt DESC")
    List<DeviceLog> findByDeviceIdAndDateRange(@Param("deviceId") String deviceId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(dl) FROM DeviceLog dl WHERE dl.deviceId = :deviceId")
    long countByDeviceId(@Param("deviceId") String deviceId);
}
