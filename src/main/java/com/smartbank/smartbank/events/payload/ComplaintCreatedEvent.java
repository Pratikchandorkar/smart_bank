package com.smartbank.smartbank.events.payload;




import java.time.LocalDateTime;
import java.util.UUID;

public record ComplaintCreatedEvent(
        UUID eventId,
        UUID complaintId,
        String referenceNumber,
        UUID customerId,
        String category,
        String priority,
        String status,
        LocalDateTime occurredAt
) {}

