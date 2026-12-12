package org.glsid.creditrequestservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.creditrequestservice.enums.CreditStatus;

import java.time.LocalDateTime;

/**
 * Domain event published when a new credit request is created.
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

    private CreditStatus status;

    private LocalDateTime createdAt;
}
