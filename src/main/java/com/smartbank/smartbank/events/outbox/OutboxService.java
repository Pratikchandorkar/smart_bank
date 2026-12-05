package com.smartbank.smartbank.events.outbox;




import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    public void addEvent(
            String aggregateType,
            String aggregateId,
            String eventType,
            String topic,
            Object eventPayload
    ) {
        try {
            String payload = objectMapper.writeValueAsString(eventPayload);

            OutboxEvent event = OutboxEvent.builder()
                    .id(UUID.randomUUID())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(eventType)
                    .topic(topic)
                    .eventKey(aggregateId)
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .attempts(0)
                    .nextAttemptAt(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .build();

            repository.save(event);

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Could not serialize outbox event",
                    ex
            );
        }
    }
}

