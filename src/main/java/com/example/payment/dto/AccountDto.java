package com.example.payment.dto;

import com.example.payment.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
public record AccountDto(Long id,String accountNumber,Currency currency,BigDecimal balance,AccountStatus status,Long userId,Instant createdAt) {}