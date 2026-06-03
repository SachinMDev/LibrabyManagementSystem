package com.library.service;

import com.library.entity.Book;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.AuthorRepository;
import com.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public Book createBook(Book book, Long authorId) {
        var author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
        book.setAuthor(author);
        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    public Book updateBook(Long id, Book updatedBook, Long newAuthorId) {
        Book existing = getBookById(id);
        existing.setTitle(updatedBook.getTitle());
        existing.setPublicationDate(updatedBook.getPublicationDate());
        if (newAuthorId != null) {
            var newAuthor = authorRepository.findById(newAuthorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + newAuthorId));
            existing.setAuthor(newAuthor);
        }
        return bookRepository.save(existing);
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    public List<Book> findBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Book> findBooksPublishedAfter(LocalDate date) {
        return bookRepository.findByPublicationDateAfter(date);
    }

    public List<Book> findBooksByAuthorId(Long authorId) {
        // Ensure author exists
        if (!authorRepository.existsById(authorId))
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        return bookRepository.findByAuthorId(authorId);
    }
}
