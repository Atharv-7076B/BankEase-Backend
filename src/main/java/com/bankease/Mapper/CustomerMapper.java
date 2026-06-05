package com.bankease.Mapper;

import com.bankease.Model.Customer;
import com.bankease.ResponseDTO.CustomerResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponseDTO toResponse(Customer customer) {
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .accountNumber(customer.getAccountNumber())
                .name(customer.getName())
                .email(customer.getEmail())
                .contactNumber(customer.getContactNumber())
                .adharNumber(customer.getAdharNumber())
                .address(customer.getAddress())
                .balance(customer.getBalance())
                .accountType(customer.getAccountType())
                .createdAt(customer.getCreatedAt())
                .createdById(customer.getCreatedBy() != null ? customer.getCreatedBy().getId() : null)
                .createdByName(customer.getCreatedBy() != null ? customer.getCreatedBy().getName() : null)
                .createdByEmail(customer.getCreatedBy() != null ? customer.getCreatedBy().getEmail() : null)
                .build();
    }
}

