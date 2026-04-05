package com.smarthome.repository;

import com.smarthome.model.entity.ConversationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationSessionRepository extends JpaRepository<ConversationSession, Long> {

    Optional<ConversationSession> findBySessionId(String sessionId);

    List<ConversationSession> findByUserId(Long userId);

    @Query("SELECT cs FROM ConversationSession cs WHERE cs.expiresAt < :now")
    List<ConversationSession> findExpiredSessions(@Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM ConversationSession cs WHERE cs.expiresAt < :now")
    int deleteExpiredSessions(@Param("now") LocalDateTime now);

    boolean existsBySessionId(String sessionId);

    @Modifying
    @Query("UPDATE ConversationSession cs SET cs.historyJson = :historyJson, cs.messageCount = :messageCount, cs.updatedAt = :updatedAt WHERE cs.sessionId = :sessionId")
    int updateHistory(@Param("sessionId") String sessionId, @Param("historyJson") String historyJson, @Param("messageCount") int messageCount, @Param("updatedAt") LocalDateTime updatedAt);

    @Modifying
    @Query("DELETE FROM ConversationSession cs WHERE cs.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);
}
