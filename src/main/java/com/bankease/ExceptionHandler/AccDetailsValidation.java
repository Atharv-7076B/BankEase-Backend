package com.bankease.ExceptionHandler;

import com.bankease.ExceptionHandler.*;
import org.springframework.stereotype.Component;

@Component
public class AccDetailsValidation {

    public void validateAccNumber(Long accNumber) {
        if (accNumber == null)
            throw new InvalidAccNumber("Account number is null");

        if (accNumber < 0)
            throw new InvalidAccNumber("Account number must be positive");
    }

    public void validateAccName(String accName) {
        if (accName == null || accName.trim().isEmpty())
            throw new InvalidName("Account name is null or empty");

        if (!accName.matches("^[a-zA-Z ]+$"))
            throw new InvalidName("Invalid Name Format");
    }

    public void validateAdhar(Long adhar) {
        if (adhar == null)
            throw new InvalidAdharNumber("Adhar is null");

        String exiadhar = adhar.toString();

        if (exiadhar.length() != 12)
            throw new InvalidAdharNumber("Adhar must be 12 digits");

        if (!exiadhar.matches("^[0-9]{12}$"))
            throw new InvalidAdharNumber("Adhar must contain only digits");
    }

    public void validateEmail(String email) {
        if (email == null || email.trim().isEmpty())
            throw new InvalidEmail("Email required !!");

        String pattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

        if (!email.matches(pattern))
            throw new InvalidEmail("Invalid Email format !!");
    }

    public void validateAmount(Double amount) {
        if (amount == null)
            throw new InvalidAmount("Amount is null");

        if (amount < 0)
            throw new InvalidAmount("Amount must be positive");
    }

    public void validateMobileNumber(Long mobileNumber) {
        if (mobileNumber == null)
            throw new InvalidMobileNumber("Mobile number is null");

        String mobile = mobileNumber.toString();

        if (!mobile.matches("^[6-9][0-9]{9}$"))
            throw new InvalidMobileNumber("Invalid Mobile Number");
    }
}

