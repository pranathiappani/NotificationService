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
public class SmsNotificationSender implements NotificationSender {

    @Value("${twilio.account.sid:}")
    private String accountSid;

    @Value("${twilio.auth.token:}")
    private String authToken;

    @Value("${twilio.phone.number:}")
    private String twilioPhoneNumber;

    @PostConstruct
    public void init() {
        if (accountSid != null && !accountSid.isEmpty() && authToken != null && !authToken.isEmpty()) {
            Twilio.init(accountSid, authToken);
            log.info("Twilio initialized successfully");
        }
    }

    @Override
    public boolean send(Notification notification) {
        log.info("Preparing to send real SMS to {}: Message: {}", notification.getRecipient(), notification.getMessage());
        
        try {
            if (accountSid == null || accountSid.isEmpty()) {
                log.warn("Twilio credentials not configured. Skipping real SMS.");
                return false;
            }

            Message message = Message.creator(
                    new PhoneNumber(notification.getRecipient()), // To number
                    new PhoneNumber(twilioPhoneNumber),           // From Twilio number
                    notification.getMessage()                     // SMS body
            ).create();

            log.info("Successfully sent SMS to {}. Twilio Message SID: {}", notification.getRecipient(), message.getSid());
            return true;
        } catch (Exception e) {
            log.error("Failed to send real SMS to {}", notification.getRecipient(), e);
            return false;
        }
    }

    @Override
    public NotificationType getType() {
        return NotificationType.SMS;
    }
}
