package com.bankease.Service.Impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bankease.Domain.Role;
import com.bankease.Domain.UserStatus;
import com.bankease.ExceptionHandler.InvalidEmail;
import com.bankease.Mapper.EmployeeMapper;
import com.bankease.Model.User;
import com.bankease.Repository.UserRepository;
import com.bankease.RequestDTO.UserDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import com.bankease.Service.UserService;

import lombok.Builder;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Builder
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;

    @Override
    public EmployeeResponseDTO createUser(UserDTO userDTO) {
        String normalizedEmail = userDTO.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new InvalidEmail("Email already registered");
        }

        User user = new User();
        user.setName(userDTO.getName().trim());
        user.setRole(Role.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(normalizedEmail);
        return employeeMapper.toResponse(userRepository.save(user));
    }


//    @Override
//    public User updateUser(UserDTO userDto,Integer userId){
//        User user = userRepository.findById(userId).orElseThrow(
//                ()-> new IdNotFoundExcep("Id doesn't exists")
//        );
//        user.setName(userDto.getName());
//        user.setPassword(userDto.getPassword());
//        user.setEmail(userDto.getEmail());
//        return userRepository.save(user);
//
//    }
//    @Override
//    public void deleteUser(Integer userId) {
//        User existingUser = userRepository.findById(userId).orElseThrow(
//                ()-> new IdNotFoundExcep("User Not Found")
//        );
//        userRepository.delete(existingUser);
//    }
}

