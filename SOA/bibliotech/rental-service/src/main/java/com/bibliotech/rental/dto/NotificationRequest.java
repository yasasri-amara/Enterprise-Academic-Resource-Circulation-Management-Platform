package com.bibliotech.rental.dto;

public record NotificationRequest(
        String userId,
        String type,
        String message
) {
    public static NotificationRequest borrowConfirmation(String userId, Long bookId) {
        return new NotificationRequest(userId, "BORROW_CONFIRMATION",
                "You have successfully borrowed book ID: " + bookId + ". Please return it on time.");
    }

    public static NotificationRequest returnConfirmation(String userId, Long bookId, double fine) {
        String msg = fine > 0
                ? "Book ID: " + bookId + " returned. Late fine: Rs. " + fine + ". Thank you."
                : "Book ID: " + bookId + " returned successfully. No fine. Thank you.";
        return new NotificationRequest(userId, "RETURN_CONFIRMATION", msg);
    }

    public static NotificationRequest overdue(String userId, Long rentalId, long lateDays) {
        return new NotificationRequest(userId, "OVERDUE",
                "Rental ID: " + rentalId + " is OVERDUE by " + lateDays + " day(s). Please return immediately.");
    }

    public static NotificationRequest fine(String userId, Long rentalId, double amount) {
        return new NotificationRequest(userId, "FINE",
                "A fine of Rs. " + amount + " has been recorded for rental ID: " + rentalId + ".");
    }
}