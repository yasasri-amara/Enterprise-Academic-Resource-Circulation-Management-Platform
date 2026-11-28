package com.bibliotech.notification.controller;

import com.bibliotech.notification.dto.NotificationRequest;
import com.bibliotech.notification.dto.NotificationResponse;
import com.bibliotech.notification.security.UserContext;
import com.bibliotech.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService service;
    private final UserContext userContext;

    public NotificationController(NotificationService service, UserContext userContext) {
        this.service = service;
        this.userContext = userContext;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse send(@Valid @RequestBody NotificationRequest request) {
        return service.send(request);
    }

    @GetMapping
    public List<NotificationResponse> getAll(HttpServletRequest http) {
        userContext.requireRole(http, "ADMIN", "LIBRARIAN");
        return service.getAll();
    }

    @GetMapping("/{id}")
    public NotificationResponse getById(HttpServletRequest http, @PathVariable Long id) {
        NotificationResponse notification = service.getById(id);
        userContext.requireOwnerOrStaff(http, notification.userId());
        return notification;
    }

    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getByUser(HttpServletRequest http, @PathVariable String userId) {
        userContext.requireOwnerOrStaff(http, userId);
        return service.getByUserId(userId);
    }
}