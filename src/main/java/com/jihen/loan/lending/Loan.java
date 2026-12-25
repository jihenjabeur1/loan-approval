package com.jihen.loan.lending;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

import com.jihen.loan.client.Client;
import com.jihen.loan.client.KycStatus;
import com.jihen.loan.common.BusinessRuleException;
import com.jihen.loan.common.NotAllowedException;
import com.jihen.loan.user.AppUser;


@Entity
public class Loan {
    
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision=15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.PENDING;

    @Column(nullable = false)
    private int durationMonths;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by",updatable = false)
    private AppUser createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by")
    private AppUser decidedBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Version
    private int version;

    private Instant decidedAt;

    protected Loan(){}

    public  Loan(BigDecimal amount,int durationMonths, Client client,AppUser createdBy){
        if (amount==null ||amount.signum() <=0)
            {throw new IllegalArgumentException("Amount must be greater than zero. ");}

        if (durationMonths<=0)
            {throw new IllegalArgumentException("Duration must be greater than zero. ");}

        this.amount=amount;
        this.durationMonths=durationMonths;
        this.client=client;
        this.createdBy=createdBy;
        this.createdAt = Instant.now();

    }
    public Long getId(){return id;}
    public LoanStatus getStatus(){return status;}
    public AppUser getCreatedBy(){return createdBy;}
    public AppUser getDecidedBy(){return decidedBy;}
    public BigDecimal getAmount(){return amount;}
    public Client getClient(){return client;}
    public int getDurationMonths(){return durationMonths;}
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDecidedAt() { return decidedAt; }

    public void approve(AppUser approver){
        if(status != LoanStatus.PENDING){
            throw new BusinessRuleException("Loan Status Different of PENDING");
        }
        
        if (createdBy.getUsername().equals(approver.getUsername())){
            throw new NotAllowedException("You cannot approve a loan that you created.");
        }

        if(client.getkycStatus()!=KycStatus.VERIFIED){
            throw new BusinessRuleException("Client KYC Not Verified");
        }

        status = LoanStatus.APPROVED;
        decidedBy = approver;
        decidedAt=Instant.now();

    } 
    public void reject(AppUser rejector){
        if (status != LoanStatus.PENDING) {
        throw new BusinessRuleException("Only a pending loan can be decided.");
        }
        if (createdBy.getUsername().equals(rejector.getUsername())) {
            throw new NotAllowedException("You cannot reject a loan that you created.");
        }
        status = LoanStatus.REJECTED;
        decidedBy = rejector;
        decidedAt=Instant.now();
    }
}
