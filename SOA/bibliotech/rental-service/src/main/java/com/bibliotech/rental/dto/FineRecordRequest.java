package com.bibliotech.rental.dto;

import java.time.LocalDate;

public record FineRecordRequest(Long rentalId, LocalDate dueDate, LocalDate returnDate) {
}