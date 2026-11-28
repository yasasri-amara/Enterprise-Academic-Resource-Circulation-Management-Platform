package com.bibliotech.user.controller;

import com.bibliotech.user.dto.UserProfileRequest;
import com.bibliotech.user.dto.UserProfileResponse;
import com.bibliotech.user.exception.ForbiddenException;
import com.bibliotech.user.security.UserContext;
import com.bibliotech.user.service.UserProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserProfileController {

    private final UserProfileService service;
    private final UserContext userContext;

    public UserProfileController(UserProfileService service, UserContext userContext) {
        this.service = service;
        this.userContext = userContext;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserProfileResponse create(HttpServletRequest http,
                                      @Valid @RequestBody UserProfileRequest request) {
        userContext.requireAuthenticated(http);
        // A non-staff user may only create their own profile
        if (!userContext.hasRole(http, "ADMIN", "LIBRARIAN")
                && !request.userId().equals(userContext.username(http))) {
            throw new ForbiddenException("Users can only create their own profile");
        }
        return service.create(request);
    }

    @GetMapping
    public List<UserProfileResponse> getAll(HttpServletRequest http) {
        userContext.requireRole(http, "ADMIN", "LIBRARIAN");
        return service.getAll();
    }

    @GetMapping("/{id}")
    public UserProfileResponse getById(HttpServletRequest http, @PathVariable Long id) {
        UserProfileResponse profile = service.getById(id);
        requireOwnerOrStaff(http, profile.userId());
        return profile;
    }

    @GetMapping("/{id}/profile")
    public UserProfileResponse getProfile(HttpServletRequest http, @PathVariable Long id) {
        UserProfileResponse profile = service.getById(id);
        requireOwnerOrStaff(http, profile.userId());
        return profile;
    }

    @GetMapping("/by-username/{userId}")
    public UserProfileResponse getByUserId(HttpServletRequest http, @PathVariable String userId) {
        UserProfileResponse profile = service.getByUserId(userId);
        requireOwnerOrStaff(http, userId);
        return profile;
    }

    @PutMapping("/{id}")
    public UserProfileResponse update(HttpServletRequest http,
                                      @PathVariable Long id,
                                      @Valid @RequestBody UserProfileRequest request) {
        UserProfileResponse existing = service.getById(id);
        requireOwnerOrStaff(http, existing.userId());
        // A non-staff user cannot modify the role of a profile
        if (userContext.hasRole(http, "STUDENT")
                && request.role() != existing.role()) {
            throw new ForbiddenException("Users cannot change their own role");
        }
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(HttpServletRequest http, @PathVariable Long id) {
        userContext.requireRole(http, "ADMIN");
        service.delete(id);
    }

    private void requireOwnerOrStaff(HttpServletRequest http, String userId) {
        if (userContext.hasRole(http, "ADMIN", "LIBRARIAN")) {
            return;
        }
        String username = userContext.username(http);
        if (username == null || !username.equals(userId)) {
            throw new ForbiddenException("Users can only access their own profile");
        }
    }
}