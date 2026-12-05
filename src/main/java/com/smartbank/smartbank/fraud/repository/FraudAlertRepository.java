package com.smartbank.smartbank.fraud.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.smartbank.smartbank.fraud.entity.FraudAlert;
import com.smartbank.smartbank.fraud.entity.FraudAlertStatus;

import java.util.List;
import java.util.UUID;

public interface FraudAlertRepository
        extends JpaRepository<FraudAlert, UUID> {

    List<FraudAlert> findByStatusOrderByCreatedAtAsc(
            FraudAlertStatus status
    );

    List<FraudAlert> findAllByOrderByCreatedAtDesc();

    long countByStatus(
        FraudAlertStatus status
);
}
