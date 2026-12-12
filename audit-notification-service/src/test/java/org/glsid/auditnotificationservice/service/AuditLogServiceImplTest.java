package org.glsid.auditnotificationservice.service;

import org.glsid.auditnotificationservice.dto.AuditLogResponseDTO;
import org.glsid.auditnotificationservice.entities.AuditLog;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.mapper.AuditNotificationMapper;
import org.glsid.auditnotificationservice.repository.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private AuditNotificationMapper auditNotificationMapper;

    @InjectMocks
    private AuditLogServiceImpl auditLogService;

    private AuditLog auditLog;
    private AuditLogResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        auditLog = AuditLog.builder()
                .id("LOG-100")
                .eventType(AuditEventType.CREDIT_REQUEST_CREATED)
                .entityId("REQ-100")
                .details("Credit request submitted for amount: 10000.0")
                .timestamp(LocalDateTime.now())
                .build();

        responseDTO = AuditLogResponseDTO.builder()
                .id("LOG-100")
                .eventType(AuditEventType.CREDIT_REQUEST_CREATED)
                .entityId("REQ-100")
                .details("Credit request submitted for amount: 10000.0")
                .timestamp(auditLog.getTimestamp())
                .build();
    }

    @Test
    @DisplayName("Should persist an audit log entry and return the mapped DTO")
    void logEvent_Success() {
        // Given
        given(auditLogRepository.save(any(AuditLog.class))).willReturn(auditLog);
        given(auditNotificationMapper.toAuditLogDTO(auditLog)).willReturn(responseDTO);

        // When
        AuditLogResponseDTO result = auditLogService.logEvent(
                AuditEventType.CREDIT_REQUEST_CREATED,
                "REQ-100",
                "Credit request submitted for amount: 10000.0");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("LOG-100");
        assertThat(result.getEventType()).isEqualTo(AuditEventType.CREDIT_REQUEST_CREATED);
        assertThat(result.getEntityId()).isEqualTo("REQ-100");

        ArgumentCaptor<AuditLog> entityCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(entityCaptor.capture());

        AuditLog savedEntity = entityCaptor.getValue();
        assertThat(savedEntity.getEventType()).isEqualTo(AuditEventType.CREDIT_REQUEST_CREATED);
        assertThat(savedEntity.getEntityId()).isEqualTo("REQ-100");
        assertThat(savedEntity.getDetails()).contains("10000.0");
        assertThat(savedEntity.getTimestamp()).isNotNull();

        verify(auditNotificationMapper).toAuditLogDTO(auditLog);
    }

    @Test
    @DisplayName("Should return the audit logs matching an entity ID")
    void getAuditLogsByEntityId_ShouldReturnList() {
        // Given
        given(auditLogRepository.findByEntityId("REQ-100")).willReturn(List.of(auditLog));
        given(auditNotificationMapper.toAuditLogDTO(auditLog)).willReturn(responseDTO);

        // When
        List<AuditLogResponseDTO> result = auditLogService.getAuditLogsByEntityId("REQ-100");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEntityId()).isEqualTo("REQ-100");

        verify(auditLogRepository).findByEntityId("REQ-100");
        verify(auditNotificationMapper).toAuditLogDTO(auditLog);
    }
}
