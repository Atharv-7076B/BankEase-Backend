package com.bankease.ExceptionHandler;

public class InvalidEmail extends RuntimeException{
    public InvalidEmail(String message) {
        super(message);
    }
}

