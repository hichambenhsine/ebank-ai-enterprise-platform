package org.glsid.creditrequestservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload used to submit a new credit request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequestRequestDTO {

    private Double amount;

    private Integer durationMonths;

    private Long customerId;
}
