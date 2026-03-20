package com.lena.books.publish.repository;

import com.lena.books.publish.model.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long>, JpaSpecificationExecutor<BookEntity> {

    List<BookEntity> findByAuthorSecUsername(String username);
    Optional<BookEntity> findByIdAndAuthorSecUsername(Long id, String username);
}
