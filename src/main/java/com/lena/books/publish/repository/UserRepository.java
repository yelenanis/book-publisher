package com.lena.books.publish.repository;

import com.lena.books.publish.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findBySecUsername(String username);
    boolean existsBySecUsername(String username);
    boolean existsByAuthorPseudonym(String authorPseudonym);
}
