package com.lena.books.publish.security.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthRequest {
    private String authorPseudonym;
    private String username;
    private String password;
}
