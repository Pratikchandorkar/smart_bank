package com.smartbank.smartbank.fraud.dto;



import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.smartbank.smartbank.fraud.entity.RiskLevel;

public record TransactionResponse(
        UUID id,
        BigDecimal amount,
        String currency,
        String beneficiaryReference,
        int riskScore,
        RiskLevel riskLevel,
        boolean suspicious,
        LocalDateTime createdAt
) {}

