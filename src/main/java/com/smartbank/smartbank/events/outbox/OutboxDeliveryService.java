package com.smartbank.smartbank.events.outbox;




import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxDeliveryService {

    private final OutboxEventRepository repository;

    @Value("${smartbank.events.outbox.max-attempts:10}")
    private int maxAttempts;

    @Value("${smartbank.events.outbox.initial-retry-delay-seconds:5}")
    private long initialRetrySeconds;

    @Value("${smartbank.events.outbox.max-retry-delay-seconds:900}")
    private long maxRetrySeconds;

    @Transactional
    public void markPublished(UUID eventId) {
        OutboxEvent event = getEvent(eventId);

        event.setStatus(OutboxStatus.PUBLISHED);
        event.setPublishedAt(LocalDateTime.now());
        event.setLockedUntil(null);
        event.setLastError(null);

        repository.save(event);
    }

    @Transactional
    public void markFailed(UUID eventId, int previousAttempts, Throwable error) {
        OutboxEvent event = getEvent(eventId);

        int attempts = previousAttempts + 1;
        event.setAttempts(attempts);
        event.setLockedUntil(null);
        event.setLastError(shortError(error));

        if (attempts >= maxAttempts) {
            event.setStatus(OutboxStatus.FAILED);
        } else {
            event.setStatus(OutboxStatus.PENDING);
            event.setNextAttemptAt(
                    LocalDateTime.now().plusSeconds(retryDelay(attempts))
            );
        }

        repository.save(event);
    }

    private OutboxEvent getEvent(UUID eventId) {
        return repository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Outbox event not found: " + eventId
                        )
                );
    }

    private long retryDelay(int attempts) {
        long multiplier = 1L << Math.min(attempts - 1, 20);
        long delay;

        try {
            delay = Math.multiplyExact(initialRetrySeconds, multiplier);
        } catch (ArithmeticException ex) {
            delay = maxRetrySeconds;
        }

        return Math.min(delay, maxRetrySeconds);
    }

    private String shortError(Throwable error) {
        String message = error.getMessage();

        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }

        return message.length() > 2000
                ? message.substring(0, 2000)
                : message;
    }
}

