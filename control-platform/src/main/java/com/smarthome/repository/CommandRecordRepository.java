package com.smarthome.repository;

import com.smarthome.model.entity.CommandRecord;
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
public interface CommandRecordRepository extends JpaRepository<CommandRecord, Long> {

    Optional<CommandRecord> findByCommandId(String commandId);

    List<CommandRecord> findByDeviceIdOrderByCreatedAtDesc(String deviceId);

    List<CommandRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<CommandRecord> findBySessionIdOrderByCreatedAtDesc(String sessionId);

    Page<CommandRecord> findByExecutionStatusOrderByCreatedAtDesc(CommandRecord.ExecutionStatus status, Pageable pageable);

    @Query("SELECT c FROM CommandRecord c WHERE c.deviceId = :deviceId AND c.createdAt >= :startTime ORDER BY c.createdAt DESC")
    List<CommandRecord> findRecentCommandsByDevice(@Param("deviceId") String deviceId, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT c FROM CommandRecord c WHERE c.userId = :userId AND c.createdAt >= :startTime ORDER BY c.createdAt DESC")
    List<CommandRecord> findRecentCommandsByUser(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT COUNT(c) FROM CommandRecord c WHERE c.executionStatus = :status AND c.createdAt >= :startTime")
    Long countByExecutionStatusAndCreatedAtAfter(@Param("status") CommandRecord.ExecutionStatus status, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT c.intent, COUNT(c) FROM CommandRecord c WHERE c.createdAt >= :startTime GROUP BY c.intent")
    List<Object[]> countByIntentAndCreatedAtAfter(@Param("startTime") LocalDateTime startTime);

    @Query("SELECT AVG(c.executionDurationMs) FROM CommandRecord c WHERE c.executionStatus = 'SUCCESS' AND c.createdAt >= :startTime")
    Double findAverageExecutionTime(@Param("startTime") LocalDateTime startTime);

    @Query("SELECT c FROM CommandRecord c WHERE " +
           "(:deviceId IS NULL OR c.deviceId = :deviceId) AND " +
           "(:userId IS NULL OR c.userId = :userId) AND " +
           "(:intent IS NULL OR c.intent = :intent) AND " +
           "(:status IS NULL OR c.executionStatus = :status) AND " +
           "(:startTime IS NULL OR c.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR c.createdAt <= :endTime) " +
           "ORDER BY c.createdAt DESC")
    Page<CommandRecord> searchCommands(
            @Param("deviceId") String deviceId,
            @Param("userId") Long userId,
            @Param("intent") String intent,
            @Param("status") CommandRecord.ExecutionStatus status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );
}
