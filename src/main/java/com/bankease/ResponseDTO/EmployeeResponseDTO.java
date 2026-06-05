package com.bankease.ResponseDTO;

import java.time.LocalDateTime;

import com.bankease.Domain.Role;
import com.bankease.Domain.UserStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmployeeResponseDTO {
    private Integer id;
    private String name;
    private String email;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

