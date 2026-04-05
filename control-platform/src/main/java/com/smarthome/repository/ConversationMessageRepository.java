package com.smarthome.repository;

import com.smarthome.model.entity.ConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationMessageRepository extends JpaRepository<ConversationMessage, Long> {

    List<ConversationMessage> findBySessionIdOrderBySequenceNumAsc(String sessionId);

    @Modifying
    @Query("DELETE FROM ConversationMessage cm WHERE cm.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);

    @Query("SELECT MAX(cm.sequenceNum) FROM ConversationMessage cm WHERE cm.sessionId = :sessionId")
    Integer findMaxSequenceNumBySessionId(@Param("sessionId") String sessionId);

    @Query(value = "SELECT * FROM conversation_messages WHERE session_id = :sessionId ORDER BY sequence_num DESC LIMIT :limit", nativeQuery = true)
    List<ConversationMessage> findRecentMessagesBySessionId(@Param("sessionId") String sessionId, @Param("limit") int limit);
}
