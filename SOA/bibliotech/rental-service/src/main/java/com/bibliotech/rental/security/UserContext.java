package com.bibliotech.rental.security;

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

    public boolean hasAnyRole(HttpServletRequest request, String... allowedRoles) {
        String role = role(request);
        if (role == null) {
            return false;
        }
        for (String allowed : allowedRoles) {
            if (allowed.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    public boolean isStudent(HttpServletRequest request) {
        return "STUDENT".equalsIgnoreCase(role(request));
    }
}