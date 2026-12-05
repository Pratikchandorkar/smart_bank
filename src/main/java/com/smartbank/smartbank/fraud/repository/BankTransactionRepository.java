package com.smartbank.smartbank.fraud.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartbank.smartbank.fraud.entity.BankTransaction;

import java.util.List;
import java.util.UUID;

public interface BankTransactionRepository
                extends JpaRepository<BankTransaction, UUID> {

        List<BankTransaction> findByCustomerIdOrderByCreatedAtDesc(
                        UUID customerId);

        List<BankTransaction> findTop20BySuspiciousTrueOrderByCreatedAtDesc();

        long countBySuspiciousTrue();

}
