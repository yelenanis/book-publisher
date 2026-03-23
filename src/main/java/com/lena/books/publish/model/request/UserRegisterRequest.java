package com.lena.books.publish.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "User registration/login request payload")
public class UserRegisterRequest {
    @Schema(description = "The public author pseudonym for the user", example = "BookLover123")
    private String authorPseudonym;
    @Schema(description = "Unique username for login", example = "john_doe")
    private String username;
    @Schema(description = "Password for the account", example = "securePassword123")
    private String password;
}
