package com.lena.books.publish.integrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lena.books.publish.security.auth.jwt.JwtUtil;
import com.lena.books.publish.security.auth.AuthRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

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
        assertTrue(jwtUtil.validateToken(response, userDetails));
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
                .andExpect(status().isUnauthorized());

    }

    private AuthRequest createLoginRequest(final String username, final String password) {
        return AuthRequest.builder()
                .username(username)
                .password(password)
                .build();
    }

    private UserDetails fromAuthRequest(AuthRequest request) {
        return User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .roles("USER")
                .build();
    }
}