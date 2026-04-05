package com.smarthome.repository;

import com.smarthome.model.entity.DeviceStatusCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceStatusCacheRepository extends JpaRepository<DeviceStatusCache, Long> {

    Optional<DeviceStatusCache> findByDeviceId(String deviceId);

    List<DeviceStatusCache> findByDeviceType(String deviceType);

    List<DeviceStatusCache> findByStatus(String status);

    boolean existsByDeviceId(String deviceId);

    @Modifying
    @Query("DELETE FROM DeviceStatusCache dsc WHERE dsc.updatedAt < :before")
    int deleteByUpdatedAtBefore(@Param("before") LocalDateTime before);

    @Modifying
    @Query("UPDATE DeviceStatusCache dsc SET dsc.status = :status, dsc.isRunning = :isRunning, dsc.properties = :properties, dsc.updatedAt = :updatedAt WHERE dsc.deviceId = :deviceId")
    int updateDeviceStatus(@Param("deviceId") String deviceId, @Param("status") String status, @Param("isRunning") Boolean isRunning, @Param("properties") String properties, @Param("updatedAt") LocalDateTime updatedAt);
}
