package com.bankease.Service.Impl;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Domain.UserStatus;
import com.bankease.ExceptionHandler.IdNotFoundExcep;
import com.bankease.ExceptionHandler.InvalidEmail;
import com.bankease.Mapper.EmployeeMapper;
import com.bankease.Model.AccountTypeConfig;
import com.bankease.Model.User;
import com.bankease.Repository.AccountTypeConfigRepository;
import com.bankease.Repository.UserRepository;
import com.bankease.RequestDTO.CreateEmployeeRequestDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import com.bankease.Service.AdminService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepository userRepository;
    private final AccountTypeConfigRepository accountTypeConfigRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;

    @Override
    public List<EmployeeResponseDTO> getUsers() {
        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponseDTO createEmployee(CreateEmployeeRequestDTO request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new InvalidEmail("Email already registered");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = employeeMapper.toEntity(request, encodedPassword);
        user.setEmail(normalizedEmail);

        User created = userRepository.save(user);
        return employeeMapper.toResponse(created);
    }

    @Override
    public EmployeeResponseDTO updateEmployeeStatus(Integer id, UserStatus status) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new IdNotFoundExcep("User not found")
        );

        user.setStatus(status);
        return employeeMapper.toResponse(userRepository.save(user));
    }

    @Override
    public EmployeeResponseDTO updateEmployeeRole(Integer id, Role role) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new IdNotFoundExcep("User not found")
        );

        user.setRole(role);
        return employeeMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(Integer id) {
        User currUser = userRepository.findById(id).orElseThrow(
                () -> new IdNotFoundExcep("User not found")
        );
        currUser.setStatus(UserStatus.INACTIVE);
        userRepository.save(currUser);
    }

    @Override
    public AccountTypeConfig getAccountTypeConfig(AccType accType) {
        return accountTypeConfigRepository.findById(accType).orElseThrow(
                () -> new IdNotFoundExcep("Account Type not found")
        );
    }

    @Override
    public void updateMinBalanceByType(AccType accType, Double amount) {
        AccountTypeConfig accountTypeConfig = accountTypeConfigRepository.findById(accType).orElseThrow(
                () -> new IdNotFoundExcep("Account Type not found")
        );
        accountTypeConfig.setMinBalance(amount);
        accountTypeConfigRepository.save(accountTypeConfig);
    }

    @Override
    public void updateWithDrawLimitByType(AccType accType, Double amount) {
        AccountTypeConfig accountTypeConfig = accountTypeConfigRepository.findById(accType).orElseThrow(
                () -> new IdNotFoundExcep("Account Type not found")
        );
        accountTypeConfig.setWithDrawLimit(amount);
        accountTypeConfigRepository.save(accountTypeConfig);
    }
}

