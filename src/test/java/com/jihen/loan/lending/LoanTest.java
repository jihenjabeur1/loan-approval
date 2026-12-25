package com.jihen.loan.lending;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.jihen.loan.client.Client;
import com.jihen.loan.client.KycStatus;
import com.jihen.loan.common.BusinessRuleException;
import com.jihen.loan.common.NotAllowedException;
import com.jihen.loan.user.AppUser;
import com.jihen.loan.user.Role;


import java.math.BigDecimal;


public class LoanTest {
    private final Client client = new Client("Amal");
    private final AppUser officer= new AppUser("sami", "sami ali", Role.OFFICER);

    @Test
    void negativeAmountIsRefused(){
        assertThrows(IllegalArgumentException.class,
            () -> new Loan(new BigDecimal("-500"),12,client, officer));
    }
    @Test
    void zeroAmountIsRefused(){
        assertThrows(IllegalArgumentException.class,
            () -> new Loan(new BigDecimal("0"),12,client,officer));
        
    }
    @Test
    void zeroDurationIsRefused(){
        assertThrows(IllegalArgumentException.class,
            () -> new Loan(new BigDecimal("40000"),0,client,officer));
        
    }
    @Test
    void validLoanIsPending(){
        Loan loan=new Loan(new BigDecimal(4000), 12, client, officer);
        assertEquals(LoanStatus.PENDING,loan.getStatus());
    }
    @Test
    void creatorCannotApprove(){
        AppUser leila = new AppUser("leila", "Leila Trabelsi", Role.APPROVER);
        Loan loan=new Loan(new BigDecimal(4000), 12, client, leila);
        assertThrows(NotAllowedException.class,()->loan.approve(leila));

    }
     @Test
    void unverifiedClientCannotBeApproved(){
        AppUser sami = new AppUser("sami", "Sami jabeur", Role.OFFICER);
        Client amal = new Client("Amal");
        amal.setKycStatus(KycStatus.PENDING);
        AppUser leila = new AppUser("leila", "Leila Trabelsi", Role.APPROVER);
        Loan loan=new Loan(new BigDecimal(4000), 12, amal, sami);
        assertThrows(BusinessRuleException.class,()->loan.approve(leila));}
    
    @Test
    void connotapprovetwice()
    {
        AppUser leila = new AppUser("leila", "Leila Trabelsi", Role.APPROVER);
        AppUser sami = new AppUser("sami", "Sami jabeur", Role.OFFICER);
        Client amal = new Client("Amal");
        amal.setKycStatus(KycStatus.VERIFIED);
        Loan loan=new Loan(new BigDecimal(4000), 12, amal, sami);
        loan.approve(leila);
        assertThrows(BusinessRuleException.class,()->loan.approve(leila));}

    @Test
    void approverCanReject (){
        AppUser sami = new AppUser("sami", "Sami jabeur", Role.OFFICER);
        AppUser leila = new AppUser("leila", "Leila Trabelsi", Role.APPROVER);
        Client amal = new Client("Amal");
        Loan loan=new Loan(new BigDecimal(4000), 12, amal, sami);
        loan.reject(leila);
        assertEquals(LoanStatus.REJECTED, loan.getStatus());

    }
    @Test
    void creatorCannotReject() {
        AppUser leila = new AppUser("leila", "Leila Trabelsi", Role.APPROVER);
        Loan loan = new Loan(new BigDecimal("4000"), 12, new Client("Amal"), leila);

        assertThrows(NotAllowedException.class, () -> loan.reject(leila));
    }
}
