package com.bibliotech.fine.service;

import com.bibliotech.fine.dto.FineCalculateRequest;
import com.bibliotech.fine.dto.FineResponse;
import com.bibliotech.fine.entity.Fine;
import com.bibliotech.fine.exception.BadRequestException;
import com.bibliotech.fine.repository.FineRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class FineService {

    private final FineRepository fineRepository;
    private final double defaultDailyRate;

    public FineService(FineRepository fineRepository,
                       @Value("${fine.daily-rate:10}") double defaultDailyRate) {
        this.fineRepository = fineRepository;
        this.defaultDailyRate = defaultDailyRate;
    }

    public FineResponse calculate(FineCalculateRequest request) {
        validate(request);
        double rate = request.dailyRate() == null ? defaultDailyRate : request.dailyRate();
        long lateDays = computeLateDays(request.dueDate(), request.returnDate());
        double amount = lateDays * rate;
        return FineResponse.of(request.rentalId(), lateDays, amount);
    }

    @Transactional
    public FineResponse record(FineCalculateRequest request) {
        FineResponse computed = calculate(request);
        fineRepository.findByRentalId(request.rentalId()).ifPresent(fineRepository::delete);
        fineRepository.save(new Fine(request.rentalId(), computed.lateDays(), computed.fineAmount()));
        return computed;
    }

    public FineResponse getByRentalId(Long rentalId) {
        return fineRepository.findByRentalId(rentalId)
                .map(f -> FineResponse.of(f.getRentalId(), f.getLateDays(), f.getFineAmount()))
                .orElseGet(() -> FineResponse.of(rentalId, 0, 0));
    }

    public List<FineResponse> getAll() {
        return fineRepository.findAll().stream()
                .map(f -> FineResponse.of(f.getRentalId(), f.getLateDays(), f.getFineAmount()))
                .toList();
    }

    private long computeLateDays(java.time.LocalDate dueDate, java.time.LocalDate returnDate) {
        if (returnDate.isBefore(dueDate) || returnDate.isEqual(dueDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, returnDate);
    }

    private void validate(FineCalculateRequest request) {
        if (request.dailyRate() != null && request.dailyRate() < 0) {
            throw new BadRequestException("dailyRate must not be negative");
        }
    }
}