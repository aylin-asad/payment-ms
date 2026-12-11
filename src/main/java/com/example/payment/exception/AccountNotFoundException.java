package com.example.payment.exception;

import org.springframework.http.HttpStatus;
public class AccountNotFoundException extends ApiException {
    public AccountNotFoundException(String message) { super(HttpStatus.NOT_FOUND, message); }
}