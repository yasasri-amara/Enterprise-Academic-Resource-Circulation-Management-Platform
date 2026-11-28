package com.bibliotech.rental.repository;

import com.bibliotech.rental.entity.Rental;
import com.bibliotech.rental.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByUserId(String userId);

    Optional<Rental> findFirstByUserIdAndBookIdAndStatusIn(String userId, Long bookId, Collection<RentalStatus> statuses);

    List<Rental> findByStatusIn(Collection<RentalStatus> statuses);

    List<Rental> findByStatusAndDueDateBefore(RentalStatus status, LocalDate date);
}