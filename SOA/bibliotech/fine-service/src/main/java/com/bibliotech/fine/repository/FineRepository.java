package com.bibliotech.fine.repository;

import com.bibliotech.fine.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FineRepository extends JpaRepository<Fine, Long> {

    Optional<Fine> findByRentalId(Long rentalId);

    boolean existsByRentalId(Long rentalId);
}