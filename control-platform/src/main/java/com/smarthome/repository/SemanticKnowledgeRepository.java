package com.smarthome.repository;

import com.smarthome.model.entity.SemanticKnowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SemanticKnowledgeRepository extends JpaRepository<SemanticKnowledge, Long> {

    List<SemanticKnowledge> findByCategoryOrderByUsageCountDesc(String category);

    List<SemanticKnowledge> findByKeywordContainingIgnoreCase(String keyword);

    List<SemanticKnowledge> findByDeviceType(String deviceType);

    List<SemanticKnowledge> findByActionType(String actionType);

    List<SemanticKnowledge> findByIntent(String intent);

    @Query("SELECT sk FROM SemanticKnowledge sk WHERE sk.isActive = true ORDER BY sk.usageCount DESC")
    List<SemanticKnowledge> findActiveKnowledge();

    @Query("SELECT sk FROM SemanticKnowledge sk WHERE sk.keyword LIKE %:keyword% AND sk.isActive = true")
    List<SemanticKnowledge> findByKeywordContainingAndActive(@Param("keyword") String keyword);

    @Query("SELECT sk FROM SemanticKnowledge sk WHERE sk.deviceType = :deviceType AND sk.actionType = :actionType AND sk.isActive = true")
    List<SemanticKnowledge> findByDeviceTypeAndActionType(@Param("deviceType") String deviceType, @Param("actionType") String actionType);

    @Query("SELECT sk FROM SemanticKnowledge sk WHERE sk.intent = :intent AND sk.isActive = true ORDER BY sk.confidenceScore DESC")
    List<SemanticKnowledge> findByIntentOrderByConfidenceScore(@Param("intent") String intent);

    @Query("SELECT sk FROM SemanticKnowledge sk WHERE sk.confidenceScore >= :minScore AND sk.isActive = true ORDER BY sk.confidenceScore DESC")
    List<SemanticKnowledge> findByMinConfidenceScore(@Param("minScore") Double minScore);

    @Query("SELECT COUNT(sk) FROM SemanticKnowledge sk WHERE sk.isActive = true")
    long countActiveKnowledge();
}
