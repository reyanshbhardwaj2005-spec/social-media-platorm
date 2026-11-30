package com.photoshare.notification_serivce.controller;

import com.photoshare.notification_serivce.dto.request.NotificationEventRequest;
import com.photoshare.notification_serivce.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/notifications")
public class InternalNotificationController {

    private final NotificationService service;

    public InternalNotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping("/events")
    public ResponseEntity<Void> receive(@Valid @RequestBody NotificationEventRequest event) {
        service.createAndPush(event);
        return ResponseEntity.accepted().build();
    }
}
