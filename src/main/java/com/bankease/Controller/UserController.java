package com.bankease.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bankease.RequestDTO.UserDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import com.bankease.Service.Impl.UserServiceImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequestMapping("/users")
@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImpl userService;

    @PostMapping("/create")
    ResponseEntity<EmployeeResponseDTO>  createUser(@Valid @RequestBody UserDTO userDTO) {
        EmployeeResponseDTO user = userService.createUser(userDTO);
        return ResponseEntity.ok(user);
    }
//    @PutMapping("/update/{userId}")
//    ResponseEntity<User> updateUser(@RequestBody UserDTO userDTO,@PathVariable Integer userId) {
//        User user = userService.updateUser(userDTO,userId);
//        return ResponseEntity.ok(user);
//    }
//    @DeleteMapping("/deleteUser/{userId}")
//    ResponseEntity<String> deleteUser(@PathVariable Integer userId) {
//        userService.deleteUser(userId);
//        return ResponseEntity.ok("Deleted");
//    }
}

