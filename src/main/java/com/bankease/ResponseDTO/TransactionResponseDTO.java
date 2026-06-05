package com.bankease.ResponseDTO;

import java.time.LocalDateTime;

import com.bankease.Domain.TransactionType;
import com.bankease.Model.Transaction;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionResponseDTO {
    private String id;
    private Long accountNumber;
    private TransactionType type;
    private Double amount;
    private LocalDateTime timestamp;

    public static TransactionResponseDTO from(Transaction transaction) {
        return TransactionResponseDTO.builder()
                .id(transaction.getId())
                .accountNumber(transaction.getAccountNumber())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}

