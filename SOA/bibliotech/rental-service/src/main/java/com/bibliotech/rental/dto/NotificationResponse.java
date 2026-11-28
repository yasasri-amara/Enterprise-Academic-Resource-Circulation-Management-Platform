package com.bibliotech.rental.dto;

public record NotificationResponse(
        Long id,
        String userId,
        String type,
        String message,
        String status,
        String createdAt
) {}
