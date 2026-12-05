package com.smartbank.smartbank.fraud.service;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.smartbank.smartbank.fraud.entity.RiskLevel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class FraudRiskScoringService {

    @Value("${smartbank.fraud.medium-amount-threshold:50000}")
    private BigDecimal mediumAmountThreshold;

    @Value("${smartbank.fraud.high-amount-threshold:100000}")
    private BigDecimal highAmountThreshold;

    @Value("${smartbank.fraud.velocity-medium-count:3}")
    private int mediumVelocityCount;

    @Value("${smartbank.fraud.velocity-high-count:5}")
    private int highVelocityCount;

    @Value("${smartbank.fraud.alert-score-threshold:50}")
    private int alertScoreThreshold;

    public Assessment assess(
            BigDecimal amount,
            boolean newBeneficiary,
            long recentTransactionCount
    ) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        if (amount.compareTo(highAmountThreshold) >= 0) {
            score += 35;
            reasons.add("Transaction amount exceeds high-value threshold");
        } else if (amount.compareTo(mediumAmountThreshold) >= 0) {
            score += 20;
            reasons.add("Transaction amount exceeds medium-value threshold");
        }

        if (newBeneficiary) {
            score += 25;
            reasons.add("Transaction uses a newly added beneficiary");
        }

        if (recentTransactionCount >= highVelocityCount) {
            score += 40;
            reasons.add("High transaction velocity detected");
        } else if (recentTransactionCount >= mediumVelocityCount) {
            score += 25;
            reasons.add("Elevated transaction velocity detected");
        }

        score = Math.min(score, 100);

        RiskLevel level;
        if (score >= 75) {
            level = RiskLevel.CRITICAL;
        } else if (score >= alertScoreThreshold) {
            level = RiskLevel.HIGH;
        } else if (score >= 25) {
            level = RiskLevel.MEDIUM;
        } else {
            level = RiskLevel.LOW;
        }

        return new Assessment(
                score,
                level,
                score >= alertScoreThreshold,
                reasons.isEmpty()
                        ? "No configured risk indicators detected"
                        : String.join("; ", reasons)
        );
    }

    public record Assessment(
            int score,
            RiskLevel level,
            boolean suspicious,
            String reason
    ) {}
}

