package com.bibliotech.rental.scheduler;

import com.bibliotech.rental.service.RentalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OverdueScheduler {

    private static final Logger log = LoggerFactory.getLogger(OverdueScheduler.class);

    private final RentalService rentalService;

    public OverdueScheduler(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @Scheduled(cron = "${rental.overdue-cron:0 0 2 * * *}")
    public void scanOverdueRentals() {
        int processed = rentalService.processOverdueRentals();
        log.info("Overdue scan completed - marked {} rental(s) as OVERDUE", processed);
    }
}