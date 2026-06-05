package com.bankease.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeActivityDTO {
    private Integer employeeId;
    private String employeeName;
    private Long createdAccounts;
    private Long updatedRecords;
}

