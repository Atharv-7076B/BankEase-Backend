package com.bankease.ExceptionHandler;

public class InvalidAccNumber extends RuntimeException {
    public InvalidAccNumber(String message) {
        super(message);
    }
}

