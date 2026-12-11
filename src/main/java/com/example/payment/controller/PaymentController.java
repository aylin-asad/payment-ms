package com.example.payment.controller;

import com.example.payment.dto.*;
import com.example.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;
    public PaymentController(PaymentService payments){this.payments=payments;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="bearerAuth")
    public PaymentDto create(@Valid @RequestBody CreatePaymentRequest r){return payments.create(r);}
    @GetMapping("/{id}") public PaymentDto get(@PathVariable Long id){return payments.get(id);}
    @GetMapping public List<PaymentDto> list(@RequestParam String accountNumber){return payments.list(accountNumber);}
}