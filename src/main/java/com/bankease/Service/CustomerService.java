package com.bankease.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bankease.Domain.AccType;
import com.bankease.Domain.TransactionType;
import com.bankease.RequestDTO.CustomerDTO;
import com.bankease.ResponseDTO.CustomerResponseDTO;
import com.bankease.ResponseDTO.DashboardSummaryDTO;

public interface CustomerService {
    CustomerResponseDTO createSavingCustomer(CustomerDTO customerDTO);
    CustomerResponseDTO createCurrentCustomer(CustomerDTO customerDTO);

    CustomerResponseDTO findCustomerById(Long accountNumber);
    CustomerResponseDTO findMyAccount();
    CustomerResponseDTO updateCustomer(CustomerDTO customerDTO, Long accountNumber);
    void deleteCustomer(Long accountNumber);
    List<CustomerResponseDTO> findAllCustomers();
    Page<CustomerResponseDTO> searchCustomers(String query, AccType accountType, Pageable pageable);
    List<CustomerResponseDTO> getAllSavingAccounts();
    List<CustomerResponseDTO> getAllCurrentAccounts();
    CustomerResponseDTO withdraw(Long accountNumber, Double amount);
    CustomerResponseDTO deposit(Long accountNumber, Double amount);
    CustomerResponseDTO transferMoney(Long fromAccountNumber, Long toAccountNumber, Double amount);
    DashboardSummaryDTO getDashboardSummary(Long accountNumber);

    void setTransaction(Long acccountno, Double amount, TransactionType transactionType);

}

