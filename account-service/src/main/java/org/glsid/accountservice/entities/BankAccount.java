package org.glsid.accountservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.glsid.accountservice.enums.AccountStatus;
import org.glsid.accountservice.enums.AccountType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a Bank Account Aggregate Root within the account-service domain.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount {

    @Id
    private String id;

    private double balance;

    private LocalDateTime createdAt;

    private String currency;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Enumerated(EnumType.STRING)
    private AccountType type;

    /**
     * Remote domain reference pointing to the Customer aggregate in customer-service.
     */
    private Long customerId;

    @OneToMany(mappedBy = "bankAccount", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AccountOperation> operations;
}