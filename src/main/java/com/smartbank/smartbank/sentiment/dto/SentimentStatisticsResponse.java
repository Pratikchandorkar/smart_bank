package com.smartbank.smartbank.sentiment.dto;




public record SentimentStatisticsResponse(

    long totalAnalyses,

    long positiveCount,

    long negativeCount,

    long neutralCount,

    long urgentCount,

    long dissatisfiedCount,

    double negativePercentage

) {}

