package com.company.notification.service;

import com.company.notification.config.KafkaTopicConfig;
import com.company.notification.dto.CreateNotificationRequest;
import com.company.notification.dto.NotificationEvent;
import com.company.notification.dto.NotificationResponse;
import com.company.notification.dto.RecipientDto;
import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationStatus;
import com.company.notification.entity.NotificationTemplate;
import com.company.notification.entity.NotificationType;
import com.company.notification.exception.ResourceNotFoundException;
import com.company.notification.kafka.producer.NotificationProducer;
import com.company.notification.repository.NotificationRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationProducer notificationProducer;
    private final TemplateService templateService;
    private final MeterRegistry meterRegistry;

    public List<NotificationResponse> processNotificationRequest(CreateNotificationRequest request) {
        log.info("Processing fan-out notification request for user: {}, event: {}", request.getUserId(), request.getEventType());
        List<NotificationResponse> responses = new ArrayList<>();

        for (NotificationType channel : request.getChannels()) {
            String recipientStr = getRecipientForChannel(request.getRecipient(), channel);
            if (recipientStr == null || recipientStr.trim().isEmpty()) {
                log.warn("Skipping channel {} because recipient is missing", channel);
                continue;
            }

            try {
                NotificationTemplate template = templateService.getTemplate(request.getEventType(), channel);
                String renderedSubject = templateService.render(template.getSubjectTemplate(), request.getTemplateData());
                String renderedBody = templateService.render(template.getBodyTemplate(), request.getTemplateData());

                Notification notification = Notification.builder()
                        .eventId(UUID.randomUUID().toString())
                        .userId(request.getUserId())
                        .notificationType(channel)
                        .recipient(recipientStr)
                        .subject(renderedSubject)
                        .message(renderedBody)
                        .status(NotificationStatus.PENDING)
                        .build();

                notification = notificationRepository.save(notification);

                NotificationEvent event = NotificationEvent.builder()
                        .eventId(notification.getEventId())
                        .build();

                notificationProducer.publishNotificationEvent(KafkaTopicConfig.TOPIC_NOTIFICATION_CREATED, event);
                responses.add(mapToResponse(notification));
                
                log.info("Successfully queued {} notification for {}", channel, recipientStr);
                meterRegistry.counter("notifications.queued", "channel", channel.name()).increment();
            } catch (Exception e) {
                log.error("Failed to process channel {} for event {}", channel, request.getEventType(), e);
                meterRegistry.counter("notifications.failed", "channel", channel.name()).increment();
            }
        }

        return responses;
    }

    private String getRecipientForChannel(RecipientDto recipient, NotificationType channel) {
        if (channel == NotificationType.EMAIL) {
            return recipient.getEmail();
        } else {
            return recipient.getMobile();
        }
    }

    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        return mapToResponse(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotificationHistory(Pageable pageable) {
        return notificationRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .eventId(notification.getEventId())
                .userId(notification.getUserId())
                .notificationType(notification.getNotificationType())
                .recipient(notification.getRecipient())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .status(notification.getStatus())
                .retryCount(notification.getRetryCount())
                .createdAt(notification.getCreatedAt())
                .updatedAt(notification.getUpdatedAt())
                .build();
    }
}
