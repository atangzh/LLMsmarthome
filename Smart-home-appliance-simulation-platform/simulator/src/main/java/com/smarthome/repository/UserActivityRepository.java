package com.smarthome.repository;

import com.smarthome.model.entity.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    List<UserActivity> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<UserActivity> findByUsernameOrderByCreatedAtDesc(String username);

    List<UserActivity> findByActivityTypeOrderByCreatedAtDesc(String activityType);

    @Query("SELECT ua FROM UserActivity ua WHERE ua.userId = :userId AND ua.createdAt BETWEEN :startDate AND :endDate ORDER BY ua.createdAt DESC")
    List<UserActivity> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ua FROM UserActivity ua WHERE ua.activityType = :activityType AND ua.createdAt BETWEEN :startDate AND :endDate ORDER BY ua.createdAt DESC")
    List<UserActivity> findByActivityTypeAndDateRange(@Param("activityType") String activityType, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(ua) FROM UserActivity ua WHERE ua.userId = :userId")
    long countByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(ua) FROM UserActivity ua WHERE ua.activityType = :activityType")
    long countByActivityType(@Param("activityType") String activityType);
}
