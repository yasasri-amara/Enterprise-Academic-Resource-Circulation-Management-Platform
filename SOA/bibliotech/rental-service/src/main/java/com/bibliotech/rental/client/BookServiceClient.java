package com.bibliotech.rental.client;

import com.bibliotech.rental.dto.BookResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "book-service")
public interface BookServiceClient {

    @GetMapping("/books/{id}")
    BookResponse getBook(@PathVariable("id") Long id);

    @PutMapping("/books/{id}/borrow")
    BookResponse borrow(@PathVariable("id") Long id);

    @PutMapping("/books/{id}/return")
    BookResponse returnBook(@PathVariable("id") Long id);
}