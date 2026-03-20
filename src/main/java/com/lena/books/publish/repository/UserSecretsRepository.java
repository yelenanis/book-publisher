package com.lena.books.publish.repository;

import com.lena.books.publish.model.entity.UserSecretsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSecretsRepository extends JpaRepository<UserSecretsEntity, Long> {
    Optional<UserSecretsEntity> findByUsername(final String username);
}
