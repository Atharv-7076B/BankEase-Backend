package com.bankease.Mapper;

import com.bankease.Model.User;
import com.bankease.RequestDTO.CreateEmployeeRequestDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public User toEntity(CreateEmployeeRequestDTO request, String encodedPassword) {
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(encodedPassword);
        user.setRole(request.getRole());
        user.setStatus(request.getStatus());
        return user;
    }

    public EmployeeResponseDTO toResponse(User user) {
        return EmployeeResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}

