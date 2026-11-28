package com.bibliotech.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "isbn is required")
        @Size(max = 30, message = "isbn must be at most 30 characters")
        String isbn,

        @NotBlank(message = "title is required")
        @Size(max = 200, message = "title must be at most 200 characters")
        String title,

        @NotBlank(message = "author is required")
        @Size(max = 150, message = "author must be at most 150 characters")
        String author,

        @Size(max = 100, message = "category must be at most 100 characters")
        String category,

        @NotNull(message = "totalCopies is required")
        @Min(value = 1, message = "totalCopies must be at least 1")
        Integer totalCopies,

        @NotNull(message = "availableCopies is required")
        @Min(value = 0, message = "availableCopies must not be negative")
        Integer availableCopies
) {
}