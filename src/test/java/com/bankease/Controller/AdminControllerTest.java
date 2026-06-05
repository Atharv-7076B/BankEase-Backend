package com.bankease.Controller;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.BDDMockito.given;
import org.mockito.Mockito;
import static org.mockito.Mockito.verify;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Domain.UserStatus;
import com.bankease.Repository.CustomerRepository;
import com.bankease.Repository.TransactionRepository;
import com.bankease.Repository.UserRepository;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import com.bankease.Service.AdminService;
import com.bankease.Service.EmployeeDashboardService;

class AdminControllerTest {

    private MockMvc mockMvc;
    private AdminService adminService;
    private UserRepository userRepository;
    private CustomerRepository customerRepository;
    private TransactionRepository transactionRepository;
    private EmployeeDashboardService employeeDashboardService;

    @BeforeEach
    void setUp() {
        adminService = Mockito.mock(AdminService.class);
        userRepository = Mockito.mock(UserRepository.class);
        customerRepository = Mockito.mock(CustomerRepository.class);
        transactionRepository = Mockito.mock(TransactionRepository.class);
        employeeDashboardService = Mockito.mock(EmployeeDashboardService.class);
        mockMvc = MockMvcBuilders
            .standaloneSetup(new AdminController(
                adminService,
                userRepository,
                customerRepository,
                transactionRepository,
                employeeDashboardService))
                .build();
    }

    @Test
    void getAllUsersReturnsUsers() throws Exception {
        EmployeeResponseDTO user = EmployeeResponseDTO.builder()
                .id(1)
            .name("Rahul Sharma")
            .email("rahul@gmail.com")
                .role(Role.EMPLOYEE)
            .status(UserStatus.ACTIVE)
                .build();
        given(adminService.getUsers()).willReturn(List.of(user));

        mockMvc.perform(get("/admin/all-employees"))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Rahul Sharma"))
            .andExpect(jsonPath("$[0].email").value("rahul@gmail.com"));
    }

    @Test
    void deleteUserReturnsConfirmation() throws Exception {
        mockMvc.perform(delete("/admin/delete/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("Employee deactivated"));

        verify(adminService).deleteUser(7);
    }

    @Test
    void updateMinBalanceByTypeReturnsConfirmation() throws Exception {
        mockMvc.perform(put("/admin/update-minbal/SAVING_ACCOUNT/2000")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Updated Min Balance"));

        verify(adminService).updateMinBalanceByType(AccType.SAVING_ACCOUNT, 2000.0);
    }

    @Test
    void updateWithdrawLimitByTypeReturnsConfirmation() throws Exception {
        mockMvc.perform(put("/admin/update-withdrawlmt/SAVING_ACCOUNT/30000")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Updated Withdrawal Limit"));

        verify(adminService).updateWithDrawLimitByType(AccType.SAVING_ACCOUNT, 30000.0);
    }
}

