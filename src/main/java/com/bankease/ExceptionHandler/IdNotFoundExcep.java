package com.bankease.ExceptionHandler;

public class IdNotFoundExcep extends RuntimeException{
    public IdNotFoundExcep(String message) {
        super(message);
    }
}

