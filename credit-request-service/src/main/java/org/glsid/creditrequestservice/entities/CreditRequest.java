package org.glsid.creditrequestservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.glsid.creditrequestservice.enums.CreditStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a credit/loan application submitted by a customer and processed by a bank advisor.
 */
@Entity
@Table(name = "credit_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequest {

    @Id
    private String id;

    private Double amount;

    private Integer durationMonths;

    @Enumerated(EnumType.STRING)
    private CreditStatus status;

    private String rejectionReason;

    private Long customerId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * Assigns a UUID and initializes persistence timestamps before the first insert.
     */
    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }

        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    /**
     * Refreshes the update timestamp before every modification.
     */
    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
