package com.bibliotech.rental.dto;

public record FineResponse(Long rentalId, long lateDays, double fineAmount, String status) {
}