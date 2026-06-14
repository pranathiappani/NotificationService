package com.company.notification.factory;

import com.company.notification.entity.NotificationType;
import com.company.notification.strategy.NotificationSender;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class NotificationSenderFactory {

    private final Map<NotificationType, NotificationSender> senders;

    public NotificationSenderFactory(List<NotificationSender> senderList) {
        senders = new EnumMap<>(NotificationType.class);
        for (NotificationSender sender : senderList) {
            senders.put(sender.getType(), sender);
        }
    }

    public NotificationSender getSender(NotificationType type) {
        NotificationSender sender = senders.get(type);
        if (sender == null) {
            throw new IllegalArgumentException("No sender found for type: " + type);
        }
        return sender;
    }
}
