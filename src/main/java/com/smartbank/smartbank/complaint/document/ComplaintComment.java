package com.smartbank.smartbank.complaint.document;


import lombok.*;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Document(collection = "complaint_conversations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintComment {

    @Id
    private String id;

    @Indexed
    private String complaintId;

    private String authorId;

    private String authorName;

    private String authorRole;

    private String message;

    private LocalDateTime createdAt;
}
