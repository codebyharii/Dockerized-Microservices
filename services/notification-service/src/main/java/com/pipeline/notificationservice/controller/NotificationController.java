package com.pipeline.notificationservice.controller;

import com.pipeline.notificationservice.model.Notification;
import com.pipeline.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<Notification> sendNotification(@RequestBody Notification notification) {
        return new ResponseEntity<>(notificationService.sendNotification(notification), HttpStatus.ACCEPTED);
    }
}
