package com.smartbank.smartbank.complaint.dto;




import java.time.LocalDateTime;

public record CommentResponse(

    String id,

    String complaintId,

    String authorName,

    String authorRole,

    String message,

    LocalDateTime createdAt

) {}

