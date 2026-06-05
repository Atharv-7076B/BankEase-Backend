package com.bankease.Controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.BDDMockito.given;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.bankease.Domain.Role;
import com.bankease.RequestDTO.UserDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import com.bankease.Service.Impl.UserServiceImpl;

class UserControllerTest {

    private MockMvc mockMvc;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserServiceImpl.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService)).build();
    }

    @Test
    void createUserReturnsCreatedUser() throws Exception {
        UserDTO request = new UserDTO("Rahul Sharma", "rahul@gmail.com", "Test@1234");
        EmployeeResponseDTO user = EmployeeResponseDTO.builder()
                .id(1)
            .name("Rahul Sharma")
            .email("rahul@gmail.com")
                .role(Role.EMPLOYEE)
                .build();
        given(userService.createUser(request)).willReturn(user);

        mockMvc.perform(post("/users/create")
                .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Rahul Sharma\",\"email\":\"rahul@gmail.com\",\"password\":\"Test@1234\"}"))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Rahul Sharma"))
            .andExpect(jsonPath("$.email").value("rahul@gmail.com"));
    }

}

