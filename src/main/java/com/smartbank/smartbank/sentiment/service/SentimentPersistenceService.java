package com.smartbank.smartbank.sentiment.service;



import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import com.smartbank.smartbank.sentiment.document.SentimentAnalysisDocument;
import com.smartbank.smartbank.sentiment.model.SentimentResult;
import com.smartbank.smartbank.sentiment.repository.SentimentAnalysisRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SentimentPersistenceService {

    private final SentimentAnalysisService analysisService;

    private final SentimentAnalysisRepository repository;

    public SentimentAnalysisDocument analyzeAndStore(
        String complaintId,
        String source,
        String text
    ) {

        SentimentResult result = analysisService.analyze(text);

        SentimentAnalysisDocument document =
            SentimentAnalysisDocument.builder()
                .complaintId(complaintId)
                .source(source)
                .sentiment(result.getSentiment())
                .level(result.getLevel())
                .score(result.getScore())
                .confidence(result.getConfidence())
                .urgent(result.isUrgent())
                .dissatisfactionDetected(
                    result.isDissatisfactionDetected()
                )
                .positiveKeywords(
                    result.getDetectedPositiveKeywords()
                )
                .negativeKeywords(
                    result.getDetectedNegativeKeywords()
                )
                .urgencyKeywords(
                    result.getDetectedUrgencyKeywords()
                )
                .explanation(result.getExplanation())
                .analyzedAt(LocalDateTime.now())
                .build();

        return repository.save(document);
    }
}
