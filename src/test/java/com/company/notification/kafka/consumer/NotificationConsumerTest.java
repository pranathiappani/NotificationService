package com.company.notification.kafka.consumer;

import com.company.notification.config.KafkaTopicConfig;
import com.company.notification.dto.NotificationEvent;
import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationStatus;
import com.company.notification.entity.NotificationType;
import com.company.notification.factory.NotificationSenderFactory;
import com.company.notification.kafka.producer.NotificationProducer;
import com.company.notification.repository.NotificationRepository;
import com.company.notification.strategy.NotificationSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationSenderFactory notificationSenderFactory;

    @Mock
    private NotificationProducer notificationProducer;

    @Mock
    private NotificationSender notificationSender;

    @InjectMocks
    private NotificationConsumer notificationConsumer;

    @Test
    void consumeNotificationEvent_Success_ShouldUpdateStatusToSent() {
        // Arrange
        String eventId = UUID.randomUUID().toString();
        NotificationEvent event = new NotificationEvent(eventId);
        Notification notification = Notification.builder()
                .eventId(eventId)
                .notificationType(NotificationType.EMAIL)
                .status(NotificationStatus.PENDING)
                .retryCount(0)
                .build();

        when(notificationRepository.findByEventId(eventId)).thenReturn(Optional.of(notification));
        when(notificationSenderFactory.getSender(NotificationType.EMAIL)).thenReturn(notificationSender);
        when(notificationSender.send(notification)).thenReturn(true);

        // Act
        notificationConsumer.consumeNotificationEvent(event);

        // Assert
        verify(notificationRepository, times(2)).save(notification);
        assertEquals(NotificationStatus.SENT, notification.getStatus());
        verifyNoInteractions(notificationProducer);
    }

    @Test
    void consumeNotificationEvent_Failure_ShouldRetryAndPublishToRetryTopic() {
        // Arrange
        String eventId = UUID.randomUUID().toString();
        NotificationEvent event = new NotificationEvent(eventId);
        Notification notification = Notification.builder()
                .eventId(eventId)
                .notificationType(NotificationType.EMAIL)
                .status(NotificationStatus.PENDING)
                .retryCount(0)
                .build();

        when(notificationRepository.findByEventId(eventId)).thenReturn(Optional.of(notification));
        when(notificationSenderFactory.getSender(NotificationType.EMAIL)).thenReturn(notificationSender);
        when(notificationSender.send(notification)).thenReturn(false);

        // Act
        notificationConsumer.consumeNotificationEvent(event);

        // Assert
        verify(notificationRepository, times(2)).save(notification);
        assertEquals(1, notification.getRetryCount());
        verify(notificationProducer).publishNotificationEvent(KafkaTopicConfig.TOPIC_NOTIFICATION_RETRY, event);
    }
}
