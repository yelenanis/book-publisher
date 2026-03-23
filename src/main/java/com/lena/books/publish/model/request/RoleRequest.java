package com.lena.books.publish.model.request;

import com.lena.books.publish.model.enums.UserRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class RoleRequest {
    @NotNull
    private UserRole role;
}
