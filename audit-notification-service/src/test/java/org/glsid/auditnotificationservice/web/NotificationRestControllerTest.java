package org.glsid.auditnotificationservice.web;

import org.glsid.auditnotificationservice.dto.NotificationResponseDTO;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.enums.NotificationStatus;
import org.glsid.auditnotificationservice.service.NotificationService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NotificationRestController.class)
class NotificationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    @DisplayName("GET /api/notifications/recipient/Customer-1 - Should return 200 OK with the recipient notifications")
    void getNotificationsByRecipient_ShouldReturnList() throws Exception {
        // Given
        NotificationResponseDTO notification = NotificationResponseDTO.builder()
                .id("NOTIF-100")
                .recipient("Customer-1")
                .message("Your credit request of 10000.0 EUR has been submitted and is PENDING review.")
                .status(NotificationStatus.PENDING)
                .eventType(AuditEventType.CREDIT_REQUEST_CREATED)
                .createdAt(LocalDateTime.now())
                .build();

        given(notificationService.getNotificationsByRecipient("Customer-1"))
                .willReturn(List.of(notification));

        // When & Then
        mockMvc.perform(get("/api/notifications/recipient/Customer-1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value("NOTIF-100"))
                .andExpect(jsonPath("$[0].recipient").value("Customer-1"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    @DisplayName("PUT /api/notifications/NOTIF-100/status?status=SENT - Should return 200 OK with the updated status")
    void updateNotificationStatus_ShouldReturnUpdatedNotification() throws Exception {
        // Given
        NotificationResponseDTO notification = NotificationResponseDTO.builder()
                .id("NOTIF-100")
                .recipient("Customer-1")
                .message("Your credit request has been APPROVED.")
                .status(NotificationStatus.SENT)
                .eventType(AuditEventType.CREDIT_REQUEST_APPROVED)
                .createdAt(LocalDateTime.now())
                .build();

        given(notificationService.updateNotificationStatus("NOTIF-100", NotificationStatus.SENT))
                .willReturn(notification);

        // When & Then
        mockMvc.perform(put("/api/notifications/NOTIF-100/status")
                        .param("status", "SENT")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("NOTIF-100"))
                .andExpect(jsonPath("$.status").value("SENT"));
    }
}
