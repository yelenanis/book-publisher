package com.lena.books.publish.controller;

import com.lena.books.publish.model.enums.UserRole;
import com.lena.books.publish.model.request.UserRegisterRequest;
import com.lena.books.publish.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private  final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> register (@RequestBody final UserRegisterRequest registerRequest) {
        final var user =  userService.register(registerRequest);
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/roles")
    public ResponseEntity<String> addRole (@PathVariable final Long userId, @RequestBody final UserRole role) {
        userService.addRole(userId, role);
        return ResponseEntity.ok("New role successfully added to the user.");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}/roles")
    public ResponseEntity<String> removeRole (@PathVariable final Long userId, @RequestBody final UserRole role) {
        userService.removeRole(userId, role);
        return ResponseEntity.ok("Role successfully removed from the user.");
    }
}
