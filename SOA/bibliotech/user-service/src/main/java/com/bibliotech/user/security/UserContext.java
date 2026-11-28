package com.bibliotech.user.security;

import com.bibliotech.user.exception.ForbiddenException;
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

    public void requireAuthenticated(HttpServletRequest request) {
        String username = username(request);
        if (username == null || username.isBlank()) {
            throw new ForbiddenException("Authentication required");
        }
    }

    public void requireRole(HttpServletRequest request, String... roles) {
        if (!hasRole(request, roles)) {
            throw new ForbiddenException("Insufficient role for this operation");
        }
    }
}