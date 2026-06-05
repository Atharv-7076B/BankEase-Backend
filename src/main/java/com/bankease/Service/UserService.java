package com.bankease.Service;

import com.bankease.RequestDTO.UserDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;

public interface UserService {
    EmployeeResponseDTO createUser(UserDTO userDTO);
//    User updateUser(UserDTO userDto,Integer userId);
//    void deleteUser(Integer userId);
}

