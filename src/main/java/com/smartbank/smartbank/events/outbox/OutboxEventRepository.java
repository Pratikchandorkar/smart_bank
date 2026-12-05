package com.smartbank.smartbank.events.outbox;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, UUID> {

//     @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = """
            SELECT *
            FROM event_outbox
            WHERE (
                status = 'PENDING'
                AND next_attempt_at <= :now
            )
            OR (
                status = 'PROCESSING'
                AND locked_until < :now
            )
            ORDER BY created_at
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> claimBatch(
            @Param("now") LocalDateTime now,
            @Param("batchSize") int batchSize);

    @Modifying
    @Query("""
            DELETE FROM OutboxEvent e
            WHERE e.status = :status
              AND e.publishedAt < :cutoff
            """)
    int deletePublishedBefore(
            @Param("status") OutboxStatus status,
            @Param("cutoff") LocalDateTime cutoff);
}
