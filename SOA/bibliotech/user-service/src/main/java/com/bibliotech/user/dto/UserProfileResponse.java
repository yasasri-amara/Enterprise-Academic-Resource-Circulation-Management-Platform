package com.bibliotech.user.dto;

import com.bibliotech.user.entity.UserProfile;
import com.bibliotech.user.entity.UserRole;
import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String userId,
        String fullName,
        String email,
        String phone,
        String department,
        String studentId,
        UserRole role,
        Integer yearOfStudy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserProfileResponse from(UserProfile p) {
        return new UserProfileResponse(
                p.getId(), p.getUserId(), p.getFullName(), p.getEmail(),
                p.getPhone(), p.getDepartment(), p.getStudentId(), p.getRole(),
                p.getYearOfStudy(), p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
