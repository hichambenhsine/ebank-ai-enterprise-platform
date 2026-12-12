package org.glsid.creditrequestservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.creditrequestservice.enums.CreditStatus;

import java.time.LocalDateTime;

/**
 * Response payload describing a credit request, optionally enriched with customer details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequestResponseDTO {

    private String id;

    private Double amount;

    private Integer durationMonths;

    private CreditStatus status;

    private String rejectionReason;

    private Long customerId;

    private CustomerDTO customer;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
