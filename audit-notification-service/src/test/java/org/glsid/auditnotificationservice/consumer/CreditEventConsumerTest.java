package org.glsid.auditnotificationservice.consumer;

import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.event.CreditRequestCreatedEvent;
import org.glsid.auditnotificationservice.event.CreditRequestDecidedEvent;
import org.glsid.auditnotificationservice.service.AuditLogService;
import org.glsid.auditnotificationservice.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CreditEventConsumerTest {

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CreditEventConsumer creditEventConsumer;

    @Test
    @DisplayName("Should record an audit entry and a notification when a credit request is created")
    void handleCreditRequestCreated_ShouldTriggerAuditAndNotification() {
        // Given
        CreditRequestCreatedEvent event = CreditRequestCreatedEvent.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        creditEventConsumer.handleCreditRequestCreated(event);

        // Then
        verify(auditLogService).logEvent(
                eq(AuditEventType.CREDIT_REQUEST_CREATED),
                eq("REQ-100"),
                anyString());

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificationService).createNotification(
                eq("Customer-1"),
                messageCaptor.capture(),
                eq(AuditEventType.CREDIT_REQUEST_CREATED));

        assertThat(messageCaptor.getValue()).contains("10000.0").contains("PENDING");
    }

    @Test
    @DisplayName("Should record an approved audit entry and notification when a credit request is approved")
    void handleCreditRequestDecided_Approved_ShouldTriggerApprovedAuditAndNotification() {
        // Given
        CreditRequestDecidedEvent event = CreditRequestDecidedEvent.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .status("APPROVED")
                .decidedAt(LocalDateTime.now())
                .build();

        // When
        creditEventConsumer.handleCreditRequestDecided(event);

        // Then
        verify(auditLogService).logEvent(
                eq(AuditEventType.CREDIT_REQUEST_APPROVED),
                eq("REQ-100"),
                anyString());

        verify(notificationService).createNotification(
                eq("Customer-1"),
                anyString(),
                eq(AuditEventType.CREDIT_REQUEST_APPROVED));
    }

    @Test
    @DisplayName("Should record a rejected audit entry with its reason when a credit request is rejected")
    void handleCreditRequestDecided_Rejected_ShouldTriggerRejectedAuditAndNotification() {
        // Given
        CreditRequestDecidedEvent event = CreditRequestDecidedEvent.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .status("REJECTED")
                .rejectionReason("Insufficient income")
                .decidedAt(LocalDateTime.now())
                .build();

        // When
        creditEventConsumer.handleCreditRequestDecided(event);

        // Then
        ArgumentCaptor<String> detailsCaptor = ArgumentCaptor.forClass(String.class);
        verify(auditLogService).logEvent(
                eq(AuditEventType.CREDIT_REQUEST_REJECTED),
                eq("REQ-100"),
                detailsCaptor.capture());

        assertThat(detailsCaptor.getValue())
                .contains("REJECTED")
                .contains("Insufficient income");

        verify(notificationService).createNotification(
                eq("Customer-1"),
                anyString(),
                eq(AuditEventType.CREDIT_REQUEST_REJECTED));
    }
}
