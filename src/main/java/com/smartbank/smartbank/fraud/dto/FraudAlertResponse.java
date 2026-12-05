package com.smartbank.smartbank.fraud.dto;



import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.smartbank.smartbank.fraud.entity.FraudAlertStatus;
import com.smartbank.smartbank.fraud.entity.RiskLevel;

public record FraudAlertResponse(
        UUID id,
        UUID transactionId,
        UUID customerId,
        BigDecimal amount,
        String currency,
        int riskScore,
        RiskLevel riskLevel,
        FraudAlertStatus status,
        String reason,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) {}

