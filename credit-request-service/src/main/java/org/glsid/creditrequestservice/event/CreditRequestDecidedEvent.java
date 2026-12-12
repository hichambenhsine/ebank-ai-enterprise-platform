package org.glsid.creditrequestservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.creditrequestservice.enums.CreditStatus;

import java.time.LocalDateTime;

/**
 * Domain event published when an advisor approves or rejects a credit request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequestDecidedEvent {

    private String id;

    private Long customerId;

    private Double amount;

    private CreditStatus status;

    private String rejectionReason;

    private LocalDateTime decidedAt;
}
