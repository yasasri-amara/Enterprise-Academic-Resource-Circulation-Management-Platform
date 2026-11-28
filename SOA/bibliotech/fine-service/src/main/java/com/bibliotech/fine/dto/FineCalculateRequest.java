package com.bibliotech.fine.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record FineCalculateRequest(
        @NotNull(message = "rentalId is required") Long rentalId,
        @NotNull(message = "dueDate is required") LocalDate dueDate,
        @NotNull(message = "returnDate is required") LocalDate returnDate,
        Double dailyRate
) {
}