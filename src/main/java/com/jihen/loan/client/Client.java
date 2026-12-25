package com.jihen.loan.client;
import jakarta.persistence.*;

@Entity
public class Client {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable =false)
    private KycStatus kycStatus = KycStatus.PENDING;

    protected Client() {

    }

    public Client(String name){
        this.name = name;
    }

    public Long getId(){return id;}
    public String getName() {return name;}
    public KycStatus getkycStatus() { return kycStatus;}
    public void setKycStatus(KycStatus kycStatus) {this.kycStatus = kycStatus;}


}
