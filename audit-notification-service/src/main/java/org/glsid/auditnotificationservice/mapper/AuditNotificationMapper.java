package org.glsid.auditnotificationservice.mapper;

import org.glsid.auditnotificationservice.dto.AuditLogResponseDTO;
import org.glsid.auditnotificationservice.dto.NotificationResponseDTO;
import org.glsid.auditnotificationservice.entities.AuditLog;
import org.glsid.auditnotificationservice.entities.Notification;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper between audit/notification entities and their response DTOs.
 */
@Mapper(componentModel = "spring")
public interface AuditNotificationMapper {

    /**
     * Maps an {@link AuditLog} entity to its response representation.
     *
     * @param auditLog The entity to convert.
     * @return Corresponding response DTO.
     */
    AuditLogResponseDTO toAuditLogDTO(AuditLog auditLog);

    /**
     * Maps a {@link Notification} entity to its response representation.
     *
     * @param notification The entity to convert.
     * @return Corresponding response DTO.
     */
    NotificationResponseDTO toNotificationDTO(Notification notification);
}
