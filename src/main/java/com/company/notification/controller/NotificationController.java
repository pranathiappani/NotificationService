package com.company.notification.controller;

import com.company.notification.dto.CreateNotificationRequest;
import com.company.notification.dto.NotificationResponse;
import com.company.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<List<NotificationResponse>> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        List<NotificationResponse> responses = notificationService.processNotificationRequest(request);
        return new ResponseEntity<>(responses, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(@PathVariable Long id) {
        NotificationResponse response = notificationService.getNotificationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getNotifications(Pageable pageable) {
        Page<NotificationResponse> response = notificationService.getNotificationHistory(pageable);
        return ResponseEntity.ok(response);
    }
}
