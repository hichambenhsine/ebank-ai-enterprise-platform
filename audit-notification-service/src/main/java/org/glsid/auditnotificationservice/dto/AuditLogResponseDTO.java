package org.glsid.auditnotificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.glsid.auditnotificationservice.enums.AuditEventType;

import java.time.LocalDateTime;

/**
 * Response payload describing an audit log entry.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponseDTO {

    private String id;

    private AuditEventType eventType;

    private String entityId;

    private String details;

    private LocalDateTime timestamp;
}
