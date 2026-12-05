package com.smartbank.smartbank.sentiment.repository;



import org.springframework.data.mongodb.repository.MongoRepository;

import com.smartbank.smartbank.sentiment.document.SentimentAnalysisDocument;
import com.smartbank.smartbank.sentiment.model.SentimentType;

import java.util.List;

public interface SentimentAnalysisRepository
        extends MongoRepository<SentimentAnalysisDocument, String> {

    List<SentimentAnalysisDocument>
        findByComplaintIdOrderByAnalyzedAtDesc(String complaintId);

    List<SentimentAnalysisDocument>
        findBySentimentOrderByAnalyzedAtDesc(SentimentType sentiment);
}
