package org.glsid.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing remote customer details fetched from customer-service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String identityNumber;
    private String phoneNumber;
    private String customerType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
