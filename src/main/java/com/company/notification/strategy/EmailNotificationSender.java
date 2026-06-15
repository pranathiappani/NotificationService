package com.company.notification.strategy;

import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailNotificationSender implements NotificationSender {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username:noreply@company.com}")
    private String fromEmail;

    @Override
    public boolean send(Notification notification) {
        log.info("Preparing to send real HTML EMAIL to {}: Subject: {}", notification.getRecipient(), notification.getSubject());
        
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(notification.getRecipient());
            helper.setSubject(notification.getSubject() != null ? notification.getSubject() : "Notification");
            
            // Set the second parameter to true to indicate this is an HTML email
            helper.setText(notification.getMessage(), true);
            
            javaMailSender.send(mimeMessage);
            log.info("Successfully sent HTML EMAIL to {}", notification.getRecipient());
            return true;
        } catch (Exception e) {
            log.error("Failed to send real HTML EMAIL to {}", notification.getRecipient(), e);
            return false;
        }
    }

    @Override
    public NotificationType getType() {
        return NotificationType.EMAIL;
    }
}
