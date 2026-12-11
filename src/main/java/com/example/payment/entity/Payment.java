package com.example.payment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="payments",indexes={@Index(name="idx_payments_account_id",columnList="account_id")})
public class Payment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="account_id",nullable=false) private Long accountId;
    @Column(nullable=false,length=20) private String accountNumber;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=3) private Currency currency;
    @Column(length=255) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private PaymentStatus status;
    @Column(nullable=false,updatable=false) private Instant createdAt;
    protected Payment(){}
    public Payment(Long accountId,String accountNumber,BigDecimal amount,Currency currency,String description){
        this.accountId=accountId;this.accountNumber=accountNumber;this.amount=amount;this.currency=currency;
        this.description=description;this.status=PaymentStatus.COMPLETED;this.createdAt=Instant.now();
    }
    public Long getId(){return id;}
    public Long getAccountId(){return accountId;}
    public String getAccountNumber(){return accountNumber;}
    public BigDecimal getAmount(){return amount;}
    public Currency getCurrency(){return currency;}
    public String getDescription(){return description;}
    public PaymentStatus getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;}
}