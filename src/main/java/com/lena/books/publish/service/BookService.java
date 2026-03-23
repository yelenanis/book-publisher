package com.lena.books.publish.service;

import com.lena.books.publish.exception.ActionNotAllowedException;
import com.lena.books.publish.exception.ResourceNotFoundException;
import com.lena.books.publish.model.entity.BookEntity;
import com.lena.books.publish.model.entity.UserEntity;
import com.lena.books.publish.model.request.CreateUpdateBookRequest;
import com.lena.books.publish.model.response.BookResponse;

import com.lena.books.publish.repository.BookRepository;
import com.lena.books.publish.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private static final String BOOK_NOT_FOUND = "Book with id %s was not found.";

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final ModelMapper mapper;

    public List<BookResponse> findAllBooksByCriteria(final String title, final String authorPseudonym, final BigDecimal price) {
        Specification<BookEntity> spec = (root, query, criteriaBuilder) -> {
            var predicates = new ArrayList<>();

            if (title != null && !title.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            if (authorPseudonym != null && !authorPseudonym.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("author").get("authorPseudonym")), "%" + authorPseudonym.toLowerCase() + "%"));
            }

            if (price != null) {
                predicates.add(criteriaBuilder.equal(root.get("price"), price));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        final var books = bookRepository.findAll(spec);
        return books.stream()
                .map(book -> mapper.map(book, BookResponse.class))
                .toList();
    }

    public BookResponse findBookById(final Long id) {
        final var book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND.formatted(id)));
        return mapper.map(book, BookResponse.class);
    }

    public List<BookResponse> findBooksByUsername(final String username) {
        final var books = bookRepository.findByAuthorSecUsername(username);
        return books.stream()
                .map(book -> mapper.map(book, BookResponse.class))
                .toList();
    }

    public BookResponse findBooksByUsernameAndId(final String username, final Long id) {
        final var book = bookRepository.findByIdAndAuthorSecUsername(id,username)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND.formatted(id)));
        return mapper.map(book, BookResponse.class);
    }

    public BookResponse publish(final CreateUpdateBookRequest book, final String userName) {
        final BookEntity toBeSaved = mapper.map(book, BookEntity.class);
        toBeSaved.setAuthor(getAuthenticatedUser(userName));
        final var publishedBook = bookRepository.save(toBeSaved);
        return mapper.map(publishedBook, BookResponse.class);
    }

    public BookResponse update(final Long id, final CreateUpdateBookRequest bookRequest, final String userName) {
        var book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND.formatted(id)));
        if (!userName.equals(book.getAuthor().getSec().getUsername())) {
            throw new ActionNotAllowedException("It is not allowed to update the book of other publishers.");
        }
        mapper.map(bookRequest, book);
        final var updated = bookRepository.save(book);
        return mapper.map(updated, BookResponse.class);
    }

    public String delete(final Long id, final String userName) {
        final var authenticatedUser = getAuthenticatedUser(userName);
        final var book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND.formatted(id)));
        if (!book.getAuthor().getAuthorPseudonym().equals(authenticatedUser.getAuthorPseudonym())) {
            throw new ActionNotAllowedException("It is not allowed to remove the book of other publishers.");
        }
        bookRepository.delete(book);
        return "You have successfully removed your book from our platform.";
    }

    private UserEntity getAuthenticatedUser(final String userName) {
        return userRepository.findBySecUsername(userName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found in the database"));
    }
}
