package com.bankease.Config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Domain.UserStatus;
import com.bankease.Model.AccountTypeConfig;
import com.bankease.Model.Customer;
import com.bankease.Model.User;
import com.bankease.Repository.AccountTypeConfigRepository;
import com.bankease.Repository.CustomerRepository;
import com.bankease.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SampleDataSeeder {

    private final CustomerRepository customerRepository;
    private final AccountTypeConfigRepository accountTypeConfigRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedSampleData() {
        return args -> {
            Map<String, User> employeeByEmail = seedEmployees();
            seedAdminUser();
            seedAccountConfig(AccType.SAVING_ACCOUNT, 1000.0, 20000.0);
            seedAccountConfig(AccType.CURRENT_ACCOUNT, 0.0, 500000.0);

            List<SeedCustomer> customers = List.of(
                    new SeedCustomer(739182640512L, "Rohan Mehta", "rohan@gmail.com", 9876543210L, 123456789012L, "Mumbai", 5000.0, AccType.SAVING_ACCOUNT, "rahul@bankease.com", "rohan.user@gmail.com", "Rohan@1234"),
                    new SeedCustomer(845920173654L, "Anjali Desai", "anjali@gmail.com", 9876543211L, 123456789013L, "Pune", 8000.0, AccType.CURRENT_ACCOUNT, "priya@bankease.com", "anjali.user@gmail.com", "Anjali@1234"),
                    new SeedCustomer(912345678234L, "Karan Shah", "karan@gmail.com", 9876543212L, 123456789014L, "Delhi", 12000.0, AccType.SAVING_ACCOUNT, "amit@bankease.com", "karan.user@gmail.com", "Karan@1234"),
                    new SeedCustomer(678901234567L, "Neha Kapoor", "neha@gmail.com", 9876543213L, 123456789015L, "Bangalore", 15000.0, AccType.CURRENT_ACCOUNT, "rahul@bankease.com", "neha.user@gmail.com", "Neha@1234"),
                    new SeedCustomer(556789012345L, "Arjun Nair", "arjun@gmail.com", 9876543214L, 123456789016L, "Chennai", 20000.0, AccType.SAVING_ACCOUNT, "priya@bankease.com", "arjun.user@gmail.com", "Arjun@1234"),
                    new SeedCustomer(801234567890L, "Meera Joshi", "meera@gmail.com", 9876543215L, 123456789017L, "Hyderabad", 7000.0, AccType.CURRENT_ACCOUNT, "amit@bankease.com", "meera.user@gmail.com", "Meera@1234"),
                    new SeedCustomer(934567812345L, "Dev Patel", "dev@gmail.com", 9876543216L, 123456789018L, "Ahmedabad", 9500.0, AccType.SAVING_ACCOUNT, "sneha@bankease.com", "dev.user@gmail.com", "Dev@1234"),
                    new SeedCustomer(712345678901L, "Pooja Singh", "pooja@gmail.com", 9876543217L, 123456789019L, "Kolkata", 11000.0, AccType.CURRENT_ACCOUNT, "vikram@bankease.com", "pooja.user@gmail.com", "Pooja@1234"),
                    new SeedCustomer(667890123456L, "Yash Gupta", "yash@gmail.com", 9876543218L, 123456789020L, "Jaipur", 6000.0, AccType.SAVING_ACCOUNT, "rahul@bankease.com", "yash.user@gmail.com", "Yash@1234"),
                    new SeedCustomer(889012345678L, "Simran Kaur", "simran@gmail.com", 9876543219L, 123456789021L, "Chandigarh", 13000.0, AccType.CURRENT_ACCOUNT, "priya@bankease.com", "simran.user@gmail.com", "Simran@1234")
            );

            for (SeedCustomer customer : customers) {
                User createdBy = employeeByEmail.get(normalize(customer.createdByEmployeeEmail()));
                if (createdBy == null) {
                    throw new IllegalStateException("Seed employee missing: " + customer.createdByEmployeeEmail());
                }

                seedCustomer(customer, createdBy);
                seedCustomerUser(customer.accountNumber(), customer.name(), customer.loginEmail(), customer.loginPassword());
            }
        };
    }

    private Map<String, User> seedEmployees() {
        List<SeedEmployee> employees = List.of(
                new SeedEmployee("Rahul Sharma", "rahul@bankease.com", "Rahul@1234"),
                new SeedEmployee("Priya Patel", "priya@bankease.com", "Priya@1234"),
                new SeedEmployee("Amit Verma", "amit@bankease.com", "Amit@1234"),
                new SeedEmployee("Sneha Iyer", "sneha@bankease.com", "Sneha@1234"),
                new SeedEmployee("Vikram Singh", "vikram@bankease.com", "Vikram@1234")
        );

        Map<String, User> employeeByEmail = new LinkedHashMap<>();
        for (SeedEmployee employee : employees) {
            User user = userRepository.findByEmailIgnoreCase(employee.email())
                    .orElseGet(User::new);
            user.setName(employee.name());
            user.setEmail(normalize(employee.email()));
            user.setPassword(passwordEncoder.encode(employee.rawPassword()));
            user.setRole(Role.EMPLOYEE);
            user.setStatus(UserStatus.ACTIVE);
            user.setAccountNumber(null);
            user = userRepository.save(user);
            employeeByEmail.put(normalize(user.getEmail()), user);
        }

        return employeeByEmail;
    }

    private void seedAdminUser() {
        if (userRepository.existsByEmailIgnoreCase("admin@bankease.local")) {
            return;
        }

        User user = new User();
        user.setName("System Admin");
        user.setEmail("admin@bankease.local");
        user.setPassword(passwordEncoder.encode("Admin@1234"));
        user.setRole(Role.ADMIN);
        user.setStatus(UserStatus.ACTIVE);
        user.setAccountNumber(null);
        userRepository.save(user);
    }

    private void seedAccountConfig(AccType accType, Double minBalance, Double withdrawLimit) {
        AccountTypeConfig config = accountTypeConfigRepository.findById(accType)
                .orElseGet(AccountTypeConfig::new);
        config.setAccType(accType);
        config.setMinBalance(minBalance);
        config.setWithDrawLimit(withdrawLimit);
        accountTypeConfigRepository.save(config);
    }

    private void seedCustomer(SeedCustomer seedCustomer, User createdBy) {
        Customer customer = customerRepository.findByAccountNumber(seedCustomer.accountNumber()).orElseGet(Customer::new);
        customer.setAccountNumber(seedCustomer.accountNumber());
        customer.setName(seedCustomer.name());
        customer.setEmail(normalize(seedCustomer.customerEmail()));
        customer.setContactNumber(seedCustomer.contactNumber());
        customer.setAdharNumber(seedCustomer.adharNumber());
        customer.setAddress(seedCustomer.address());
        customer.setBalance(seedCustomer.balance());
        customer.setAccountType(seedCustomer.accountType());
        customer.setCreatedBy(createdBy);
        customerRepository.save(customer);
    }

    private void seedCustomerUser(Long accountNumber, String name, String email, String password) {
        String normalizedEmail = normalize(email);
        Optional<User> byAccount = userRepository.findByAccountNumber(accountNumber);
        Optional<User> byEmail = userRepository.findByEmailIgnoreCase(normalizedEmail);

        if (byAccount.isPresent() && byEmail.isPresent() && !byAccount.get().getId().equals(byEmail.get().getId())) {
            userRepository.deleteById(byAccount.get().getId());
            byAccount = Optional.empty();
        }

        User customerUser;
        if (byEmail.isPresent()) {
            customerUser = byEmail.get();
        } else if (byAccount.isPresent()) {
            customerUser = byAccount.get();
        } else {
            customerUser = new User();
        }
        customerUser.setName(name);
        customerUser.setEmail(normalizedEmail);
        customerUser.setPassword(passwordEncoder.encode(password));
        customerUser.setRole(Role.CUSTOMER);
        customerUser.setStatus(UserStatus.ACTIVE);
        customerUser.setAccountNumber(accountNumber);
        userRepository.save(customerUser);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private record SeedEmployee(String name, String email, String rawPassword) {
    }

    private record SeedCustomer(
            Long accountNumber,
            String name,
            String customerEmail,
            Long contactNumber,
            Long adharNumber,
            String address,
            Double balance,
            AccType accountType,
            String createdByEmployeeEmail,
            String loginEmail,
            String loginPassword
    ) {
    }
}

