package com.smartbank.smartbank.complaint.document;



import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ComplaintCommentRepository
        extends MongoRepository<ComplaintComment, String> {

    List<ComplaintComment> findByComplaintIdOrderByCreatedAtAsc(
        String complaintId
    );
}

