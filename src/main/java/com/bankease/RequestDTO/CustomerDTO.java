package com.bankease.RequestDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.bankease.Domain.AccType;
import com.bankease.Model.Customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerDTO {
    private Long accNumber;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotNull(message = "Contact number is required")
    @Positive(message = "Contact number must be positive")
    private Long contactNumber;

    @NotNull(message = "Aadhar number is required")
    @Positive(message = "Aadhar number must be positive")
    private Long adharNumber;
    private LocalDate createdDate;

    @NotBlank(message = "Address is required")
    private String address;

    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @PositiveOrZero(message = "Balance must be zero or positive")
    private double balance;
    private AccType accType;

    public static CustomerDTO toDTO(Customer customer){
        LocalDateTime createdAt = customer.getCreatedAt();
        return CustomerDTO.builder()
            .accNumber(customer.getAccountNumber())
                .name(customer.getName())
                .email(customer.getEmail())
                .contactNumber(customer.getContactNumber())
                .adharNumber(customer.getAdharNumber())
            .createdDate(createdAt != null ? createdAt.toLocalDate() : null)
                .address(customer.getAddress())
                .balance(customer.getBalance())
            .accType(customer.getAccountType())
                .build();
    }
}

