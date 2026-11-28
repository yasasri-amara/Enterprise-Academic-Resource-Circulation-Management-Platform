package com.bibliotech.fine.controller;

import com.bibliotech.fine.dto.FineCalculateRequest;
import com.bibliotech.fine.dto.FineResponse;
import com.bibliotech.fine.exception.ForbiddenException;
import com.bibliotech.fine.service.FineService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/fines")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @PostMapping("/calculate")
    public FineResponse calculate(@Valid @RequestBody FineCalculateRequest request) {
        return fineService.calculate(request);
    }

    @PostMapping("/record")
    public FineResponse record(@Valid @RequestBody FineCalculateRequest request) {
        return fineService.record(request);
    }

    @GetMapping("/{rentalId}")
    public FineResponse getByRentalId(@PathVariable Long rentalId) {
        return fineService.getByRentalId(rentalId);
    }

    @GetMapping
    public List<FineResponse> all(HttpServletRequest http) {
        String role = http.getHeader("X-User-Role");
        if (role == null || !(role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("LIBRARIAN"))) {
            throw new ForbiddenException("Only ADMIN or LIBRARIAN can view all fines");
        }
        return fineService.getAll();
    }
}