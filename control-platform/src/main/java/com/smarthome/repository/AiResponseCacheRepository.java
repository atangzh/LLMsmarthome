package com.smarthome.repository;

import com.smarthome.model.entity.AiResponseCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AiResponseCacheRepository extends JpaRepository<AiResponseCache, Long> {

    Optional<AiResponseCache> findByCacheKey(String cacheKey);

    Optional<AiResponseCache> findByRequestHash(String requestHash);

    boolean existsByCacheKey(String cacheKey);

    @Modifying
    @Query("UPDATE AiResponseCache arc SET arc.hitCount = arc.hitCount + 1 WHERE arc.cacheKey = :cacheKey")
    int incrementHitCount(@Param("cacheKey") String cacheKey);

    @Modifying
    @Query("DELETE FROM AiResponseCache arc WHERE arc.expiresAt < :now")
    int deleteExpiredCache(@Param("now") LocalDateTime now);

    List<AiResponseCache> findByExpiresAtBefore(LocalDateTime now);

    @Query("SELECT arc FROM AiResponseCache arc WHERE arc.hitCount > :minHits ORDER BY arc.hitCount DESC")
    List<AiResponseCache> findPopularCache(@Param("minHits") int minHits);
}
