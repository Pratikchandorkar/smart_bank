package com.smartbank.smartbank.analytics.dto;




import java.io.Serializable;
import java.time.LocalDateTime;

public record OperationalAnalyticsResponse(
        long totalComplaints,
        long openComplaints,
        long assignedComplaints,
        long inProgressComplaints,
        long escalatedComplaints,
        long resolvedComplaints,

        long totalTransactions,
        long suspiciousTransactions,

        long openFraudAlerts,
        long alertsUnderReview,
        long confirmedFraudAlerts,

        long totalSentimentAnalyses,
        long negativeSentimentAnalyses,
        long urgentSentimentAnalyses,
        long dissatisfiedSentimentAnalyses,

        LocalDateTime generatedAt
) implements Serializable {}

