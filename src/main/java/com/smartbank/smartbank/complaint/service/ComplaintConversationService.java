package com.smartbank.smartbank.complaint.service;



import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import org.springframework.stereotype.Service;

import com.smartbank.smartbank.complaint.document.ComplaintComment;
import com.smartbank.smartbank.complaint.document.ComplaintCommentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintConversationService {

    private final MongoTemplate mongoTemplate;

    private final ComplaintCommentRepository commentRepository;

    public ComplaintComment addComment(ComplaintComment comment) {

        return commentRepository.save(comment);
    }

    public List<ComplaintComment> getConversation(
        String complaintId
    ) {

        Query query = new Query();

        query.addCriteria(
            Criteria.where("complaintId").is(complaintId)
        );

        query.with(
            Sort.by(Sort.Direction.ASC, "createdAt")
        );

        return mongoTemplate.find(
            query,
            ComplaintComment.class
        );
    }

    public List<ComplaintComment> searchComments(
        String complaintId,
        String keyword
    ) {

        Query query = new Query();

        query.addCriteria(
            Criteria.where("complaintId").is(complaintId)
                .and("message").regex(
                    java.util.regex.Pattern.quote(keyword),
                    "i"
                )
        );

        query.with(
            Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return mongoTemplate.find(
            query,
            ComplaintComment.class
        );
    }
}

