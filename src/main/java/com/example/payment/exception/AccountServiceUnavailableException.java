package com.example.payment.exception;

import org.springframework.http.HttpStatus;
public class AccountServiceUnavailableException extends ApiException {
    public AccountServiceUnavailableException(String message) { super(HttpStatus.SERVICE_UNAVAILABLE, message); }
}