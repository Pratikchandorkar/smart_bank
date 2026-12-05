package com.smartbank.smartbank.sentiment.model;



import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentimentResult {

    private SentimentType sentiment;

    private SentimentLevel level;

    private double score;

    private double confidence;

    private boolean urgent;

    private boolean dissatisfactionDetected;

    private List<String> detectedPositiveKeywords;

    private List<String> detectedNegativeKeywords;

    private List<String> detectedUrgencyKeywords;

    private String explanation;
}

