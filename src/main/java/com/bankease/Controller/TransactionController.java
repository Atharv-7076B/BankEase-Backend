package com.bankease.Controller;

import com.bankease.Domain.TransactionType;
import com.bankease.Model.User;
import com.bankease.Repository.UserRepository;
import com.bankease.ResponseDTO.TransactionResponseDTO;
import com.bankease.Service.TransactionService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;

@RestController
@RequestMapping("/transactions")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;
        private final UserRepository userRepository;

    @GetMapping("/{accountNumber}")
    public ResponseEntity<Page<TransactionResponseDTO>> getTransactions(
            @PathVariable Long accountNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) TransactionType transactionType,
            @PageableDefault(size = 10, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
                validateOwnedAccount(accountNumber);
        Page<TransactionResponseDTO> transactions = transactionService.getTransactions(
                accountNumber,
                startDate,
                endDate,
                transactionType,
                pageable
        );
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{accountNumber}/statement")
    public ResponseEntity<byte[]> downloadStatement(
            @PathVariable Long accountNumber,
            @RequestParam @Min(1) @Max(12) int month,
            @RequestParam @Min(2000) @Max(2100) int year
    ) {
                validateOwnedAccount(accountNumber);
        byte[] pdfBytes = transactionService.generateMonthlyStatementPdf(accountNumber, month, year);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("bankease-statement-" + accountNumber + "-" + year + "-" + month + ".pdf")
                .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }

        private void validateOwnedAccount(Long accountNumber) {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication == null || authentication.getName() == null) {
                        throw new IllegalArgumentException("Authenticated user not found");
                }

                User user = userRepository.findByEmailIgnoreCase(authentication.getName())
                                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

                if (user.getAccountNumber() == null || !user.getAccountNumber().equals(accountNumber)) {
                        throw new IllegalArgumentException("You can only access your own account");
                }
        }
}

