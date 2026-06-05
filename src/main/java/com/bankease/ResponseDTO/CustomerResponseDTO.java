package com.bankease.ResponseDTO;

import java.time.LocalDateTime;

import com.bankease.Domain.AccType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerResponseDTO {
    private Long id;
    private Long accountNumber;
    private String name;
    private String email;
    private Long contactNumber;
    private Long adharNumber;
    private String address;
    private Double balance;
    private AccType accountType;
    private LocalDateTime createdAt;
    private Integer createdById;
    private String createdByName;
    private String createdByEmail;
}

