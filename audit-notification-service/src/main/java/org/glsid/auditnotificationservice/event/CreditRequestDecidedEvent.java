package org.glsid.auditnotificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Inbound event describing an advisor decision on a credit request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequestDecidedEvent {

    private String id;

    private Long customerId;

    private Double amount;

    private String status;

    private String rejectionReason;

    private LocalDateTime decidedAt;
}
