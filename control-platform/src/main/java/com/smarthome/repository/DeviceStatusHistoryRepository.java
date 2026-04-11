package com.smarthome.repository;

import com.smarthome.model.entity.DeviceStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceStatusHistoryRepository extends JpaRepository<DeviceStatusHistory, Long> {

    List<DeviceStatusHistory> findByDeviceIdOrderByRecordedAtDesc(String deviceId);

    Page<DeviceStatusHistory> findByDeviceIdOrderByRecordedAtDesc(String deviceId, Pageable pageable);

    @Query("SELECT d FROM DeviceStatusHistory d WHERE d.deviceId = :deviceId AND d.recordedAt >= :startTime ORDER BY d.recordedAt DESC")
    List<DeviceStatusHistory> findRecentByDeviceId(@Param("deviceId") String deviceId, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT d FROM DeviceStatusHistory d WHERE d.deviceType = :deviceType AND d.recordedAt >= :startTime ORDER BY d.recordedAt DESC")
    List<DeviceStatusHistory> findRecentByDeviceType(@Param("deviceType") String deviceType, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT COUNT(d) FROM DeviceStatusHistory d WHERE d.deviceId = :deviceId AND d.recordedAt >= :startTime")
    Long countStatusChangesByDevice(@Param("deviceId") String deviceId, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT d.status, COUNT(d) FROM DeviceStatusHistory d WHERE d.recordedAt >= :startTime GROUP BY d.status")
    List<Object[]> countByStatusAndRecordedAtAfter(@Param("startTime") LocalDateTime startTime);

    @Query("SELECT d FROM DeviceStatusHistory d WHERE " +
           "(:deviceId IS NULL OR d.deviceId = :deviceId) AND " +
           "(:deviceType IS NULL OR d.deviceType = :deviceType) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:changeReason IS NULL OR d.changeReason = :changeReason) AND " +
           "(:startTime IS NULL OR d.recordedAt >= :startTime) AND " +
           "(:endTime IS NULL OR d.recordedAt <= :endTime) " +
           "ORDER BY d.recordedAt DESC")
    Page<DeviceStatusHistory> searchStatusHistory(
            @Param("deviceId") String deviceId,
            @Param("deviceType") String deviceType,
            @Param("status") String status,
            @Param("changeReason") DeviceStatusHistory.ChangeReason changeReason,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );

    @Query("SELECT d FROM DeviceStatusHistory d WHERE d.deviceId = :deviceId ORDER BY d.recordedAt DESC")
    Optional<DeviceStatusHistory> findLatestByDeviceId(@Param("deviceId") String deviceId);

    @Query("SELECT d FROM DeviceStatusHistory d WHERE d.commandId = :commandId ORDER BY d.recordedAt DESC")
    List<DeviceStatusHistory> findByCommandId(@Param("commandId") Long commandId);
}
