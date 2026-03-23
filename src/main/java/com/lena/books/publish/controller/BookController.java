package com.lena.books.publish.controller;

import com.lena.books.publish.model.request.CreateUpdateBookRequest;
import com.lena.books.publish.model.response.BookResponse;
import com.lena.books.publish.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<BookResponse>> getAllBooks(
            @RequestParam(value = "title", required = false) final String title,
            @RequestParam(value = "author", required = false) final String author,
            @RequestParam(value = "price", required = false) final BigDecimal price) {

        final var books = bookService.findAllBooksByCriteria(title, author, price);
        return ResponseEntity.ok(books);
    }

    @GetMapping(value = "/{id}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<BookResponse> getBookById(@PathVariable final Long id) {
        final var book = bookService.findBookById(id);
        return ResponseEntity.ok(book);
    }

    @GetMapping(value = "/me", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<BookResponse>> getBooksForCurrentUser(Authentication authentication) {
        final var username = authentication.getName();
        List<BookResponse> userBooks = bookService.findBooksByUsername(username);
        return ResponseEntity.ok(userBooks);
    }

    @GetMapping(value = "/me/{id}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<BookResponse> getBookByIdForCurrentUser(
            final Authentication authentication, @PathVariable final Long id) {
        final var book = bookService.findBooksByUsernameAndId(authentication.getName(), id);
        return ResponseEntity.ok(book);
    }

    @PostMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    @PreAuthorize("!hasRole('NONPUBLISHER')")
    public ResponseEntity<BookResponse> publishBook(
            final Authentication authentication, @RequestBody final CreateUpdateBookRequest book) {
        final var username = authentication.getName();
        final var publishedBook = bookService.publish(book, username);
        return ResponseEntity.ok(publishedBook);
    }

    @PutMapping(value="/{id}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<BookResponse> updateBook (final Authentication authentication,
                                                    @PathVariable Long id, @RequestBody final CreateUpdateBookRequest book) {
        final var userName = authentication.getName();
        final var updatedBook = bookService.update(id, book, userName);
        return ResponseEntity.ok(updatedBook);
    }

    @DeleteMapping(value="/{id}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<String> unpublish(final Authentication authentication, @PathVariable final Long id) {
        final var userName = authentication.getName();
        return ResponseEntity.ok(bookService.delete(id, userName));
    }
}
