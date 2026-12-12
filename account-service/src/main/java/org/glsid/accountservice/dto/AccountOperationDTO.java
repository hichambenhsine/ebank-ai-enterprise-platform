package org.glsid.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.accountservice.enums.OperationType;

import java.time.LocalDateTime;

/**
 * Response payload structure for ledger operation records.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountOperationDTO {
    private Long id;
    private LocalDateTime operationDate;
    private double amount;
    private OperationType type;
    private String description;
}