package com.bankease.Model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.bankease.Domain.TransactionType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {

    @Id
    @Column(name = "transition_id")
    private String id;

    private Long accountNumber;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private Double amount;

    private LocalDateTime createdAt;

    private Integer sequence;

    private LocalDateTime timestamp;

    @PrePersist
    public void prePersist() {
        if (this.id == null || this.id.isBlank()) {
            this.id = "TXN-" + UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.sequence == null) {
            this.sequence = 0;
        }
        if (this.timestamp == null) {
            this.timestamp = this.createdAt;
        }
    }

    public Transaction(Long accountNumber, TransactionType type, Double amount) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
    }
}

