package com.bankease.Service;

import com.bankease.Domain.TransactionType;
import com.bankease.ResponseDTO.TransactionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TransactionService {
    Page<TransactionResponseDTO> getTransactions(
            Long accountNumber,
            LocalDate startDate,
            LocalDate endDate,
            TransactionType transactionType,
            Pageable pageable
    );

    byte[] generateMonthlyStatementPdf(Long accountNumber, int month, int year);
}

