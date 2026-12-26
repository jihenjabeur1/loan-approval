package com.jihen.loan.lending;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse create(@Valid @RequestBody LoanRequest request,
                               @RequestHeader("X-User-Id") Long userId) {
        Loan loan = loanService.create(request.amount(),
                request.durationMonths(), request.clientId(), userId);
        return LoanResponse.from(loan);
    }

    @GetMapping("/{id}")
    public LoanResponse get(@PathVariable Long id) {
        return LoanResponse.from(loanService.get(id));
    }

    @PostMapping("/{id}/approve")
    public LoanResponse approve(@PathVariable Long id,
                                @RequestHeader("X-User-Id") Long userId) {
        return LoanResponse.from(loanService.approve(id, userId));
    }

    @PostMapping("/{id}/reject")
    public LoanResponse reject(@PathVariable Long id,
                               @RequestHeader("X-User-Id") Long userId) {
        return LoanResponse.from(loanService.reject(id, userId));
    }
}