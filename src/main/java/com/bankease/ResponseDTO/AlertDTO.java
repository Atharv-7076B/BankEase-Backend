package com.bankease.ResponseDTO;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertDTO {
    private String type;
    private String severity;
    private String message;
    private Long accountNumber;
    private Double amount;
    private LocalDateTime timestamp;
}

