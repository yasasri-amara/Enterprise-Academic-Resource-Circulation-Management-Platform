package com.bibliotech.notification.dto;

import com.bibliotech.notification.entity.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest(
        @NotBlank(message = "userId is required") String userId,
        @NotNull(message = "type is required") NotificationType type,
        @NotBlank(message = "message is required") String message
) {}
