package com.smartbank.smartbank.sentiment.service;



import lombok.RequiredArgsConstructor;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import org.springframework.stereotype.Service;

import com.smartbank.smartbank.sentiment.document.SentimentAnalysisDocument;
import com.smartbank.smartbank.sentiment.dto.SentimentStatisticsResponse;
import com.smartbank.smartbank.sentiment.model.SentimentType;

@Service
@RequiredArgsConstructor
public class SentimentAnalyticsService {

    private final MongoTemplate mongoTemplate;

    public SentimentStatisticsResponse getStatistics() {

        long total = mongoTemplate.count(
            new Query(),
            SentimentAnalysisDocument.class
        );

        long positive = countBy(
            "sentiment",
            SentimentType.POSITIVE
        );

        long negative = countBy(
            "sentiment",
            SentimentType.NEGATIVE
        );

        long neutral = countBy(
            "sentiment",
            SentimentType.NEUTRAL
        );

        long urgent = countBy("urgent", true);

        long dissatisfied = countBy(
            "dissatisfactionDetected",
            true
        );

        double negativePercentage = total == 0
            ? 0
            : Math.round(
                (negative * 10000.0) / total
            ) / 100.0;

        return new SentimentStatisticsResponse(
            total,
            positive,
            negative,
            neutral,
            urgent,
            dissatisfied,
            negativePercentage
        );
    }

    private long countBy(String field, Object value) {

        Query query = new Query();

        query.addCriteria(
            Criteria.where(field).is(value)
        );

        return mongoTemplate.count(
            query,
            SentimentAnalysisDocument.class
        );
    }
}
