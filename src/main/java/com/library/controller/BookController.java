package com.library.controller;

import com.library.entity.Book;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    record BookCreationRequest(String title, LocalDate publicationDate, Long authorId) {}
    record BookUpdateRequest(String title, LocalDate publicationDate, Long authorId) {}

    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody BookCreationRequest request) {
        Book book = Book.builder()
                .title(request.title())
                .publicationDate(request.publicationDate())
                .build();
        Book saved = bookService.createBook(book, request.authorId());
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id,
                           @RequestBody BookUpdateRequest request) {
        Book bookData = Book.builder()
                .title(request.title())
                .publicationDate(request.publicationDate())
                .build();
        return bookService.updateBook(id, bookData, request.authorId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    // custom: find books by title (case-insensitive, partial match)
    @GetMapping("/search/title")
    public List<Book> findBooksByTitle(@RequestParam String title) {
        return bookService.findBooksByTitle(title);
    }

    // custom: find books published after a given date
    @GetMapping("/search/after")
    public List<Book> findBooksPublishedAfter(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return bookService.findBooksPublishedAfter(date);
    }
}