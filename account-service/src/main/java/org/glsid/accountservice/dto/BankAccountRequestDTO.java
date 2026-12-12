package org.glsid.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.accountservice.enums.AccountType;

/**
 * Request payload structure for creating a new bank account.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccountRequestDTO {
    private double initialBalance;
    private String currency;
    private AccountType type;
    private Long customerId;
}
