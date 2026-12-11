package com.example.payment.dto;

import com.example.payment.entity.Currency;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CreatePaymentRequest(@NotBlank @Size(max=20) String accountNumber,
    @NotNull @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal amount,
    @NotNull Currency currency,@Size(max=255) String description) {}