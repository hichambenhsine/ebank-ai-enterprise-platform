package org.glsid.auditnotificationservice.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Audit Logs", description = "Endpoints for auditing domain events and trail lookup")
public class AuditLogRestController {

    private final AuditLogService auditLogService;

    @GetMapping
    @Operation(summary = "Get all audit logs", description = "Auditor pathway: Retrieves all historical domain audit trail records")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved audit logs")
    public ResponseEntity<List<AuditLogResponseDTO>> getAllAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAllAuditLogs());
    }

    @GetMapping("/entity/{entityId}")
    @Operation(summary = "Get audit logs by entity ID", description = "Retrieves all audit trail records associated with a specific entity ID (e.g., credit request UUID)")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved audit logs for entity")
    public ResponseEntity<List<AuditLogResponseDTO>> getAuditLogsByEntityId(
            @PathVariable("entityId") String entityId) {
        return ResponseEntity.ok(auditLogService.getAuditLogsByEntityId(entityId));
    }
}
