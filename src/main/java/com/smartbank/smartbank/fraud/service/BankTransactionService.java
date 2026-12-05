package com.smartbank.smartbank.fraud.service;

import com.smartbank.smartbank.common.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartbank.smartbank.auth.entity.User;
import com.smartbank.smartbank.auth.repository.UserRepository;
import com.smartbank.smartbank.events.outbox.OutboxService;
import com.smartbank.smartbank.events.payload.TransactionCreatedEvent;
import com.smartbank.smartbank.fraud.dto.SimulatedTransactionRequest;
import com.smartbank.smartbank.fraud.dto.TransactionResponse;
import com.smartbank.smartbank.fraud.entity.BankTransaction;
import com.smartbank.smartbank.fraud.entity.FraudAlert;
import com.smartbank.smartbank.fraud.entity.FraudAlertStatus;
import com.smartbank.smartbank.fraud.repository.BankTransactionRepository;
import com.smartbank.smartbank.fraud.repository.FraudAlertRepository;

import java.util.List;
import java.util.UUID;

// import com.smartbank.events.outbox.OutboxService;
// import com.smartbank.events.payload.TransactionCreatedEvent;

@Service
@RequiredArgsConstructor
public class BankTransactionService {

        private final BankTransactionRepository transactionRepository;
        private final FraudAlertRepository alertRepository;
        private final UserRepository userRepository;
        private final TransactionVelocityService velocityService;
        private final FraudRiskScoringService scoringService;

        private final OutboxService outboxService;

        @Transactional
        public TransactionResponse simulate(
                        UUID customerId,
                        SimulatedTransactionRequest request) {
                User customer = userRepository.findById(customerId)
                                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

                long recentCount = velocityService.recordAndGetCount(customerId);

                FraudRiskScoringService.Assessment assessment = scoringService.assess(
                                request.amount(),
                                request.newBeneficiary(),
                                recentCount);

                BankTransaction transaction = BankTransaction.builder()
                                .customer(customer)
                                .amount(request.amount())
                                .currency(request.currency())
                                .beneficiaryReference(request.beneficiaryReference())
                                .newBeneficiary(request.newBeneficiary())
                                .locationCode(request.locationCode())
                                .deviceReference(request.deviceReference())
                                .riskScore(assessment.score())
                                .riskLevel(assessment.level())
                                .suspicious(assessment.suspicious())
                                .build();

                BankTransaction saved = transactionRepository.save(transaction);

                outboxService.addEvent(
                                "BANK_TRANSACTION",
                                saved.getId().toString(),
                                "TransactionCreated",
                                "smartbank.transaction.created",
                                new TransactionCreatedEvent(
                                                UUID.randomUUID(),
                                                saved.getId(),
                                                customer.getId(),
                                                saved.getAmount(),
                                                saved.getCurrency(),
                                                saved.getRiskScore(),
                                                saved.getRiskLevel().name(),
                                                saved.isSuspicious(),
                                                saved.getCreatedAt()));

                if (assessment.suspicious()) {
                        FraudAlert alert = FraudAlert.builder()
                                        .transaction(saved)
                                        .status(FraudAlertStatus.OPEN)
                                        .riskScore(assessment.score())
                                        .reason(assessment.reason())
                                        .build();

                        alertRepository.save(alert);
                }

                return toResponse(saved);
        }

        @Transactional(readOnly = true)
        public List<TransactionResponse> getCustomerTransactions(
                        UUID customerId) {
                return transactionRepository
                                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                                .stream()
                                .map(this::toResponse)
                                .toList();
        }

        private TransactionResponse toResponse(
                        BankTransaction transaction) {
                return new TransactionResponse(
                                transaction.getId(),
                                transaction.getAmount(),
                                transaction.getCurrency(),
                                transaction.getBeneficiaryReference(),
                                transaction.getRiskScore(),
                                transaction.getRiskLevel(),
                                transaction.isSuspicious(),
                                transaction.getCreatedAt());
        }
}
