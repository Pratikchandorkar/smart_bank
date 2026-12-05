package com.smartbank.smartbank.sentiment.dto;



import java.util.List;

import com.smartbank.smartbank.sentiment.model.SentimentLevel;
import com.smartbank.smartbank.sentiment.model.SentimentType;

public record SentimentResponse(

    SentimentType sentiment,

    SentimentLevel level,

    double score,

    double confidence,

    boolean urgent,

    boolean dissatisfactionDetected,

    List<String> positiveKeywords,

    List<String> negativeKeywords,

    List<String> urgencyKeywords,

    String explanation

) {}
