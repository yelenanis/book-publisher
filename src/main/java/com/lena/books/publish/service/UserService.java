package com.lena.books.publish.service;

import com.lena.books.publish.exception.DataConflictException;
import com.lena.books.publish.exception.ResourceNotFoundException;
import com.lena.books.publish.model.entity.UserEntity;
import com.lena.books.publish.model.entity.UserSecretsEntity;
import com.lena.books.publish.model.enums.UserRole;
import com.lena.books.publish.model.request.UserRegisterRequest;
import com.lena.books.publish.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final String USER_NOT_FOUND = "Book with id %s was not found.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public String register(final UserRegisterRequest registerRequest) {
        final var user = UserEntity.builder()
                .authorPseudonym(registerRequest.getAuthorPseudonym())
                .sec(createUserSecrets(registerRequest))
                .roles(Set.of(UserRole.USER))
                .build();
        try {
            final var registeredUser = userRepository.save(user);
            return "User %s successfully registered.".formatted(registeredUser.getAuthorPseudonym());
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("user_sec_username_key")) {
                throw new DataConflictException("Registration failed. Username already exists. " +
                        "Please choose a different username.");
            } else if (e.getMessage().contains("users_author_pseudonym_key")) {
                throw new DataConflictException("Registration failed. Author pseudonym already exists. " +
                        "Please choose a different pseudonym.");
            } else {
                throw e;
            }
        } catch (DataAccessException e) {
            return "Registration failed. Please try again later.";
        }
    }

    private UserSecretsEntity createUserSecrets (final UserRegisterRequest registerRequest) {
        return UserSecretsEntity.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .build();
    }

    @Transactional
    public void addRole (final Long userId, final UserRole role) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND.formatted(userId)));
            user.getRoles().add(role);
    }

    @Transactional
    public void removeRole (final Long userId, final UserRole role) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND.formatted(userId)));
        user.getRoles().remove(role);
    }
}

