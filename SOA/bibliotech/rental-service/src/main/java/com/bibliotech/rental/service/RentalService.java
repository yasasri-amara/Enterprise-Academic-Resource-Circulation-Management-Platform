package com.bibliotech.rental.service;

import com.bibliotech.rental.client.BookServiceClient;
import com.bibliotech.rental.client.FineServiceClient;
import com.bibliotech.rental.client.NotificationServiceClient;
import com.bibliotech.rental.dto.BookResponse;
import com.bibliotech.rental.dto.BorrowRequest;
import com.bibliotech.rental.dto.FineRecordRequest;
import com.bibliotech.rental.dto.FineResponse;
import com.bibliotech.rental.dto.NotificationRequest;
import com.bibliotech.rental.dto.RentalResponse;
import com.bibliotech.rental.dto.ReturnResponse;
import com.bibliotech.rental.entity.Rental;
import com.bibliotech.rental.entity.RentalStatus;
import com.bibliotech.rental.exception.ConflictException;
import com.bibliotech.rental.exception.NotFoundException;
import com.bibliotech.rental.repository.RentalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class RentalService {

    private static final Logger log = LoggerFactory.getLogger(RentalService.class);

    private final RentalRepository rentalRepository;
    private final BookServiceClient bookServiceClient;
    private final FineServiceClient fineServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final int defaultDueDays;

    public RentalService(RentalRepository rentalRepository,
                         BookServiceClient bookServiceClient,
                         FineServiceClient fineServiceClient,
                         NotificationServiceClient notificationServiceClient,
                         @Value("${rental.default-due-days:14}") int defaultDueDays) {
        this.rentalRepository = rentalRepository;
        this.bookServiceClient = bookServiceClient;
        this.fineServiceClient = fineServiceClient;
        this.notificationServiceClient = notificationServiceClient;
        this.defaultDueDays = defaultDueDays;
    }

    @Transactional
    public RentalResponse borrow(String username, BorrowRequest request) {
        BookResponse book = bookServiceClient.getBook(request.bookId());
        if (book == null) {
            throw new NotFoundException("Book not found");
        }
        if (hasActiveRental(username, request.bookId())) {
            throw new ConflictException("User already has an active rental for this book");
        }
        bookServiceClient.borrow(request.bookId());
        int dueDays = request.dueDaysOrDefault(defaultDueDays);
        LocalDate today = LocalDate.now();
        Rental rental = new Rental(username, request.bookId(), today, today.plusDays(dueDays), RentalStatus.BORROWED);
        Rental saved = rentalRepository.save(rental);

        // Notify via Notification Service
        try {
            notificationServiceClient.sendNotification(
                    NotificationRequest.borrowConfirmation(username, request.bookId()));
        } catch (Exception ex) {
            log.warn("Failed to send borrow notification: {}", ex.getMessage());
        }

        return RentalResponse.from(saved);
    }

    @Transactional
    public ReturnResponse returnRental(Long rentalId) {
        Rental rental = findOrThrow(rentalId);
        if (rental.getStatus() == RentalStatus.RETURNED) {
            throw new ConflictException("Rental already returned");
        }
        LocalDate returnDate = LocalDate.now();
        FineResponse fine = fineServiceClient.record(
                new FineRecordRequest(rentalId, rental.getDueDate(), returnDate));
        bookServiceClient.returnBook(rental.getBookId());
        rental.setReturnDate(returnDate);
        rental.setStatus(RentalStatus.RETURNED);
        Rental saved = rentalRepository.save(rental);

        // Notify via Notification Service
        try {
            notificationServiceClient.sendNotification(
                    NotificationRequest.returnConfirmation(rental.getUserId(), rental.getBookId(), fine.fineAmount()));
            if (fine.fineAmount() > 0) {
                notificationServiceClient.sendNotification(
                        NotificationRequest.fine(rental.getUserId(), rentalId, fine.fineAmount()));
            }
        } catch (Exception ex) {
            log.warn("Failed to send return notification: {}", ex.getMessage());
        }

        return ReturnResponse.of(saved, fine);
    }

    public RentalResponse getRental(Long rentalId) {
        return RentalResponse.from(findOrThrow(rentalId));
    }

    public List<RentalResponse> getRentalsByUser(String userId) {
        return rentalRepository.findByUserId(userId).stream().map(RentalResponse::from).toList();
    }

    public List<RentalResponse> getActiveRentals() {
        return rentalRepository.findByStatusIn(Set.of(RentalStatus.BORROWED, RentalStatus.OVERDUE))
                .stream().map(RentalResponse::from).toList();
    }

    public List<RentalResponse> getAllRentals() {
        return rentalRepository.findAll().stream().map(RentalResponse::from).toList();
    }

    @Transactional
    public int processOverdueRentals() {
        LocalDate today = LocalDate.now();
        List<Rental> overdue = rentalRepository.findByStatusAndDueDateBefore(RentalStatus.BORROWED, today);
        for (Rental rental : overdue) {
            rental.setStatus(RentalStatus.OVERDUE);
            FineResponse fine = fineServiceClient.record(
                    new FineRecordRequest(rental.getId(), rental.getDueDate(), today));
            rentalRepository.save(rental);

            // Notify via Notification Service
            try {
                notificationServiceClient.sendNotification(
                        NotificationRequest.overdue(rental.getUserId(), rental.getId(), fine.lateDays()));
                if (fine.fineAmount() > 0) {
                    notificationServiceClient.sendNotification(
                            NotificationRequest.fine(rental.getUserId(), rental.getId(), fine.fineAmount()));
                }
            } catch (Exception ex) {
                log.warn("Failed to send overdue notification for rental {}: {}", rental.getId(), ex.getMessage());
            }

            log.info("Rental {} marked OVERDUE - {} late days, fine = ₹{}",
                    rental.getId(), fine.lateDays(), fine.fineAmount());
        }
        return overdue.size();
    }

    private boolean hasActiveRental(String userId, Long bookId) {
        return rentalRepository
                .findFirstByUserIdAndBookIdAndStatusIn(userId, bookId,
                        Set.of(RentalStatus.BORROWED, RentalStatus.OVERDUE))
                .isPresent();
    }

    private Rental findOrThrow(Long rentalId) {
        return rentalRepository.findById(rentalId)
                .orElseThrow(() -> new NotFoundException("Rental not found"));
    }
}