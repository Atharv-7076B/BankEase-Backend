package com.bankease.Service.Impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.bankease.Domain.TransactionType;
import com.bankease.Repository.TransactionRepository;
import com.bankease.ResponseDTO.EmployeeDashboardSummaryDTO;
import com.bankease.Service.EmployeeDashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeDashboardServiceImpl implements EmployeeDashboardService {

    private final TransactionRepository transactionRepository;

    @Override
    public EmployeeDashboardSummaryDTO getTodaySummary() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        Double deposits = transactionRepository.sumAmountByTypesAndTimestampRange(
                List.of(TransactionType.DEPOSIT, TransactionType.CREDIT),
                start,
                end);

        Double withdrawals = transactionRepository.sumAmountByTypesAndTimestampRange(
                List.of(TransactionType.WITHDRAW, TransactionType.DEBIT),
                start,
                end);

        Long count = transactionRepository.countByTimestampRange(start, end);

        return EmployeeDashboardSummaryDTO.builder()
                .depositsToday(deposits == null ? 0d : deposits)
                .withdrawalsToday(withdrawals == null ? 0d : withdrawals)
                .transactionsToday(count == null ? 0L : count)
                .build();
    }
}

