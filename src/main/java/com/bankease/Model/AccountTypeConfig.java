package com.bankease.Model;

import com.bankease.Domain.AccType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountTypeConfig {
    @Id
    @Enumerated(EnumType.STRING)
    private AccType accType;
    private Double minBalance;
    private Double withDrawLimit;
}

