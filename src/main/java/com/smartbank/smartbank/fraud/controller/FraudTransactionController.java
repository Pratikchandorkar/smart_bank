
package com.smartbank.smartbank.fraud.controller;

import com.smartbank.smartbank.common.exception.ResourceNotFoundException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.smartbank.smartbank.auth.entity.User;
import com.smartbank.smartbank.auth.repository.UserRepository;
import com.smartbank.smartbank.fraud.dto.SimulatedTransactionRequest;
import com.smartbank.smartbank.fraud.dto.TransactionResponse;
import com.smartbank.smartbank.fraud.service.BankTransactionService;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Transaction Simulation",
    description = "Simulated banking transactions and risk assessment"
)
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class FraudTransactionController {

    private final BankTransactionService transactionService;
    private final UserRepository userRepository;

    @Operation(
        summary = "Simulate a transaction",
        description = """
            Records a simulated customer transaction,
            evaluates configured fraud rules, and creates
            an alert when the risk score crosses the threshold.
            """
    )
    @PostMapping("/simulate")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<TransactionResponse> simulate(
            @Valid @RequestBody SimulatedTransactionRequest request,
            Authentication authentication
    ) {
        User customer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated customer not found"
                        )
                );

        TransactionResponse response = transactionService.simulate(
                customer.getId(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
        summary = "Get my transactions",
        description = """
            Retrieves the transaction history belonging to
            the currently authenticated customer.
            Customers cannot access another customer's transactions.
            """
    )
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<TransactionResponse>> getMyTransactions(
            Authentication authentication
    ) {
        User customer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated customer not found"
                        )
                );

        return ResponseEntity.ok(
                transactionService.getCustomerTransactions(customer.getId())
        );
    }
}
