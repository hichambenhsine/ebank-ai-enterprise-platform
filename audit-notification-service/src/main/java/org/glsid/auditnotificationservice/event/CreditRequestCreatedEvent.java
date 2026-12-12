package org.glsid.auditnotificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Inbound event describing a newly created credit request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequestCreatedEvent {

    private String id;

    private Long customerId;

    private Double amount;

    private Integer durationMonths;

    private String status;

    private LocalDateTime createdAt;
}
