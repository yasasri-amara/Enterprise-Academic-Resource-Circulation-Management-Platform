package com.bibliotech.fine.dto;

public record FineResponse(Long rentalId, long lateDays, double fineAmount, String status) {

    public static FineResponse of(Long rentalId, long lateDays, double fineAmount) {
        String status = lateDays > 0 ? "OVERDUE" : "COMPLETE";
        return new FineResponse(rentalId, lateDays, fineAmount, status);
    }
}