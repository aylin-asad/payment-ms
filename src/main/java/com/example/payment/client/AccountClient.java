package com.example.payment.client;

import com.example.payment.config.AccountClientConfig;
import com.example.payment.dto.AccountDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name="account-ms",url="${account-service.url}",configuration=AccountClientConfig.class)
public interface AccountClient {
    @GetMapping("/api/accounts/by-number/{accountNumber}")
    AccountDto getByAccountNumber(@PathVariable("accountNumber") String accountNumber);
}