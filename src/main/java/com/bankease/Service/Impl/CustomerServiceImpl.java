
package com.bankease.Service.Impl;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Domain.TransactionType;
import com.bankease.Domain.UserStatus;
import com.bankease.ExceptionHandler.AccDetailsValidation;
import com.bankease.ExceptionHandler.InvalidAccNumber;
import com.bankease.ExceptionHandler.InvalidAmount;
import com.bankease.Mapper.CustomerMapper;
import com.bankease.Model.AccountTypeConfig;
import com.bankease.Model.Customer;
import com.bankease.Model.Transaction;
import com.bankease.Model.User;
import com.bankease.Repository.AccountTypeConfigRepository;
import com.bankease.Repository.CustomerRepository;
import com.bankease.Repository.TransactionRepository;
import com.bankease.Repository.UserRepository;
import com.bankease.RequestDTO.CustomerDTO;
import com.bankease.ResponseDTO.CustomerResponseDTO;
import com.bankease.ResponseDTO.DashboardSummaryDTO;
import com.bankease.Service.CustomerService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final Integer BANK_CODE = 7076;
    private final SecureRandom random = new SecureRandom();
    private final AccountTypeConfigRepository accountTypeConfigRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CustomerMapper customerMapper;
    private final PasswordEncoder passwordEncoder;

    // ✅ FIX: make it final (constructor injection via Lombok)
    private final AccDetailsValidation accDetailsValidation;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public CustomerResponseDTO createSavingCustomer(CustomerDTO customerDTO) {
        validateCustomerPassword(customerDTO.getPassword());
        validateCustomerUserCanBeCreated(customerDTO.getEmail());

        Customer customer = new Customer();

        accDetailsValidation.validateAccName(customerDTO.getName());
        accDetailsValidation.validateAdhar(customerDTO.getAdharNumber());
        accDetailsValidation.validateEmail(customerDTO.getEmail());
        accDetailsValidation.validateMobileNumber(customerDTO.getContactNumber());

        customer.setAccountNumber(this.generateAccountNumber());
        customer.setName(customerDTO.getName());
        customer.setAdharNumber(customerDTO.getAdharNumber());
        customer.setEmail(customerDTO.getEmail());
        customer.setContactNumber(customerDTO.getContactNumber());
        customer.setBalance(customerDTO.getBalance());
        customer.setAccountType(AccType.SAVING_ACCOUNT);
        customer.setAddress(customerDTO.getAddress());
        customer.setCreatedBy(getCurrentAuthenticatedUser());
        Customer savedCustomer = customerRepository.save(customer);
        createCustomerLoginUser(savedCustomer, customerDTO);
        return customerMapper.toResponse(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerResponseDTO createCurrentCustomer(CustomerDTO customerDTO) {
        validateCustomerPassword(customerDTO.getPassword());
        validateCustomerUserCanBeCreated(customerDTO.getEmail());

        Customer customer = new Customer();

        accDetailsValidation.validateAccName(customerDTO.getName());
        accDetailsValidation.validateAdhar(customerDTO.getAdharNumber());
        accDetailsValidation.validateEmail(customerDTO.getEmail());
        accDetailsValidation.validateMobileNumber(customerDTO.getContactNumber());

        customer.setAccountNumber(this.generateAccountNumber());
        customer.setName(customerDTO.getName());
        customer.setAdharNumber(customerDTO.getAdharNumber());
        customer.setEmail(customerDTO.getEmail());
        customer.setContactNumber(customerDTO.getContactNumber());
        customer.setBalance(customerDTO.getBalance());
        customer.setAccountType(AccType.CURRENT_ACCOUNT);
        customer.setAddress(customerDTO.getAddress());
        customer.setCreatedBy(getCurrentAuthenticatedUser());
        Customer savedCustomer = customerRepository.save(customer);
        createCustomerLoginUser(savedCustomer, customerDTO);
        return customerMapper.toResponse(savedCustomer);
    }

    @Override
    public CustomerResponseDTO findCustomerById(Long accountNumber) {
        return customerMapper.toResponse(findCustomerEntityByAccountNumber(accountNumber));
    }

    @Override
    public CustomerResponseDTO findMyAccount() {
        User user = getCurrentAuthenticatedUser();
        if (user.getRole() != Role.CUSTOMER || user.getAccountNumber() == null) {
            throw new IllegalArgumentException("Customer account not linked");
        }

        Customer customer = findCustomerEntityByAccountNumber(user.getAccountNumber());
        return customerMapper.toResponse(customer);
    }

    private Customer findCustomerEntityByAccountNumber(Long accountNumber) {
        accDetailsValidation.validateAccNumber(accountNumber);

        return customerRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccNumber("Account Number Not found"));
    }

    @Override
    public CustomerResponseDTO updateCustomer(CustomerDTO customerDTO, Long accountNumber) {
        Customer currentCustomer = this.findCustomerEntityByAccountNumber(accountNumber);

        accDetailsValidation.validateAccName(customerDTO.getName());
        accDetailsValidation.validateAdhar(customerDTO.getAdharNumber());
        accDetailsValidation.validateEmail(customerDTO.getEmail());
        accDetailsValidation.validateMobileNumber(customerDTO.getContactNumber());

        currentCustomer.setName(customerDTO.getName());
        currentCustomer.setAdharNumber(customerDTO.getAdharNumber());
        currentCustomer.setEmail(customerDTO.getEmail());
        currentCustomer.setContactNumber(customerDTO.getContactNumber());
        currentCustomer.setAddress(customerDTO.getAddress());

        userRepository.findByAccountNumber(accountNumber).ifPresent(user -> {
            user.setName(customerDTO.getName().trim());
            user.setEmail(customerDTO.getEmail().trim().toLowerCase());
            userRepository.save(user);
        });

        return customerMapper.toResponse(customerRepository.save(currentCustomer));
    }

    @Override
    public void deleteCustomer(Long accountNumber) {
        this.findCustomerEntityByAccountNumber(accountNumber);
        customerRepository.deleteByAccountNumber(accountNumber);
        userRepository.deleteByAccountNumber(accountNumber);
    }

    @Override
    public List<CustomerResponseDTO> findAllCustomers() {
        List<Customer> customers = customerRepository.findAll();

        return customers.stream()
                .map(customerMapper::toResponse).toList();
    }

    @Override
    public Page<CustomerResponseDTO> searchCustomers(String query, AccType accountType, Pageable pageable) {
        String normalizedQuery = query == null ? "" : query.trim();
        Long accountNumberQuery = parseAccountNumberQuery(normalizedQuery);

        return customerRepository.searchCustomers(normalizedQuery, accountNumberQuery, accountType, pageable)
                .map(customerMapper::toResponse);
    }

    private Long parseAccountNumberQuery(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }

        try {
            return Long.valueOf(query);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }


    @Override
    public List<CustomerResponseDTO> getAllSavingAccounts() {
        List<Customer> customers = customerRepository.findAll().stream().filter(cust -> cust.getAccountType()== AccType.SAVING_ACCOUNT).collect(Collectors.toList());
        return customers.stream().map(customerMapper::toResponse).toList();
    }

    @Override
    public List<CustomerResponseDTO> getAllCurrentAccounts() {
        List<Customer> customers = customerRepository.findAll().stream().filter(cust -> cust.getAccountType()==AccType.CURRENT_ACCOUNT).collect(Collectors.toList());
        return customers.stream().map(customerMapper::toResponse).toList();
    }

    @Override
    public CustomerResponseDTO withdraw(Long accountNumber, Double amount) {
        validateCustomerAccountAccess(accountNumber);
        accDetailsValidation.validateAccNumber(accountNumber);
        accDetailsValidation.validateAmount(amount);

        Customer newCustomer = this.findCustomerEntityByAccountNumber(accountNumber);
        if(newCustomer.getBalance() < amount)
            throw new InvalidAmount("Insufficient Balance");
        AccountTypeConfig accountTypeConfig = accountTypeConfigRepository.findById(newCustomer.getAccountType()).get();

        if(amount > accountTypeConfig.getWithDrawLimit())
            throw new InvalidAmount("You cannot withdraw more than $" + amount);

        this.setTransaction(newCustomer.getAccountNumber(),amount,TransactionType.WITHDRAW);
        newCustomer.setBalance(newCustomer.getBalance() - amount);
        return customerMapper.toResponse(customerRepository.save(newCustomer));
    }

    @Override
    public CustomerResponseDTO deposit(Long accountNumber, Double amount) {
        validateCustomerAccountAccess(accountNumber);
        accDetailsValidation.validateAccNumber(accountNumber);
        accDetailsValidation.validateAmount(amount);
        Customer newCustomer = this.findCustomerEntityByAccountNumber(accountNumber);
        if(amount < 0)
            throw new InvalidAmount("Amount can't be negative");
        this.setTransaction(newCustomer.getAccountNumber(),amount,TransactionType.DEPOSIT);
        newCustomer.setBalance(newCustomer.getBalance() + amount);
        return customerMapper.toResponse(customerRepository.save(newCustomer));
    }

    @Transactional
    @Override
    public CustomerResponseDTO transferMoney(Long fromAccountNumber, Long toAccountNumber, Double amount) {
        validateCustomerAccountAccess(fromAccountNumber);
        accDetailsValidation.validateAccNumber(fromAccountNumber);
        accDetailsValidation.validateAccNumber(toAccountNumber);
        accDetailsValidation.validateAmount(amount);

        // Lock both accounts in deterministic order to avoid deadlocks and race conditions.
        Long firstLockAccount = Math.min(fromAccountNumber, toAccountNumber);
        Long secondLockAccount = Math.max(fromAccountNumber, toAccountNumber);

        Customer firstLockedCustomer = customerRepository.findByAccountNumberForUpdate(firstLockAccount)
            .orElseThrow(() -> new InvalidAccNumber("Account Number Not found"));
        Customer secondLockedCustomer = customerRepository.findByAccountNumberForUpdate(secondLockAccount)
            .orElseThrow(() -> new InvalidAccNumber("Account Number Not found"));

        Customer fromCustomer = firstLockAccount.equals(fromAccountNumber) ? firstLockedCustomer : secondLockedCustomer;
        Customer toCustomer = firstLockAccount.equals(toAccountNumber) ? firstLockedCustomer : secondLockedCustomer;

        AccountTypeConfig accountTypeConfig = accountTypeConfigRepository.findById(fromCustomer.getAccountType()).get();
        if (fromCustomer.getBalance() < amount)
            throw new InvalidAmount("Insufficient Balance");
        if (amount > accountTypeConfig.getWithDrawLimit())
            throw new InvalidAmount("You cannot withdraw more than $" + amount);

        LocalDateTime transferTimestamp = LocalDateTime.now();

        // Apply sender debit first, then record withdrawal.
        fromCustomer.setBalance(fromCustomer.getBalance() - amount);
        customerRepository.saveAndFlush(fromCustomer);
        this.setTransaction(fromCustomer.getAccountNumber(), amount, TransactionType.WITHDRAW, transferTimestamp, 1);

        // Apply receiver credit second, then record deposit.
        toCustomer.setBalance(toCustomer.getBalance() + amount);
        customerRepository.saveAndFlush(toCustomer);
        this.setTransaction(toCustomer.getAccountNumber(), amount, TransactionType.DEPOSIT, transferTimestamp, 2);

        return customerMapper.toResponse(toCustomer);
    }

    // generate unique account number
    public Long generateAccountNumber() {
        Long acno;

        do {
            String year = String.valueOf(LocalDate.now().getYear()).substring(2);
            int randomPart = 100000 + random.nextInt(900000);

            String accountNumber = BANK_CODE + year + randomPart;
            acno = Long.parseLong(accountNumber);

        } while (customerRepository.existsByAccountNumber(acno));

        return acno;
    }

    @Override
    public void setTransaction(Long acccountno, Double amount, TransactionType transactionType) {
        this.setTransaction(acccountno, amount, transactionType, LocalDateTime.now(), defaultSequence(transactionType));
    }

    private void setTransaction(Long accountNumber, Double amount, TransactionType transactionType, LocalDateTime createdAt, Integer sequence) {
        Transaction transaction = new Transaction(accountNumber, transactionType, amount);
        transaction.setCreatedAt(createdAt);
        transaction.setSequence(sequence);
        transaction.setTimestamp(createdAt);
        transactionRepository.save(transaction);
    }

    private Integer defaultSequence(TransactionType transactionType) {
        if (transactionType == TransactionType.WITHDRAW) {
            return 1;
        }
        if (transactionType == TransactionType.DEPOSIT) {
            return 2;
        }
        return 0;
    }

    @Override
    public DashboardSummaryDTO getDashboardSummary(Long accountNumber) {
        Customer customer = customerRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccNumber("Account not found"));

        // Get total deposits and withdrawals
        Double totalDeposits = transactionRepository.findByAccountNumber(accountNumber).stream()
                .filter(t -> t.getType() == TransactionType.DEPOSIT)
                .mapToDouble(Transaction::getAmount)
                .sum();

        Double totalWithdrawals = transactionRepository.findByAccountNumber(accountNumber).stream()
                .filter(t -> t.getType() == TransactionType.WITHDRAW)
                .mapToDouble(Transaction::getAmount)
                .sum();

        Long totalTransactions = transactionRepository.findByAccountNumber(accountNumber).stream()
                .count();

        return DashboardSummaryDTO.builder()
                .balance(customer.getBalance())
                .totalDeposits(totalDeposits)
                .totalWithdrawals(totalWithdrawals)
                .totalTransactions(totalTransactions)
                .build();
    }

    private User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("Authenticated user not found");
        }

        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    private void validateCustomerPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer password is required");
        }
    }

    private void createCustomerLoginUser(Customer customer, CustomerDTO customerDTO) {
        String normalizedEmail = customerDTO.getEmail().trim().toLowerCase();
        if (userRepository.existsByAccountNumber(customer.getAccountNumber())) {
            throw new IllegalArgumentException("Account already linked to a user");
        }

        User customerUser = new User();
        customerUser.setName(customerDTO.getName().trim());
        customerUser.setEmail(normalizedEmail);
        customerUser.setPassword(passwordEncoder.encode(customerDTO.getPassword()));
        customerUser.setRole(Role.CUSTOMER);
        customerUser.setStatus(UserStatus.ACTIVE);
        customerUser.setAccountNumber(customer.getAccountNumber());
        userRepository.save(customerUser);
    }

    private void validateCustomerUserCanBeCreated(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email already registered");
        }
    }

    private void validateCustomerAccountAccess(Long accountNumber) {
        User user = getCurrentAuthenticatedUser();

        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Only customers can perform transactions");
        }

        if (user.getAccountNumber() == null || !user.getAccountNumber().equals(accountNumber)) {
            throw new IllegalArgumentException("You can only access your own account");
        }
    }
}

