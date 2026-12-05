package com.smartbank.smartbank.fraud.dto;




import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SimulatedTransactionRequest(

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String currency,

        @NotBlank
        @Size(max = 100)
        String beneficiaryReference,

        boolean newBeneficiary,

        @Size(max = 50)
        String locationCode,

        @Size(max = 100)
        String deviceReference
) {}

