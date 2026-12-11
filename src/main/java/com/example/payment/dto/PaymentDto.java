package com.example.payment.dto;

import com.example.payment.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
public record PaymentDto(Long id,Long accountId,String accountNumber,BigDecimal amount,Currency currency,
    String description,PaymentStatus status,Instant createdAt) {
    public static PaymentDto from(Payment p){
        return new PaymentDto(p.getId(),p.getAccountId(),p.getAccountNumber(),p.getAmount(),p.getCurrency(),p.getDescription(),p.getStatus(),p.getCreatedAt());
    }
}