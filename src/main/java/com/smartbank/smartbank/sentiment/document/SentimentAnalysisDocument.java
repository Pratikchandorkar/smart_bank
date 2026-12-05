package com.smartbank.smartbank.sentiment.document;



import lombok.*;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.smartbank.smartbank.sentiment.model.SentimentLevel;
import com.smartbank.smartbank.sentiment.model.SentimentType;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "sentiment_analyses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentimentAnalysisDocument {

    @Id
    private String id;

    @Indexed
    private String complaintId;

    private String source;

    private SentimentType sentiment;

    private SentimentLevel level;

    private double score;

    private double confidence;

    private boolean urgent;

    private boolean dissatisfactionDetected;

    private List<String> positiveKeywords;

    private List<String> negativeKeywords;

    private List<String> urgencyKeywords;

    private String explanation;

    @Indexed
    private LocalDateTime analyzedAt;
}

