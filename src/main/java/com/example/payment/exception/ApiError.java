package com.example.payment.exception;

import java.time.Instant;
public record ApiError(int status, String message, Instant timestamp, String path) {}