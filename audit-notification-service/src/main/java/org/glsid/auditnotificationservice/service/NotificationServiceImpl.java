package org.glsid.auditnotificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.auditnotificationservice.dto.NotificationResponseDTO;
import org.glsid.auditnotificationservice.entities.Notification;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.enums.NotificationStatus;
import org.glsid.auditnotificationservice.exception.NotificationNotFoundException;
import org.glsid.auditnotificationservice.mapper.AuditNotificationMapper;
import org.glsid.auditnotificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation managing customer notification lifecycles.
 */
@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuditNotificationMapper auditNotificationMapper;

    @Override
    public NotificationResponseDTO createNotification(String recipient, String message, AuditEventType eventType) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .message(message)
                .status(NotificationStatus.PENDING)
                .eventType(eventType)
                .build();

        Notification savedNotification = notificationRepository.save(notification);
        log.info("Created notification with ID: {} for recipient: {}", savedNotification.getId(), recipient);

        return auditNotificationMapper.toNotificationDTO(savedNotification);
    }

    @Override
    public List<NotificationResponseDTO> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findByRecipient(recipient).stream()
                .map(auditNotificationMapper::toNotificationDTO)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponseDTO updateNotificationStatus(String id, NotificationStatus status) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found with ID: " + id));

        notification.setStatus(status);

        Notification savedNotification = notificationRepository.save(notification);
        log.info("Updated notification with ID: {} to status: {}", savedNotification.getId(), status);

        return auditNotificationMapper.toNotificationDTO(savedNotification);
    }
}
