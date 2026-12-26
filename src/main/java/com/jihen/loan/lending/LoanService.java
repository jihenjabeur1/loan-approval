package com.jihen.loan.lending;

import java.math.BigDecimal;

import com.jihen.loan.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jihen.loan.audit.AuditAction;
import com.jihen.loan.audit.AuditLog;
import com.jihen.loan.audit.AuditLogRepository;
import com.jihen.loan.client.Client;
import com.jihen.loan.client.ClientRepository;
import com.jihen.loan.common.NotAllowedException;
import com.jihen.loan.user.AppUser;
import com.jihen.loan.user.AppUserRepository;
import com.jihen.loan.user.Role;
@Service
public class LoanService {
    private final AppUserRepository appUserRepository;
    private final LoanRepository loanRepository;
    private final ClientRepository clientRepository;
    private final AuditLogRepository auditLogRepository;

    public LoanService(LoanRepository loanRepository,
                    AppUserRepository appUserRepository,
                    AuditLogRepository auditLogRepository,
                    ClientRepository clientRepository) {
        this.loanRepository = loanRepository;
        this.appUserRepository = appUserRepository;
        this.auditLogRepository = auditLogRepository;
        this.clientRepository=clientRepository;
    }

    @Transactional
    public Loan approve(Long loanId,Long userId){
        AppUser user = appUserRepository.findById(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (user.getRole() != Role.APPROVER)
            {throw new NotAllowedException("Access Denied!");}
        Loan loan = loanRepository.findById(loanId)
        .orElseThrow(()-> new IllegalArgumentException("Loan not found!"));
        loan.approve(user);
        auditLogRepository.save(new AuditLog(loan, user, AuditAction.APPROVED));
        return loan;
    }
    @Transactional
    public Loan reject(Long loanId, Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (user.getRole() != Role.APPROVER) {
            throw new NotAllowedException("Only an approver can decide on a loan.");
        }
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found."));
        loan.reject(user);
        auditLogRepository.save(new AuditLog(loan, user, AuditAction.REJECTED));
        return loan;}
    
    @Transactional
    public Loan create(BigDecimal amount, int durationMonths, Long clientId, Long userId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found."));
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Loan loan = new Loan(amount, durationMonths, client, user);
        loanRepository.save(loan);
        auditLogRepository.save(new AuditLog(loan, user, AuditAction.CREATED));
        return loan;
    }
    @Transactional(readOnly = true)
    public Loan get(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found."));
    }
}
