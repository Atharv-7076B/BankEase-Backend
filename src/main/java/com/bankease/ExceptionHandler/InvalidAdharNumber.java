package com.bankease.ExceptionHandler;

public class InvalidAdharNumber extends RuntimeException{
    public InvalidAdharNumber(String message) {
        super(message);
    }
}

