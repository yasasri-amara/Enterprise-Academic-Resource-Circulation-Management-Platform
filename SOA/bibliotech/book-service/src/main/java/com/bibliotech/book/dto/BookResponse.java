package com.bibliotech.book.dto;

import com.bibliotech.book.entity.Book;

public record BookResponse(
        Long id, String isbn, String title, String author, String category,
        int totalCopies, int availableCopies, boolean available
) {
    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(),
                book.getCategory(), book.getTotalCopies(), book.getAvailableCopies(),
                book.getAvailableCopies() > 0);
    }
}