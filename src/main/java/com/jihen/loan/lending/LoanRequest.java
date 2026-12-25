package com.jihen.loan.lending;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LoanRequest(
        @NotNull Long clientId,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String createdBy) {
}