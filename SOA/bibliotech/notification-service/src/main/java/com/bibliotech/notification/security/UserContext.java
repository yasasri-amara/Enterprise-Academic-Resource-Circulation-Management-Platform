package com.bibliotech.notification.security;

import com.bibliotech.notification.exception.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class UserContext {

    public String username(HttpServletRequest request) {
        return request.getHeader("X-User-Name");
    }

    public String role(HttpServletRequest request) {
        return request.getHeader("X-User-Role");
    }

    public boolean hasRole(HttpServletRequest request, String... roles) {
        String role = role(request);
        if (role == null || role.isBlank()) {
            return false;
        }
        for (String permitted : roles) {
            if (permitted.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    public void requireRole(HttpServletRequest request, String... roles) {
        if (!hasRole(request, roles)) {
            throw new ForbiddenException("Insufficient role for this operation");
        }
    }

    public void requireOwnerOrStaff(HttpServletRequest request, String userId) {
        if (hasRole(request, "ADMIN", "LIBRARIAN")) {
            return;
        }
        String username = username(request);
        if (username == null || !username.equals(userId)) {
            throw new ForbiddenException("Users can only access their own notifications");
        }
    }
}