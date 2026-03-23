package com.lena.books.publish.integrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lena.books.publish.model.entity.BookEntity;
import com.lena.books.publish.model.request.UserRegisterRequest;
import com.lena.books.publish.security.auth.jwt.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegrationTest extends IntegrationTest {

    @MockBean
    private AuthenticationManager authManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("Login with valid credentials, expects to return JWT token")
    void testLogin_success() throws Exception {
        //Arrange
        final var  loginRequest = createLoginRequest("testuser", "testpass");
        final var requestBody = new ObjectMapper().writeValueAsString(loginRequest);
        final var userDetails = fromAuthRequest(loginRequest);

        Authentication mockAuth = Mockito.mock(Authentication.class);
        when(mockAuth.isAuthenticated()).thenReturn(true);
        when(mockAuth.getName()).thenReturn(loginRequest.getUsername());
        when(mockAuth.getPrincipal()).thenReturn(userDetails);
        when(authManager.authenticate(any(Authentication.class))).thenReturn(mockAuth);

        //Act
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn();
        String response = result.getResponse().getContentAsString();

        //Assert
        assertNotNull(response);
        assertTrue(jwtUtil.validateToken(response, loginRequest.getUsername()));
        assertEquals(loginRequest.getUsername(), jwtUtil.extractUserName(response));
    }

    @Test
    @DisplayName("Login with invalid credentials, expect 401-Unauthorized")
    void testLogin_fail() throws Exception {
        //Arrange
        final var  loginRequest = createLoginRequest("testuser", "wrongpass");
        final var requestBody = new ObjectMapper().writeValueAsString(loginRequest);
        when(authManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        //Act
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Login attempt failed. Check if you have provided valid login data."));
    }

    @Test
    @DisplayName("Unauthorized user can not access authorized required endpoint")
    void testPublish_unauthorizedUser() throws Exception {
        //Arrange
        final var bookToPublish = BookEntity.builder().build();

        //Act & Assert
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookToPublish)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Authentication required. Please log in."));
    }

    private UserRegisterRequest createLoginRequest(final String username, final String password) {
        return UserRegisterRequest.builder()
                .username(username)
                .password(password)
                .build();
    }

    private UserDetails fromAuthRequest(UserRegisterRequest request) {
        return User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .roles("USER")
                .build();
    }
}