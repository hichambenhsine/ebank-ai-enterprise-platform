package org.glsid.auditnotificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.enums.NotificationStatus;

import java.time.LocalDateTime;

/**
 * Response payload describing a customer notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponseDTO {

    private String id;

    private String recipient;

    private String message;

    private NotificationStatus status;

    private AuditEventType eventType;

    private LocalDateTime createdAt;
}
