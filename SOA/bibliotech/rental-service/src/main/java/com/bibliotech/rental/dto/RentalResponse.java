package com.bibliotech.rental.dto;

import com.bibliotech.rental.entity.Rental;
import com.bibliotech.rental.entity.RentalStatus;

import java.time.LocalDate;

public record RentalResponse(
        Long id, String userId, Long bookId, LocalDate issueDate,
        LocalDate dueDate, LocalDate returnDate, RentalStatus status
) {
    public static RentalResponse from(Rental rental) {
        return new RentalResponse(rental.getId(), rental.getUserId(), rental.getBookId(),
                rental.getIssueDate(), rental.getDueDate(), rental.getReturnDate(), rental.getStatus());
    }
}