package com.smartbank.smartbank.events.outbox;




import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {

    private final OutboxEventRepository repository;

    @Value("${smartbank.events.outbox.batch-size:50}")
    private int batchSize;

    @Transactional
    public List<ClaimedOutboxEvent> claimBatch() {
        LocalDateTime now = LocalDateTime.now();

        return repository.claimBatch(now, batchSize)
                .stream()
                .map(event -> {
                    event.setStatus(OutboxStatus.PROCESSING);
                    event.setLockedUntil(now.plusMinutes(2));

                    return new ClaimedOutboxEvent(
                            event.getId(),
                            event.getTopic(),
                            event.getEventKey(),
                            event.getPayload(),
                            event.getAttempts()
                    );
                })
                .toList();
    }

    public record ClaimedOutboxEvent(
            UUID id,
            String topic,
            String eventKey,
            String payload,
            int attempts
    ) {}
}
