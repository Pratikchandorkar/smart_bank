package com.smartbank.smartbank.complaint.dto;




import java.time.LocalDateTime;
import java.util.UUID;

import com.smartbank.smartbank.complaint.entity.ComplaintCategory;
import com.smartbank.smartbank.complaint.entity.ComplaintPriority;
import com.smartbank.smartbank.complaint.entity.ComplaintStatus;

public record ComplaintResponse(

    UUID id,

    String referenceNumber,

    UUID customerId,

    String customerName,

    String assignedAgentName,

    ComplaintCategory category,

    ComplaintPriority priority,

    ComplaintStatus status,

    String subject,

    String description,

    LocalDateTime slaDeadline,

    LocalDateTime createdAt,

    LocalDateTime updatedAt

) {}
