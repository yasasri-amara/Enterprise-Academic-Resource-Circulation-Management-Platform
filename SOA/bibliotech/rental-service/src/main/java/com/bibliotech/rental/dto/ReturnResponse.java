package com.bibliotech.rental.dto;

import com.bibliotech.rental.entity.Rental;

import java.time.LocalDate;

public record ReturnResponse(RentalResponse rental, FineResponse fine) {

    public static ReturnResponse of(Rental rental, FineResponse fine) {
        return new ReturnResponse(RentalResponse.from(rental), fine);
    }
}