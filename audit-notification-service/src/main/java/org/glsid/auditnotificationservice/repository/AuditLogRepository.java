package org.glsid.auditnotificationservice.repository;

import org.glsid.auditnotificationservice.entities.AuditLog;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link AuditLog} persistence.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    List<AuditLog> findByEventType(AuditEventType eventType);

    List<AuditLog> findByEntityId(String entityId);
}
