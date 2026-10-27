package org.glsid.accountservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.glsid.accountservice.enums.OperationType;

import java.time.LocalDateTime;

/**
 * Represents an individual ledger transaction associated with a BankAccount.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime operationDate;

    private double amount;

    @Enumerated(EnumType.STRING)
    private OperationType type;

    @ManyToOne
    @JoinColumn(name = "bank_account_id")
    private BankAccount bankAccount;

    private String description;
}
