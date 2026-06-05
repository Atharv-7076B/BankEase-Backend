package com.bankease.Service;

import java.util.List;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Domain.UserStatus;
import com.bankease.Model.AccountTypeConfig;
import com.bankease.RequestDTO.CreateEmployeeRequestDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;

public interface AdminService {
    List<EmployeeResponseDTO> getUsers();
    EmployeeResponseDTO createEmployee(CreateEmployeeRequestDTO request);
    EmployeeResponseDTO updateEmployeeStatus(Integer id, UserStatus status);
    EmployeeResponseDTO updateEmployeeRole(Integer id, Role role);
    void deleteUser(Integer id);
    AccountTypeConfig getAccountTypeConfig(AccType accType);
    void updateMinBalanceByType(AccType accType,Double amount);
    void updateWithDrawLimitByType(AccType accType,Double amount);
}

