package com.smartbank.smartbank.analytics.service;



import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartbank.smartbank.analytics.dto.OperationalAnalyticsResponse;
import com.smartbank.smartbank.complaint.entity.ComplaintStatus;
import com.smartbank.smartbank.complaint.repository.ComplaintRepository;
import com.smartbank.smartbank.fraud.entity.FraudAlertStatus;
import com.smartbank.smartbank.fraud.repository.BankTransactionRepository;
import com.smartbank.smartbank.fraud.repository.FraudAlertRepository;
import com.smartbank.smartbank.sentiment.document.SentimentAnalysisDocument;
import com.smartbank.smartbank.sentiment.model.SentimentType;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OperationalAnalyticsService {

    private final ComplaintRepository complaintRepository;
    private final BankTransactionRepository transactionRepository;
    private final FraudAlertRepository alertRepository;
    private final MongoTemplate mongoTemplate;

    @Cacheable(
            value = "operational-analytics",
            key = "'dashboard-v1'"
    )
    @Transactional(readOnly = true)
    public OperationalAnalyticsResponse getDashboard() {

        long totalComplaints = complaintRepository.count();

        long openComplaints =
                complaintRepository.countByStatus(ComplaintStatus.OPEN);

        long assignedComplaints =
                complaintRepository.countByStatus(ComplaintStatus.ASSIGNED);

        long inProgressComplaints =
                complaintRepository.countByStatus(
                        ComplaintStatus.IN_PROGRESS
                );

        long escalatedComplaints =
                complaintRepository.countByStatus(
                        ComplaintStatus.ESCALATED
                );

        long resolvedComplaints =
                complaintRepository.countByStatus(
                        ComplaintStatus.RESOLVED
                );

        long totalTransactions = transactionRepository.count();

        long suspiciousTransactions =
                transactionRepository.countBySuspiciousTrue();

        long openAlerts =
                alertRepository.countByStatus(FraudAlertStatus.OPEN);

        long alertsUnderReview =
                alertRepository.countByStatus(
                        FraudAlertStatus.UNDER_REVIEW
                );

        long confirmedFraudAlerts =
                alertRepository.countByStatus(
                        FraudAlertStatus.CONFIRMED_FRAUD
                );

        long totalSentiments = countSentiments(null);
        long negativeSentiments = countSentiments(
                Criteria.where("sentiment").is(SentimentType.NEGATIVE.name())
        );

        long urgentSentiments = countSentiments(
                Criteria.where("urgent").is(true)
        );

        long dissatisfiedSentiments = countSentiments(
                Criteria.where("dissatisfactionDetected").is(true)
        );

        return new OperationalAnalyticsResponse(
                totalComplaints,
                openComplaints,
                assignedComplaints,
                inProgressComplaints,
                escalatedComplaints,
                resolvedComplaints,
                totalTransactions,
                suspiciousTransactions,
                openAlerts,
                alertsUnderReview,
                confirmedFraudAlerts,
                totalSentiments,
                negativeSentiments,
                urgentSentiments,
                dissatisfiedSentiments,
                LocalDateTime.now()
        );
    }

    private long countSentiments(Criteria criteria) {
        Query query = criteria == null
                ? new Query()
                : new Query(criteria);

        return mongoTemplate.count(
                query,
                SentimentAnalysisDocument.class
        );
    }
}
