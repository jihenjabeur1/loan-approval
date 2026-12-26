package com.jihen.loan.lending;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LoanRequest(
        @NotNull @Positive BigDecimal amount,
        @Positive int durationMonths,
        @NotNull Long clientId) {
}