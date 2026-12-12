package org.glsid.auditnotificationservice.web;

import lombok.RequiredArgsConstructor;
import org.glsid.auditnotificationservice.dto.AuditLogResponseDTO;
import org.glsid.auditnotificationservice.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing auditor-facing audit trail query endpoints.
 */
@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AuditLogRestController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<List<AuditLogResponseDTO>> getAllAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAllAuditLogs());
    }

    @GetMapping("/entity/{entityId}")
    public ResponseEntity<List<AuditLogResponseDTO>> getAuditLogsByEntityId(
            @PathVariable("entityId") String entityId) {
        return ResponseEntity.ok(auditLogService.getAuditLogsByEntityId(entityId));
    }
}
