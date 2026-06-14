package com.company.notification.kafka.consumer;

import com.company.notification.config.KafkaTopicConfig;
import com.company.notification.dto.NotificationEvent;
import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationStatus;
import com.company.notification.factory.NotificationSenderFactory;
import com.company.notification.kafka.producer.NotificationProducer;
import com.company.notification.repository.NotificationRepository;
import com.company.notification.strategy.NotificationSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private static final int MAX_RETRIES = 3;

    private final NotificationRepository notificationRepository;
    private final NotificationSenderFactory notificationSenderFactory;
    private final NotificationProducer notificationProducer;

    @KafkaListener(topics = {
            KafkaTopicConfig.TOPIC_NOTIFICATION_CREATED,
            KafkaTopicConfig.TOPIC_NOTIFICATION_RETRY
    }, groupId = "notification-group")

    @Transactional
    public void consumeNotificationEvent(NotificationEvent event) {
        log.info("Consumed event: {}", event);

        Optional<Notification> notificationOpt = notificationRepository.findByEventId(event.getEventId());

        if (notificationOpt.isEmpty()) {
            log.warn("Notification not found for event_id: {}", event.getEventId());
            return;
        }

        Notification notification = notificationOpt.get();

        if (notification.getStatus() == NotificationStatus.SENT || notification.getStatus() == NotificationStatus.FAILED) {
            log.info("Notification {} already processed with status: {}", notification.getEventId(), notification.getStatus());
            return;
        }

        try {
            notification.setStatus(NotificationStatus.PROCESSING);
            notificationRepository.save(notification);

            NotificationSender sender = notificationSenderFactory.getSender(notification.getNotificationType());
            boolean success = sender.send(notification);

            if (success) {
                notification.setStatus(NotificationStatus.SENT);
                notificationRepository.save(notification);
                log.info("Notification {} sent successfully", notification.getEventId());
            } else {
                handleFailure(notification, event);
            }

        } catch (Exception e) {
            log.error("Error processing notification: {}", event.getEventId(), e);
            handleFailure(notification, event);
        }
    }

    private void handleFailure(Notification notification, NotificationEvent event) {
        int retryCount = notification.getRetryCount() + 1;
        notification.setRetryCount(retryCount);

        if (retryCount <= MAX_RETRIES) {
            log.warn("Retrying notification {}. Attempt {}/{}", notification.getEventId(), retryCount, MAX_RETRIES);
            notificationRepository.save(notification);
            notificationProducer.publishNotificationEvent(KafkaTopicConfig.TOPIC_NOTIFICATION_RETRY, event);
        } else {
            log.error("Max retries reached for notification {}. Moving to dead letter queue.", notification.getEventId());
            notification.setStatus(NotificationStatus.FAILED);
            notificationRepository.save(notification);
            notificationProducer.publishNotificationEvent(KafkaTopicConfig.TOPIC_NOTIFICATION_DEAD_LETTER, event);
        }
    }
}
