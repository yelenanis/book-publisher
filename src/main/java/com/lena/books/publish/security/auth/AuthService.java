package com.lena.books.publish.security.auth;

import com.lena.books.publish.security.auth.jwt.JwtUtil;
import com.lena.books.publish.model.entity.UserSecretsEntity;
import com.lena.books.publish.model.entity.UserEntity;
import com.lena.books.publish.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public String register(final AuthRequest registerRequest) {
        final var user = UserEntity.builder()
                .authorPseudonym(registerRequest.getAuthorPseudonym())
                .sec(createUserSecrets(registerRequest))
                .build();
        try {
            final var registeredUser = userRepository.save(user);
            return "User %s successfully registered.".formatted(registeredUser.getAuthorPseudonym());
        } catch (DataAccessException e) {
            return "Registration failed. Please try again later.";
        }
    }

    private UserSecretsEntity createUserSecrets (final AuthRequest registerRequest) {
        return UserSecretsEntity.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .build();
    }

    public String verify(final AuthRequest loginRequest) {
        //  final var authentication =
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
        return jwtUtil.generateToken(loginRequest.getUsername());
    }
}
