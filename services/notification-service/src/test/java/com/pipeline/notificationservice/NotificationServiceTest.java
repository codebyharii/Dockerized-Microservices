package com.pipeline.notificationservice;

import com.pipeline.notificationservice.model.Notification;
import com.pipeline.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class NotificationServiceTest {

    private final NotificationService notificationService = new NotificationService();

    @Test
    public void testSendNotification() {
        Notification notification = Notification.builder()
                .recipient("john_doe")
                .message("Hello John")
                .build();

        Notification result = notificationService.sendNotification(notification);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("john_doe", result.getRecipient());
        Assertions.assertEquals("Hello John", result.getMessage());
        Assertions.assertNotNull(result.getSentAt());
    }
}
