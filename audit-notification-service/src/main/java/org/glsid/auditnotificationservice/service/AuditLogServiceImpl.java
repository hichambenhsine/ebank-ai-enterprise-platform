package org.glsid.auditnotificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.auditnotificationservice.dto.AuditLogResponseDTO;
import org.glsid.auditnotificationservice.entities.AuditLog;
import org.glsid.auditnotificationservice.enums.AuditEventType;
import org.glsid.auditnotificationservice.mapper.AuditNotificationMapper;
import org.glsid.auditnotificationservice.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation recording and querying audit trail entries.
 */
@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditNotificationMapper auditNotificationMapper;

    @Override
    public AuditLogResponseDTO logEvent(AuditEventType eventType, String entityId, String details) {
        AuditLog auditLog = AuditLog.builder()
                .eventType(eventType)
                .entityId(entityId)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        AuditLog savedAuditLog = auditLogRepository.save(auditLog);
        log.info("Recorded audit event: {} for entity ID: {}", eventType, entityId);

        return auditNotificationMapper.toAuditLogDTO(savedAuditLog);
    }

    @Override
    public List<AuditLogResponseDTO> getAllAuditLogs() {
        return auditLogRepository.findAll().stream()
                .map(auditNotificationMapper::toAuditLogDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLogResponseDTO> getAuditLogsByEntityId(String entityId) {
        return auditLogRepository.findByEntityId(entityId).stream()
                .map(auditNotificationMapper::toAuditLogDTO)
                .collect(Collectors.toList());
    }
}
