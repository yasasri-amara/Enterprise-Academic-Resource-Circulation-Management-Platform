package com.bibliotech.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username is required")
        @Size(min = 3, max = 50, message = "username must be 3-50 characters")
        String username,

        @NotBlank(message = "password is required")
        @Size(min = 6, message = "password must be at least 6 characters")
        String password,

        @NotBlank(message = "role is required")
        @Pattern(regexp = "ADMIN|LIBRARIAN|STUDENT", flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "role must be ADMIN, LIBRARIAN or STUDENT")
        String role
) {
}