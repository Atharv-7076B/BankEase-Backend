package com.bankease.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bankease.ExceptionHandler.IdNotFoundExcep;
import com.bankease.ExceptionHandler.InvalidAccNumber;
import com.bankease.ExceptionHandler.InvalidAdharNumber;
import com.bankease.ExceptionHandler.InvalidAmount;
import com.bankease.ExceptionHandler.InvalidEmail;
import com.bankease.ExceptionHandler.InvalidMobileNumber;
import com.bankease.ExceptionHandler.InvalidName;
import com.bankease.ExceptionHandler.InvalidPassword;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IdNotFoundExcep.class)
    public ResponseEntity<?> IdNotFoundExcep(IdNotFoundExcep e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(InvalidAccNumber.class)
    public ResponseEntity<?> InvalidAccNumber(InvalidAccNumber e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
    @ExceptionHandler(InvalidAdharNumber.class)
    public ResponseEntity<?> ValidateAdharNumber(InvalidAdharNumber e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(InvalidAmount.class)
    public ResponseEntity<?> ValidateAmount(InvalidAmount e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
    @ExceptionHandler(InvalidEmail.class)
    public ResponseEntity<?> ValidateEmail(InvalidEmail e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }
    @ExceptionHandler(InvalidMobileNumber.class)
    public ResponseEntity<?> ValidateMobileNumber(InvalidMobileNumber e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
    @ExceptionHandler(InvalidName.class)
    public ResponseEntity<?> ValidateName(InvalidName e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
    @ExceptionHandler(InvalidPassword.class)
    public ResponseEntity<?> ValidatePassword(InvalidPassword e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}

