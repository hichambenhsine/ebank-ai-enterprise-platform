package org.glsid.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.accountservice.enums.AccountStatus;
import org.glsid.accountservice.enums.AccountType;

import java.time.LocalDateTime;

/**
 * Response payload structure containing full bank account details along with remote customer metadata.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccountResponseDTO {
    private String id;
    private double balance;
    private LocalDateTime createdAt;
    private String currency;
    private AccountStatus status;
    private AccountType type;
    private Long customerId;
    private CustomerDTO customer;
}
