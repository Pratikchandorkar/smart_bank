package com.smartbank.smartbank.fraud.controller;

import com.smartbank.smartbank.common.exception.ResourceNotFoundException;



import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.smartbank.smartbank.auth.entity.User;
import com.smartbank.smartbank.auth.repository.UserRepository;
import com.smartbank.smartbank.fraud.dto.FraudAlertResponse;
import com.smartbank.smartbank.fraud.dto.FraudAlertReviewRequest;
import com.smartbank.smartbank.fraud.service.FraudAlertService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fraud-alerts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('FRAUD_ANALYST','MANAGER','ADMIN')")
public class FraudAlertController {

    private final FraudAlertService alertService;
    private final UserRepository userRepository;

    @GetMapping("/open")
    public ResponseEntity<List<FraudAlertResponse>> getOpenAlerts() {
        return ResponseEntity.ok(alertService.getOpenAlerts());
    }

    @GetMapping
    public ResponseEntity<List<FraudAlertResponse>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    @PatchMapping("/{alertId}/review")
    public ResponseEntity<FraudAlertResponse> reviewAlert(
            @PathVariable UUID alertId,
            @Valid @RequestBody FraudAlertReviewRequest request,
            Authentication authentication
    ) {
        User reviewer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated reviewer not found"
                        )
                );

        return ResponseEntity.ok(
                alertService.reviewAlert(
                        alertId,
                        reviewer.getId(),
                        request
                )
        );
    }
}
