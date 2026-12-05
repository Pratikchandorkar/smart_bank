package com.smartbank.smartbank.fraud.dto;



import com.smartbank.smartbank.fraud.entity.FraudAlertStatus;

import jakarta.validation.constraints.NotNull;

public record FraudAlertReviewRequest(
        @NotNull FraudAlertStatus status
) {}

