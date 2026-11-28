package com.bibliotech.user.dto;

import com.bibliotech.user.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserProfileRequest(
        @NotBlank(message = "userId is required") String userId,
        @NotBlank(message = "fullName is required") String fullName,
        @Email(message = "email must be valid") @NotBlank(message = "email is required") String email,
        String phone,
        String department,
        String studentId,
        @NotNull(message = "role is required") UserRole role,
        Integer yearOfStudy
) {}
