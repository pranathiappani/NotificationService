package com.company.notification.service;

import com.company.notification.entity.NotificationTemplate;
import com.company.notification.entity.NotificationType;
import com.company.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final NotificationTemplateRepository templateRepository;

    public NotificationTemplate getTemplate(String eventType, NotificationType notificationType) {
        return templateRepository.findByEventTypeAndNotificationType(eventType, notificationType)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Template not found for event: " + eventType + " and channel: " + notificationType));
    }

    public String render(String template, Map<String, String> variables) {
        if (template == null || template.isEmpty()) {
            return template;
        }
        StringSubstitutor substitutor = new StringSubstitutor(variables);
        return substitutor.replace(template);
    }
}
