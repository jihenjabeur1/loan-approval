package com.jihen.loan.lending;

import java.math.BigDecimal;

public record LoanResponse(Long id, BigDecimal amount, int durationMonths, LoanStatus status, Long clientId){
    static LoanResponse from(Loan loan){
        return new LoanResponse(loan.getId(),loan.getAmount(),loan.getDurationMonths() ,loan.getStatus(), loan.getClient().getId());
    }
}