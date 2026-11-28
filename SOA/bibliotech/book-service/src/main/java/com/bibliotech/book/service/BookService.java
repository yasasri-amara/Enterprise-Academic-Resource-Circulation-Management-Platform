package com.bibliotech.book.service;

import com.bibliotech.book.dto.BookRequest;
import com.bibliotech.book.dto.BookResponse;
import com.bibliotech.book.entity.Book;
import com.bibliotech.book.exception.BadRequestException;
import com.bibliotech.book.exception.ConflictException;
import com.bibliotech.book.exception.NotFoundException;
import com.bibliotech.book.repository.BookRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new ConflictException("Book with ISBN " + request.isbn() + " already exists");
        }
        if (request.availableCopies() > request.totalCopies()) {
            throw new BadRequestException("availableCopies cannot exceed totalCopies");
        }
        Book book = new Book(request.isbn(), request.title(), request.author(), request.category(),
                request.totalCopies(), request.availableCopies());
        return BookResponse.from(bookRepository.save(book));
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream().map(BookResponse::from).toList();
    }

    public BookResponse getBook(Long id) {
        return BookResponse.from(findOrThrow(id));
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findOrThrow(id);
        var existing = bookRepository.findBookByIsbn(request.isbn());
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new ConflictException("Book with ISBN " + request.isbn() + " already exists");
        }
        if (request.availableCopies() > request.totalCopies()) {
            throw new BadRequestException("availableCopies cannot exceed totalCopies");
        }
        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setCategory(request.category());
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.availableCopies());
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = findOrThrow(id);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new ConflictException("Cannot delete book with active loans");
        }
        bookRepository.delete(book);
    }

    @Transactional
    public BookResponse decrementAvailable(Long id) {
        Book book = bookRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Book not found"));
        if (book.getAvailableCopies() <= 0) {
            throw new ConflictException("Book is currently unavailable");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse incrementAvailable(Long id) {
        Book book = bookRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Book not found"));
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new ConflictException("All copies of this book are already returned");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return BookResponse.from(bookRepository.save(book));
    }

    private Book findOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book not found"));
    }
}