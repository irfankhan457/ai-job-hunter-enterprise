package com.aijobhunter.notifications.web.dto;

import com.aijobhunter.notifications.domain.Notification;
import java.time.Instant;
import java.util.UUID;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationResponse(
            UUID id,
            String type,
            String title,
            String payloadJson,
            boolean read,
            Instant createdAt
    ) {
        public static NotificationResponse from(Notification notification) {
            return new NotificationResponse(
                    notification.getId(),
                    notification.getType(),
                    notification.getTitle(),
                    notification.getPayloadJson(),
                    notification.isRead(),
                    notification.getCreatedAt());
        }
    }
}
