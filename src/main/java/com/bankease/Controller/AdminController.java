package com.bankease.Controller;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Domain.TransactionType;
import com.bankease.Domain.UserStatus;
import com.bankease.Model.AccountTypeConfig;
import com.bankease.Model.Customer;
import com.bankease.Repository.CustomerRepository;
import com.bankease.Repository.TransactionRepository;
import com.bankease.Repository.UserRepository;
import com.bankease.RequestDTO.CreateEmployeeRequestDTO;
import com.bankease.ResponseDTO.AlertDTO;
import com.bankease.ResponseDTO.EmployeeActivityDTO;
import com.bankease.ResponseDTO.EmployeeDashboardSummaryDTO;
import com.bankease.ResponseDTO.EmployeeResponseDTO;
import com.bankease.ResponseDTO.MonthlyAmountDTO;
import com.bankease.ResponseDTO.RecentTransactionDTO;
import com.bankease.ResponseDTO.SystemHealthDTO;
import com.bankease.ResponseDTO.TopCustomerDTO;
import com.bankease.ResponseDTO.TransactionTrendDTO;
import com.bankease.Service.AdminService;
import com.bankease.Service.EmployeeDashboardService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final EmployeeDashboardService employeeDashboardService;

    @GetMapping("/all-employees")
    ResponseEntity<List<EmployeeResponseDTO>> getAllUsers(){
        return ResponseEntity.ok().body(adminService.getUsers());
    }

    @GetMapping("/employees")
    ResponseEntity<List<EmployeeResponseDTO>> getEmployees() {
        return ResponseEntity.ok().body(adminService.getUsers());
    }

    @PostMapping("/create-employee")
    ResponseEntity<EmployeeResponseDTO> createEmployee(@Valid @RequestBody CreateEmployeeRequestDTO request) {
        return ResponseEntity.ok(adminService.createEmployee(request));
    }

    @PatchMapping("/employees/{id}/status/{status}")
    ResponseEntity<EmployeeResponseDTO> updateEmployeeStatus(@PathVariable Integer id, @PathVariable UserStatus status) {
        return ResponseEntity.ok(adminService.updateEmployeeStatus(id, status));
    }

    @PatchMapping("/employees/{id}/role/{role}")
    ResponseEntity<EmployeeResponseDTO> updateEmployeeRole(@PathVariable Integer id, @PathVariable Role role) {
        return ResponseEntity.ok(adminService.updateEmployeeRole(id, role));
    }

    @DeleteMapping("/delete/{id}")
    ResponseEntity<?> deleteUser(@PathVariable Integer id){
        adminService.deleteUser(id);
        return ResponseEntity.ok().body("Employee deactivated");
    }

    @GetMapping("/account-config/{acctype}")
    ResponseEntity<AccountTypeConfig> getAccountTypeConfig(@PathVariable AccType acctype){
        return ResponseEntity.ok().body(adminService.getAccountTypeConfig(acctype));
    }

    @PutMapping("/update-minbal/{acctype}/{amount}")
    ResponseEntity<?> updateMinBalanceByType(@PathVariable AccType acctype, @PathVariable Double amount){
        adminService.updateMinBalanceByType(acctype,amount);
        return ResponseEntity.ok().body("Updated Min Balance");
    }

    @PutMapping("/update-withdrawlmt/{acctype}/{amount}")
    ResponseEntity<?> updateWithdrawLimitByType(@PathVariable AccType acctype, @PathVariable Double amount){
        adminService.updateWithDrawLimitByType(acctype,amount);
        return ResponseEntity.ok().body("Updated Withdrawal Limit");
    }

    @GetMapping("/total-users")
    ResponseEntity<Map<String, Long>> getTotalUsers() {
        return ResponseEntity.ok(Map.of("total", userRepository.count()));
    }

    @GetMapping("/total-accounts")
    ResponseEntity<Map<String, Long>> getTotalAccounts() {
        return ResponseEntity.ok(Map.of("total", customerRepository.count()));
    }

    @GetMapping("/total-transactions")
    ResponseEntity<Map<String, Long>> getTotalTransactions(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "monthly") String period) {
        String normalized = period == null ? "monthly" : period.trim().toLowerCase();
        long total;
        if ("monthly".equals(normalized)) {
            total = transactionRepository.getTransactionsGroupedByMonth().stream()
                    .map(item -> (Long) item[1])
                    .reduce(0L, Long::sum);
        } else {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime from = now.minusDays(7);
            total = transactionRepository.countByTimestampRange(from, now);
        }
        return ResponseEntity.ok(Map.of("total", total));
    }

    @GetMapping("/total-deposits")
    ResponseEntity<Map<String, Double>> getTotalDeposits(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "monthly") String period) {
        String normalized = period == null ? "monthly" : period.trim().toLowerCase();
        double total;
        if ("monthly".equals(normalized)) {
            total = transactionRepository.getAmountGroupedByMonthForTypes(List.of(TransactionType.DEPOSIT, TransactionType.CREDIT)).stream()
                    .map(item -> (Double) item[1])
                    .reduce(0d, Double::sum);
        } else {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime from = now.minusDays(7);
            total = transactionRepository.sumAmountByTypesAndTimestampRange(
                    List.of(TransactionType.DEPOSIT, TransactionType.CREDIT),
                    from,
                    now);
        }
        return ResponseEntity.ok(Map.of("total", total));
    }

    @GetMapping("/accounts-by-type")
    ResponseEntity<Map<String, Long>> getAccountsByType() {
        List<Customer> customers = customerRepository.findAll();
        long saving = customers.stream().filter(c -> c.getAccountType() == AccType.SAVING_ACCOUNT).count();
        long current = customers.stream().filter(c -> c.getAccountType() == AccType.CURRENT_ACCOUNT).count();
        Map<String, Long> payload = new LinkedHashMap<>();
        payload.put("SAVING_ACCOUNT", saving);
        payload.put("CURRENT_ACCOUNT", current);
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/employee-dashboard-summary")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    ResponseEntity<EmployeeDashboardSummaryDTO> getEmployeeDashboardSummary() {
        return ResponseEntity.ok(employeeDashboardService.getTodaySummary());
    }

    @GetMapping("/transactions-over-time")
    ResponseEntity<List<TransactionTrendDTO>> getTransactionsOverTime() {
        List<TransactionTrendDTO> payload = transactionRepository.getTransactionsGroupedByMonth().stream()
                .map(item -> TransactionTrendDTO.builder()
                        .month((String) item[0])
                        .count((Long) item[1])
                        .build())
                .toList();

        return ResponseEntity.ok(payload);
    }

    @GetMapping("/deposit-growth")
    ResponseEntity<List<MonthlyAmountDTO>> getDepositGrowth() {
        List<MonthlyAmountDTO> payload = transactionRepository
                .getAmountGroupedByMonthForTypes(List.of(TransactionType.DEPOSIT, TransactionType.CREDIT)).stream()
                .map(item -> MonthlyAmountDTO.builder()
                        .month((String) item[0])
                        .amount((Double) item[1])
                        .build())
                .toList();

        return ResponseEntity.ok(payload);
    }

    @GetMapping("/top-customers")
    ResponseEntity<List<TopCustomerDTO>> getTopCustomers() {
        List<TopCustomerDTO> payload = customerRepository.findTop5ByOrderByBalanceDesc().stream()
                .map(customer -> TopCustomerDTO.builder()
                        .accountNumber(customer.getAccountNumber())
                        .name(customer.getName())
                        .balance(customer.getBalance())
                        .build())
                .toList();
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/recent-transactions")
    ResponseEntity<List<RecentTransactionDTO>> getRecentTransactions() {
        List<RecentTransactionDTO> payload = transactionRepository
            .findRecentByTypesOrderByCreatedAtDescSequenceDesc(
                List.of(TransactionType.DEPOSIT, TransactionType.WITHDRAW),
                PageRequest.of(0, 10))
                .stream()
                .map(tx -> RecentTransactionDTO.builder()
                        .accountNumber(tx.getAccountNumber())
                        .type(tx.getType())
                        .amount(tx.getAmount())
                    .timestamp(tx.getCreatedAt())
                    .sequence(tx.getSequence())
                        .build())
                .toList();
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/system-health")
    ResponseEntity<SystemHealthDTO> getSystemHealth() {
        long activeUsers = userRepository.countByStatus(UserStatus.ACTIVE);
        long activeSessions = activeUsers;
        return ResponseEntity.ok(SystemHealthDTO.builder()
                .activeUsers(activeUsers)
                .activeSessions(activeSessions)
                .serverStatus("UP")
                .build());
    }

    @GetMapping("/employee-activity")
    ResponseEntity<List<EmployeeActivityDTO>> getEmployeeActivity() {
        List<EmployeeActivityDTO> payload = customerRepository.getCreatedAccountsByEmployee().stream()
                .map(row -> EmployeeActivityDTO.builder()
                        .employeeId((Integer) row[0])
                        .employeeName((String) row[1])
                        .createdAccounts((Long) row[2])
                        .updatedRecords(0L)
                        .build())
                .sorted(Comparator.comparing(EmployeeActivityDTO::getCreatedAccounts).reversed())
                .toList();

        return ResponseEntity.ok(payload);
    }

    @GetMapping("/alerts")
    ResponseEntity<List<AlertDTO>> getAlerts() {
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        List<AlertDTO> payload = transactionRepository.findAlertTransactions(
                        since,
                        TransactionType.WITHDRAW,
                    100000d)
                .stream()
                .limit(10)
                .map(tx -> AlertDTO.builder()
                        .type(tx.getType().name())
                        .severity("HIGH")
                        .message("High withdrawal detected")
                        .accountNumber(tx.getAccountNumber())
                        .amount(tx.getAmount())
                        .timestamp(tx.getTimestamp())
                        .build())
                .toList();

        return ResponseEntity.ok(payload);
    }
}

