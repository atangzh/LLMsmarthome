package com.smarthome.repository;

import com.smarthome.model.entity.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    List<UserActivity> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<UserActivity> findByActivityTypeOrderByCreatedAtDesc(String activityType);

    List<UserActivity> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    List<UserActivity> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}