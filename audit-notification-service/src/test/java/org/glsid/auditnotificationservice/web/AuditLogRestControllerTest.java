package org.glsid.auditnotificationservice.web;

import org.glsid.auditnotificationservice.dto.AuditLogResponseDTO;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.service.AuditLogService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuditLogRestController.class)
class AuditLogRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuditLogService auditLogService;

    @Test
    @DisplayName("GET /api/audit-logs - Should return 200 OK with an array of audit logs")
    void getAllAuditLogs_ShouldReturnList() throws Exception {
        // Given
        AuditLogResponseDTO auditLog = AuditLogResponseDTO.builder()
                .id("LOG-100")
                .eventType(AuditEventType.CREDIT_REQUEST_CREATED)
                .entityId("REQ-100")
                .details("Credit request submitted for amount: 10000.0")
                .timestamp(LocalDateTime.now())
                .build();

        given(auditLogService.getAllAuditLogs()).willReturn(List.of(auditLog));

        // When & Then
        mockMvc.perform(get("/api/audit-logs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value("LOG-100"))
                .andExpect(jsonPath("$[0].eventType").value("CREDIT_REQUEST_CREATED"))
                .andExpect(jsonPath("$[0].entityId").value("REQ-100"));
    }

    @Test
    @DisplayName("GET /api/audit-logs/entity/REQ-100 - Should return 200 OK with matching audit logs")
    void getAuditLogsByEntityId_ShouldReturnList() throws Exception {
        // Given
        AuditLogResponseDTO auditLog = AuditLogResponseDTO.builder()
                .id("LOG-100")
                .eventType(AuditEventType.CREDIT_REQUEST_APPROVED)
                .entityId("REQ-100")
                .details("Credit request status updated to: APPROVED")
                .timestamp(LocalDateTime.now())
                .build();

        given(auditLogService.getAuditLogsByEntityId("REQ-100")).willReturn(List.of(auditLog));

        // When & Then
        mockMvc.perform(get("/api/audit-logs/entity/REQ-100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].entityId").value("REQ-100"))
                .andExpect(jsonPath("$[0].eventType").value("CREDIT_REQUEST_APPROVED"));
    }
}
