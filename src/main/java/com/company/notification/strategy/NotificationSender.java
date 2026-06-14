package com.company.notification.strategy;

import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationType;

public interface NotificationSender {
    boolean send(Notification notification);
    NotificationType getType();
}
