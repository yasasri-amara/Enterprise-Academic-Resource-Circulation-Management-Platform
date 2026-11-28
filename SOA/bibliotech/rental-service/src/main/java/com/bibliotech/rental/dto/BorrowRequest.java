package com.bibliotech.rental.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BorrowRequest(
        @NotNull(message = "bookId is required") Long bookId,
        @Min(value = 1, message = "dueDays must be at least 1") Integer dueDays
) {

    public Integer dueDaysOrDefault(int fallback) {
        return dueDays == null ? fallback : dueDays;
    }
}