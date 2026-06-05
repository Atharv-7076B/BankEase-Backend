package com.bankease.ResponseDTO;

import java.time.LocalDateTime;

import com.bankease.Domain.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentTransactionDTO {
    private Long accountNumber;
    private TransactionType type;
    private Double amount;
    private LocalDateTime timestamp;
    private Integer sequence;
}

