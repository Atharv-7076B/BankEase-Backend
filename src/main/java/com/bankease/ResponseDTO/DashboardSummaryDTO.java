package com.bankease.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDTO {
    private Double balance;
    private Double totalDeposits;
    private Double totalWithdrawals;
    private Long totalTransactions;
}

