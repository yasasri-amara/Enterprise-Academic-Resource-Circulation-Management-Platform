package com.bibliotech.rental.controller;

import com.bibliotech.rental.dto.BorrowRequest;
import com.bibliotech.rental.dto.RentalResponse;
import com.bibliotech.rental.dto.ReturnResponse;
import com.bibliotech.rental.exception.ForbiddenException;
import com.bibliotech.rental.exception.UnauthorizedException;
import com.bibliotech.rental.security.UserContext;
import com.bibliotech.rental.service.RentalService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rentals")
public class RentalController {

    private final RentalService rentalService;
    private final UserContext userContext;

    public RentalController(RentalService rentalService, UserContext userContext) {
        this.rentalService = rentalService;
        this.userContext = userContext;
    }

    @PostMapping("/borrow")
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse borrow(@Valid @RequestBody BorrowRequest request, HttpServletRequest http) {
        return rentalService.borrow(requireUser(http), request);
    }

    @PostMapping("/return/{rentalId}")
    public ReturnResponse returnRental(@PathVariable Long rentalId, HttpServletRequest http) {
        requireUser(http);
        requireOwnerOrStaff(rentalId, http);
        return rentalService.returnRental(rentalId);
    }

    @GetMapping("/{id}")
    public RentalResponse get(@PathVariable Long id, HttpServletRequest http) {
        requireUser(http);
        requireOwnerOrStaff(id, http);
        return rentalService.getRental(id);
    }

    @GetMapping("/user/{userId}")
    public List<RentalResponse> byUser(@PathVariable String userId, HttpServletRequest http) {
        String username = requireUser(http);
        if (userContext.isStudent(http) && !username.equals(userId)) {
            throw new ForbiddenException("Students can only view their own rentals");
        }
        return rentalService.getRentalsByUser(userId);
    }

    @GetMapping("/active")
    public List<RentalResponse> active(HttpServletRequest http) {
        requireStaff(http);
        return rentalService.getActiveRentals();
    }

    @GetMapping
    public List<RentalResponse> all(HttpServletRequest http) {
        requireStaff(http);
        return rentalService.getAllRentals();
    }

    @PostMapping("/overdue/check")
    public Map<String, Object> checkOverdue(HttpServletRequest http) {
        requireStaff(http);
        int processed = rentalService.processOverdueRentals();
        return Map.of("processed", processed, "message", processed + " rental(s) marked as OVERDUE");
    }

    private String requireUser(HttpServletRequest http) {
        String username = userContext.username(http);
        if (username == null || username.isBlank()) {
            throw new UnauthorizedException("Missing authenticated user");
        }
        return username;
    }

    private void requireOwnerOrStaff(Long rentalId, HttpServletRequest http) {
        if (!userContext.isStudent(http)) {
            return;
        }
        RentalResponse rental = rentalService.getRental(rentalId);
        if (!rental.userId().equals(userContext.username(http))) {
            throw new ForbiddenException("Students can only access their own rentals");
        }
    }

    private void requireStaff(HttpServletRequest http) {
        if (!userContext.hasAnyRole(http, "ADMIN", "LIBRARIAN")) {
            throw new ForbiddenException("Only ADMIN or LIBRARIAN can perform this operation");
        }
    }
}