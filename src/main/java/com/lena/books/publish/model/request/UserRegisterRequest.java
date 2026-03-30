package com.lena.books.publish.model.request;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserRegisterRequest {
    private String authorPseudonym;
    private String username;
    private String password;
}
