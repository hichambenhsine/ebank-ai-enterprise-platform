package org.glsid.auditnotificationservice.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.glsid.auditnotificationservice.dto.NotificationResponseDTO;
import org.glsid.auditnotificationservice.enums.NotificationStatus;
import org.glsid.auditnotificationservice.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing customer notification query and status update endpoints.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin("*")
@Tag(name = "Notifications", description = "Endpoints for customer notifications and delivery status tracking")
public class NotificationRestController {

    private final NotificationService notificationService;

    @GetMapping("/recipient/{recipient}")
    @Operation(summary = "Get notifications by recipient", description = "Retrieves notification records sent to a specific recipient")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved recipient notifications")
    public ResponseEntity<List<NotificationResponseDTO>> getNotificationsByRecipient(
            @PathVariable("recipient") String recipient) {
        return ResponseEntity.ok(notificationService.getNotificationsByRecipient(recipient));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update notification status", description = "Updates delivery status (e.g., SENT, FAILED) for a specific notification ID")
    @ApiResponse(responseCode = "200", description = "Notification status updated successfully")
    public ResponseEntity<NotificationResponseDTO> updateNotificationStatus(
            @PathVariable("id") String id,
            @RequestParam("status") NotificationStatus status) {
        return ResponseEntity.ok(notificationService.updateNotificationStatus(id, status));
    }
}
