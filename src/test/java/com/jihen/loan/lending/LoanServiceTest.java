package com.jihen.loan.lending;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jihen.loan.audit.AuditLog;
import com.jihen.loan.audit.AuditLogRepository;
import com.jihen.loan.client.Client;
import com.jihen.loan.client.ClientRepository;
import com.jihen.loan.client.KycStatus;
import com.jihen.loan.common.NotAllowedException;
import com.jihen.loan.user.AppUser;
import com.jihen.loan.user.AppUserRepository;
import com.jihen.loan.user.Role;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    void officerCannotApprove() {
        AppUser sami = new AppUser("sami", "Sami Ali", Role.OFFICER);
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(sami));

        assertThrows(NotAllowedException.class,
                () -> loanService.approve(5L, 1L));
    }
    @Test
    void approverCanApprove() {
        AppUser sami = new AppUser("sami", "Sami Ali", Role.OFFICER);
        AppUser leila = new AppUser("leila", "Leila Trabelsi", Role.APPROVER);
        Client amal = new Client("Amal");
        amal.setKycStatus(KycStatus.VERIFIED);
        Loan loan = new Loan(new BigDecimal("10000"), 24, amal, sami);

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(leila));
        when(loanRepository.findById(5L)).thenReturn(Optional.of(loan));

        loanService.approve(5L, 2L);

        assertEquals(LoanStatus.APPROVED, loan.getStatus());
        verify(auditLogRepository).save(any(AuditLog.class));
    }
    @Test
    void officerCannotReject() {
        AppUser sami = new AppUser("sami", "Sami Ali", Role.OFFICER);
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(sami));

        assertThrows(NotAllowedException.class,
                () -> loanService.reject(5L, 1L));
    }
    @Test
    void creatingALoanWritesAnAuditLine() {
        AppUser sami = new AppUser("sami", "Sami Ali", Role.OFFICER);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(new Client("Amal")));
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(sami));

        Loan loan = loanService.create(new BigDecimal("4000"), 12, 1L, 1L);

        assertEquals(LoanStatus.PENDING, loan.getStatus());
        verify(loanRepository).save(loan);
        verify(auditLogRepository).save(any(AuditLog.class));
    }
}