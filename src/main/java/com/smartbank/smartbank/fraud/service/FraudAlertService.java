package com.smartbank.smartbank.fraud.service;

import com.smartbank.smartbank.common.exception.ResourceNotFoundException;



import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartbank.smartbank.auth.entity.User;
import com.smartbank.smartbank.auth.repository.UserRepository;
import com.smartbank.smartbank.fraud.dto.FraudAlertResponse;
import com.smartbank.smartbank.fraud.dto.FraudAlertReviewRequest;
import com.smartbank.smartbank.fraud.entity.BankTransaction;
import com.smartbank.smartbank.fraud.entity.FraudAlert;
import com.smartbank.smartbank.fraud.entity.FraudAlertStatus;
import com.smartbank.smartbank.fraud.repository.FraudAlertRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FraudAlertService {

    private final FraudAlertRepository alertRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<FraudAlertResponse> getOpenAlerts() {
        return alertRepository
                .findByStatusOrderByCreatedAtAsc(FraudAlertStatus.OPEN)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FraudAlertResponse> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FraudAlertResponse reviewAlert(
            UUID alertId,
            UUID reviewerId,
            FraudAlertReviewRequest request
    ) {
        FraudAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Fraud alert not found")
                );

        FraudAlertStatus newStatus = request.status();

        if (newStatus != FraudAlertStatus.UNDER_REVIEW
                && newStatus != FraudAlertStatus.CONFIRMED_FRAUD
                && newStatus != FraudAlertStatus.NOT_FRAUD
                && newStatus != FraudAlertStatus.RESOLVED) {
            throw new IllegalArgumentException(
                    "Unsupported fraud alert review status"
            );
        }

        if (alert.getStatus() == FraudAlertStatus.CONFIRMED_FRAUD
                || alert.getStatus() == FraudAlertStatus.NOT_FRAUD
                || alert.getStatus() == FraudAlertStatus.RESOLVED) {
            throw new IllegalStateException(
                    "This fraud alert has already been closed"
            );
        }

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reviewer not found")
                );

        alert.setStatus(newStatus);
        alert.setReviewedBy(reviewer);
        alert.setReviewedAt(LocalDateTime.now());

        return toResponse(alertRepository.save(alert));
    }

    private FraudAlertResponse toResponse(FraudAlert alert) {
        BankTransaction transaction = alert.getTransaction();

        return new FraudAlertResponse(
                alert.getId(),
                transaction.getId(),
                transaction.getCustomer().getId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                alert.getRiskScore(),
                transaction.getRiskLevel(),
                alert.getStatus(),
                alert.getReason(),
                alert.getCreatedAt(),
                alert.getReviewedAt()
        );
    }
}

