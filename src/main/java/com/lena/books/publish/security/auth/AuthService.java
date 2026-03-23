package com.lena.books.publish.security.auth;

import com.lena.books.publish.exception.BadRequestException;
import com.lena.books.publish.model.request.UserRegisterRequest;
import com.lena.books.publish.security.auth.jwt.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public String verify(final UserRegisterRequest loginRequest) {
        try {
            final var authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            final var userDetails = (UserDetails) authentication.getPrincipal();
            return jwtUtil.generateToken(userDetails);
        } catch (BadCredentialsException e) {
            throw new BadRequestException("Login attempt failed. Check if you have provided valid login data.");
        }
    }
}
