package com.aijobhunter.notifications.infrastructure;

import com.aijobhunter.common.port.NotificationPort;
import com.aijobhunter.notifications.service.NotificationService;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class NotificationPortAdapter implements NotificationPort {

    private final NotificationService notificationService;

    public NotificationPortAdapter(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void notifyUser(UUID tenantId, UUID userId, String type, String title, Map<String, Object> payload) {
        notificationService.notifyUser(tenantId, userId, type, title, payload);
    }
}
