package com.bibliotech.notification.dto;

import com.bibliotech.notification.entity.Notification;
import com.bibliotech.notification.entity.NotificationStatus;
import com.bibliotech.notification.entity.NotificationType;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String userId,
        NotificationType type,
        String message,
        NotificationStatus status,
        LocalDateTime createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(), n.getUserId(), n.getType(), n.getMessage(),
                n.getStatus(), n.getCreatedAt()
        );
    }
}
