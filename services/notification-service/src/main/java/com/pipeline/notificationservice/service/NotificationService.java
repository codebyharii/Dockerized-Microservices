package com.pipeline.notificationservice.service;

import com.pipeline.notificationservice.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public Notification sendNotification(Notification notification) {
        notification.setSentAt(LocalDateTime.now());
        
        // Mock notification send action (e.g. Email, SMS, or Push notification trigger)
        log.info("-------------------------------------------------------------------");
        log.info("SENDING NOTIFICATION TO RECEIVER: {}", notification.getRecipient());
        log.info("MESSAGE CONTENT: {}", notification.getMessage());
        log.info("SENT AT: {}", notification.getSentAt());
        log.info("-------------------------------------------------------------------");
        
        return notification;
    }
}
