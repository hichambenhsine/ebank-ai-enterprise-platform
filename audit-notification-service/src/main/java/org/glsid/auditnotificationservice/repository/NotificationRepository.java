package org.glsid.auditnotificationservice.repository;

import org.glsid.auditnotificationservice.entities.Notification;
import org.glsid.auditnotificationservice.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Notification} persistence.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    List<Notification> findByRecipient(String recipient);

    List<Notification> findByStatus(NotificationStatus status);
}
