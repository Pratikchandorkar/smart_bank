package com.smartbank.smartbank.events.payload;




import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionCreatedEvent(
        UUID eventId,
        UUID transactionId,
        UUID customerId,
        BigDecimal amount,
        String currency,
        int riskScore,
        String riskLevel,
        boolean suspicious,
        LocalDateTime occurredAt
) {}
