package com.company.notification.strategy;

import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailNotificationSender implements NotificationSender {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username:noreply@company.com}")
    private String fromEmail;

    @Override
    public boolean send(Notification notification) {
        log.info("Preparing to send real EMAIL to {}: Subject: {}", notification.getRecipient(), notification.getSubject());
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(notification.getRecipient());
            message.setSubject(notification.getSubject() != null ? notification.getSubject() : "Notification");
            message.setText(notification.getMessage());
            
            javaMailSender.send(message);
            log.info("Successfully sent EMAIL to {}", notification.getRecipient());
            return true;
        } catch (Exception e) {
            log.error("Failed to send real EMAIL to {}", notification.getRecipient(), e);
            return false;
        }
    }

    @Override
    public NotificationType getType() {
        return NotificationType.EMAIL;
    }
}
