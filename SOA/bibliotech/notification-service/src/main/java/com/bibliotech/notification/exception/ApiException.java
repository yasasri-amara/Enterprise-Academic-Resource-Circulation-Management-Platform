package com.bibliotech.notification.exception;

import java.time.LocalDateTime;

public record ApiException(
        LocalDateTime timestamp,
        int status,
        String error,
        String message
) {
    public static ApiException of(int status, String error, String message) {
        return new ApiException(LocalDateTime.now(), status, error, message);
    }
}
