package com.bankease.Controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bankease.Domain.AccType;
import com.bankease.RequestDTO.CustomerDTO;
import com.bankease.ResponseDTO.CustomerResponseDTO;
import com.bankease.ResponseDTO.DashboardSummaryDTO;
import com.bankease.Service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/customers")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @PostMapping("/create/saving")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<CustomerResponseDTO> createSavingCustomer(@Valid @RequestBody CustomerDTO customerDTO){
        return ResponseEntity.ok().body(customerService.createSavingCustomer(customerDTO));
    }

    @PostMapping("/create/current")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<CustomerResponseDTO> createCurrentCustomer(@Valid @RequestBody CustomerDTO customerDTO){
        return ResponseEntity.ok().body(customerService.createCurrentCustomer(customerDTO));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    ResponseEntity<CustomerResponseDTO> findMyCustomer(){
        return ResponseEntity.ok().body(customerService.findMyAccount());
    }

    @GetMapping("/dashboard-summary")
    @PreAuthorize("hasRole('CUSTOMER')")
    ResponseEntity<DashboardSummaryDTO> getDashboardSummary(){
        CustomerResponseDTO customer = customerService.findMyAccount();
        return ResponseEntity.ok().body(customerService.getDashboardSummary(customer.getAccountNumber()));
    }

    @GetMapping("/{customerId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<CustomerResponseDTO> findByCustomerId(@PathVariable Long customerId){
        return ResponseEntity.ok().body(customerService.findCustomerById(customerId));
    }

    @PutMapping("/update/{accNumber}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<CustomerResponseDTO> updateCustomer(@Valid @RequestBody CustomerDTO customerDTO, @PathVariable Long accNumber){
        return ResponseEntity.ok().body(customerService.updateCustomer(customerDTO, accNumber));
    }

    @DeleteMapping("/delete/{accNumber}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<?> deleteCustomer(@PathVariable Long accNumber){
        customerService.deleteCustomer(accNumber);
        return ResponseEntity.ok("Customer deleted successfully");
    }

    @GetMapping("/all-customers")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<List<CustomerResponseDTO>> findAllCustomers(){
        return ResponseEntity.ok().body(customerService.findAllCustomers());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<Page<CustomerResponseDTO>> searchCustomers(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(required = false) AccType accountType,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(customerService.searchCustomers(query, accountType, pageable));
    }

    @GetMapping("/all-saving")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<List<CustomerResponseDTO>> findAllSavingCustomers(){
        return ResponseEntity.ok().body(customerService.getAllSavingAccounts());
    }

    @GetMapping("/all-current")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<List<CustomerResponseDTO>> findAllCurrentCustomers(){
        return ResponseEntity.ok().body(customerService.getAllCurrentAccounts());
    }

    @PostMapping("/withdraw/{accountNo}/{amount}")
    @PreAuthorize("hasRole('CUSTOMER')")
    ResponseEntity<CustomerResponseDTO> withdrawMoney(@PathVariable Long accountNo, @PathVariable Double amount){
        return ResponseEntity.ok().body(customerService.withdraw(accountNo, amount));
    }

    @PostMapping("/deposit/{accountNo}/{amount}")
    @PreAuthorize("hasRole('CUSTOMER')")
    ResponseEntity<CustomerResponseDTO> depositeMoney(@PathVariable Long accountNo, @PathVariable Double amount){
        return ResponseEntity.ok().body(customerService.deposit(accountNo, amount));
    }

    @PostMapping("/transfer-money/{fromacc}/{toacc}/{amount}")
    @PreAuthorize("hasRole('CUSTOMER')")
    ResponseEntity<CustomerResponseDTO> transferMoney(@PathVariable Long fromacc, @PathVariable Long toacc, @PathVariable Double amount){
        return ResponseEntity.ok().body(customerService.transferMoney(fromacc, toacc, amount));
    }


}

