package com.company.notification.repository;

import com.company.notification.entity.NotificationTemplate;
import com.company.notification.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {
    Optional<NotificationTemplate> findByEventTypeAndNotificationType(String eventType, NotificationType notificationType);
}
