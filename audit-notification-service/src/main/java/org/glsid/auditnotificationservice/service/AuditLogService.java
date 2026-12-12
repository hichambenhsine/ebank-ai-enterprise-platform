package org.glsid.auditnotificationservice.service;

import org.glsid.auditnotificationservice.dto.AuditLogResponseDTO;
import org.glsid.auditnotificationservice.enums.AuditEventType;

import java.util.List;

/**
 * Business service defining audit trail recording and query operations.
 */
public interface AuditLogService {

    AuditLogResponseDTO logEvent(AuditEventType eventType, String entityId, String details);

    List<AuditLogResponseDTO> getAllAuditLogs();

    List<AuditLogResponseDTO> getAuditLogsByEntityId(String entityId);
}
