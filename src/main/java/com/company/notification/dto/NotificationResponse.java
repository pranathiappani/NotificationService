package com.company.notification.dto;

import com.company.notification.entity.NotificationStatus;
import com.company.notification.entity.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String eventId;
    private String userId;
    private NotificationType notificationType;
    private String recipient;
    private String subject;
    private String message;
    private NotificationStatus status;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
