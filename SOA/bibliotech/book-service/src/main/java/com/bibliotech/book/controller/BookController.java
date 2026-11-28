package com.bibliotech.book.controller;

import com.bibliotech.book.dto.BookRequest;
import com.bibliotech.book.dto.BookResponse;
import com.bibliotech.book.exception.ForbiddenException;
import com.bibliotech.book.security.UserContext;
import com.bibliotech.book.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final UserContext userContext;

    public BookController(BookService bookService, UserContext userContext) {
        this.bookService = bookService;
        this.userContext = userContext;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookRequest request, HttpServletRequest http) {
        requireLibrarianOrAdmin(http);
        return bookService.createBook(request);
    }

    @GetMapping
    public List<BookResponse> all() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) {
        return bookService.getBook(id);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request,
                               HttpServletRequest http) {
        requireLibrarianOrAdmin(http);
        return bookService.updateBook(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpServletRequest http) {
        requireLibrarianOrAdmin(http);
        bookService.deleteBook(id);
    }

    @PutMapping("/{id}/borrow")
    public BookResponse borrow(@PathVariable Long id) {
        return bookService.decrementAvailable(id);
    }

    @PutMapping("/{id}/return")
    public BookResponse returnBook(@PathVariable Long id) {
        return bookService.incrementAvailable(id);
    }

    private void requireLibrarianOrAdmin(HttpServletRequest request) {
        if (!userContext.hasAnyRole(request, "ADMIN", "LIBRARIAN")) {
            throw new ForbiddenException("Only ADMIN or LIBRARIAN can perform this operation");
        }
    }
}