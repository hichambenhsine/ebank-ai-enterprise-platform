package org.glsid.auditnotificationservice.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.event.CreditRequestCreatedEvent;
import org.glsid.auditnotificationservice.event.CreditRequestDecidedEvent;
import org.glsid.auditnotificationservice.service.AuditLogService;
import org.glsid.auditnotificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes credit request domain events and turns them into audit logs and customer notifications.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CreditEventConsumer {

    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    /**
     * Handles newly created credit requests.
     *
     * @param event The inbound created event.
     */
    @KafkaListener(topics = "credit-request-created-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void handleCreditRequestCreated(CreditRequestCreatedEvent event) {
        log.info("Received credit request created event with ID: {}", event.getId());

        auditLogService.logEvent(
                AuditEventType.CREDIT_REQUEST_CREATED,
                event.getId(),
                "Credit request submitted for amount: " + event.getAmount());

        notificationService.createNotification(
                "Customer-" + event.getCustomerId(),
                "Your credit request of " + event.getAmount() + " EUR has been submitted and is PENDING review.",
                AuditEventType.CREDIT_REQUEST_CREATED);
    }

    /**
     * Handles advisor decisions on credit requests.
     *
     * @param event The inbound decided event.
     */
    @KafkaListener(topics = "credit-request-decided-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void handleCreditRequestDecided(CreditRequestDecidedEvent event) {
        log.info("Received credit request decided event with ID: {} and status: {}",
                event.getId(), event.getStatus());

        AuditEventType eventType = "APPROVED".equals(event.getStatus())
                ? AuditEventType.CREDIT_REQUEST_APPROVED
                : AuditEventType.CREDIT_REQUEST_REJECTED;

        auditLogService.logEvent(
                eventType,
                event.getId(),
                "Credit request status updated to: " + event.getStatus()
                        + (event.getRejectionReason() != null ? " Reason: " + event.getRejectionReason() : ""));

        notificationService.createNotification(
                "Customer-" + event.getCustomerId(),
                "Your credit request has been " + event.getStatus() + ".",
                eventType);
    }
}
