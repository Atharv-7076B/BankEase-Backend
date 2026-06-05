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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.bankease.Domain.AccType;
import com.bankease.RequestDTO.CustomerDTO;
import com.bankease.ResponseDTO.CustomerResponseDTO;
import com.bankease.Service.CustomerService;

class CustomerControllerTest {

        private MockMvc mockMvc;
        private CustomerService customerService;

        @BeforeEach
        void setUp() {
                customerService = Mockito.mock(CustomerService.class);
                mockMvc = MockMvcBuilders.standaloneSetup(new CustomerController(customerService)).build();
        }

    @Test
    void createSavingCustomerReturnsCustomer() throws Exception {
        CustomerDTO request = CustomerDTO.builder()
                .name("Amit Patil")
                .email("amit@gmail.com")
                .contactNumber(9876543210L)
                .adharNumber(123456789012L)
                .address("Pune")
                .balance(5000.0)
                .build();
        CustomerResponseDTO response = customerResponse(1001L, "Amit Patil", AccType.SAVING_ACCOUNT, 5000.0);
        given(customerService.createSavingCustomer(request)).willReturn(response);

        mockMvc.perform(post("/customers/create/saving")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Amit Patil\",\"email\":\"amit@gmail.com\",\"contactNumber\":9876543210,\"adharNumber\":123456789012,\"address\":\"Pune\",\"balance\":5000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(1001))
                .andExpect(jsonPath("$.accountType").value("SAVING_ACCOUNT"));
    }

    @Test
    void createCurrentCustomerReturnsCustomer() throws Exception {
        CustomerDTO request = CustomerDTO.builder()
                .name("Sneha Joshi")
                .email("sneha@gmail.com")
                                .contactNumber(9123456780L)
                .adharNumber(987654321098L)
                .address("Mumbai")
                .balance(20000.0)
                .build();
        CustomerResponseDTO response = customerResponse(1002L, "Sneha Joshi", AccType.CURRENT_ACCOUNT, 20000.0);
        given(customerService.createCurrentCustomer(request)).willReturn(response);

        mockMvc.perform(post("/customers/create/current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sneha Joshi\",\"email\":\"sneha@gmail.com\",\"contactNumber\":9123456780,\"adharNumber\":987654321098,\"address\":\"Mumbai\",\"balance\":20000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(1002))
                .andExpect(jsonPath("$.accountType").value("CURRENT_ACCOUNT"));
    }

    @Test
    void findByCustomerIdReturnsCustomer() throws Exception {
        given(customerService.findCustomerById(1L))
                .willReturn(customerResponse(1L, "Amit Patil", AccType.SAVING_ACCOUNT, 5000.0));

        mockMvc.perform(get("/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Amit Patil"));
    }

    @Test
    void updateCustomerReturnsUpdatedCustomer() throws Exception {
        CustomerDTO request = CustomerDTO.builder()
                .name("Amit Updated")
                .email("amit_new@gmail.com")
                .contactNumber(9876543210L)
                .adharNumber(123456789012L)
                .address("Pune Updated")
                .balance(7000.0)
                .build();
        given(customerService.updateCustomer(request, 1001L))
                .willReturn(customerResponse(1001L, "Amit Updated", AccType.SAVING_ACCOUNT, 7000.0));

        mockMvc.perform(put("/customers/update/1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Amit Updated\",\"email\":\"amit_new@gmail.com\",\"contactNumber\":9876543210,\"adharNumber\":123456789012,\"address\":\"Pune Updated\",\"balance\":7000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Amit Updated"));
    }

    @Test
    void deleteCustomerReturnsMessage() throws Exception {
        mockMvc.perform(delete("/customers/delete/1001"))
                .andExpect(status().isOk())
                .andExpect(content().string("Customer deleted successfully"));

        verify(customerService).deleteCustomer(1001L);
    }

    @Test
    void findAllCustomersReturnsList() throws Exception {
        given(customerService.findAllCustomers())
                .willReturn(List.of(customerResponse(1001L, "Amit Patil", AccType.SAVING_ACCOUNT, 5000.0)));

        mockMvc.perform(get("/customers/all-customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Amit Patil"));
    }

    @Test
    void findAllSavingCustomersReturnsList() throws Exception {
        given(customerService.getAllSavingAccounts())
                .willReturn(List.of(customerResponse(1001L, "Amit Patil", AccType.SAVING_ACCOUNT, 5000.0)));

        mockMvc.perform(get("/customers/all-saving"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Amit Patil"));
    }

    @Test
    void findAllCurrentCustomersReturnsList() throws Exception {
        given(customerService.getAllCurrentAccounts())
                .willReturn(List.of(customerResponse(1002L, "Sneha Joshi", AccType.CURRENT_ACCOUNT, 20000.0)));

        mockMvc.perform(get("/customers/all-current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Sneha Joshi"));
    }

    @Test
    void withdrawMoneyReturnsUpdatedDto() throws Exception {
        given(customerService.withdraw(1001L, 1000.0))
                .willReturn(customerResponse(1001L, "Amit Patil", AccType.SAVING_ACCOUNT, 4000.0));

        mockMvc.perform(post("/customers/withdraw/1001/1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(4000.0));
    }

    @Test
    void depositMoneyReturnsUpdatedDto() throws Exception {
        given(customerService.deposit(1001L, 2000.0))
                .willReturn(customerResponse(1001L, "Amit Patil", AccType.SAVING_ACCOUNT, 7000.0));

        mockMvc.perform(post("/customers/deposit/1001/2000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(7000.0));
    }

    @Test
    void transferMoneyReturnsUpdatedDto() throws Exception {
        given(customerService.transferMoney(1001L, 1002L, 500.0))
                .willReturn(customerResponse(1001L, "Amit Patil", AccType.SAVING_ACCOUNT, 4500.0));

        mockMvc.perform(post("/customers/transfer-money/1001/1002/500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(4500.0));
    }

        private static CustomerResponseDTO customerResponse(Long accountNumber, String name, AccType accountType, Double balance) {
                return CustomerResponseDTO.builder()
                                .accountNumber(accountNumber)
                .name(name)
                .email(name.toLowerCase() + "@example.com")
                                .contactNumber(name.startsWith("Sneha") ? 9123456780L : 9876543210L)
                .adharNumber(123456789012L)
                                .address(name.startsWith("Sneha") ? "Mumbai" : "Pune")
                .balance(balance)
                                .accountType(accountType)
                .build();
    }
}

