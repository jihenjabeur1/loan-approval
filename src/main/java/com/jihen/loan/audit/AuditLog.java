package com.jihen.loan.audit;

import java.time.Instant;

import com.jihen.loan.lending.Loan;
import com.jihen.loan.user.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class AuditLog {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
     @JoinColumn(name = "loan_id", nullable = false,updatable = false)
    private Loan loan_id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
     @JoinColumn(name = "performed_by", nullable = false,updatable = false)
    private AppUser performedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,updatable = false)
    private AuditAction action;
    
    protected AuditLog(){

    }
    public AuditLog(Loan loan_id,AppUser performedBy, AuditAction action){
        this.loan_id = loan_id;
        this.performedBy = performedBy;
        this.action=action;
        this.createdAt =Instant.now();
    }
    @Column(nullable = false,updatable = false)
    private Instant createdAt;

    public Loan getLoan(){
        return loan_id;
    }
    public AppUser getPerformedBy(){
        return performedBy;
    }
    public AuditAction getAction(){
        return action;
    }
    public Instant getcreatedAt(){
        return createdAt;
    }

}
