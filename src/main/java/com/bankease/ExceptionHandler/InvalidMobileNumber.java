package com.bankease.ExceptionHandler;

public class InvalidMobileNumber extends RuntimeException{
    public InvalidMobileNumber(String message) {
        super(message);
    }
}

