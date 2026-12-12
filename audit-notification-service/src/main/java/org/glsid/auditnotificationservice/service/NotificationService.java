package org.glsid.auditnotificationservice.service;

import org.glsid.auditnotificationservice.dto.NotificationResponseDTO;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.enums.NotificationStatus;

import java.util.List;

/**
 * Business service defining notification creation, query, and status update operations.
 */
public interface NotificationService {

    NotificationResponseDTO createNotification(String recipient, String message, AuditEventType eventType);

    List<NotificationResponseDTO> getNotificationsByRecipient(String recipient);

    NotificationResponseDTO updateNotificationStatus(String id, NotificationStatus status);
}
