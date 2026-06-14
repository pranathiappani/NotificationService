package com.company.notification.dto;

import com.company.notification.entity.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNotificationRequest {

    @NotBlank(message = "userId is required")
    private String userId;

    @NotBlank(message = "eventType is required")
    private String eventType;

    @NotEmpty(message = "channels are required")
    private List<NotificationType> channels;

    @NotNull(message = "recipient is required")
    private RecipientDto recipient;

    @NotEmpty(message = "templateData is required")
    private Map<String, String> templateData;
}
