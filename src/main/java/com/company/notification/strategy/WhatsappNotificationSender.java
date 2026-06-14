package com.company.notification.strategy;

import com.company.notification.entity.Notification;
import com.company.notification.entity.NotificationType;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WhatsappNotificationSender implements NotificationSender {

    @Value("${twilio.account.sid:}")
    private String accountSid;

    @Value("${twilio.auth.token:}")
    private String authToken;

    @Value("${twilio.whatsapp.number:}")
    private String twilioWhatsappNumber;

    @PostConstruct
    public void init() {
        // Only init if not already initialized by SmsSender (Twilio SDK handles multiple inits fine)
        if (accountSid != null && !accountSid.isEmpty() && authToken != null && !authToken.isEmpty()) {
            Twilio.init(accountSid, authToken);
        }
    }

    @Override
    public boolean send(Notification notification) {
        log.info("Preparing to send real WHATSAPP to {}: Message: {}", notification.getRecipient(), notification.getMessage());
        
        try {
            if (accountSid == null || accountSid.isEmpty()) {
                log.warn("Twilio credentials not configured. Skipping real WHATSAPP.");
                return false;
            }

            // Twilio requires the "whatsapp:" prefix for both To and From numbers
            String toRecipient = notification.getRecipient().startsWith("whatsapp:") ? 
                                 notification.getRecipient() : "whatsapp:" + notification.getRecipient();

            Message message = Message.creator(
                    new PhoneNumber(toRecipient),
                    new PhoneNumber(twilioWhatsappNumber),
                    notification.getMessage()
            ).create();

            log.info("Successfully sent WHATSAPP to {}. Twilio Message SID: {}", notification.getRecipient(), message.getSid());
            return true;
        } catch (Exception e) {
            log.error("Failed to send real WHATSAPP to {}", notification.getRecipient(), e);
            return false;
        }
    }

    @Override
    public NotificationType getType() {
        return NotificationType.WHATSAPP;
    }
}
