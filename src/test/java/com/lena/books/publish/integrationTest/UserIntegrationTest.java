package com.lena.books.publish.integrationTest;

import com.lena.books.publish.model.entity.UserEntity;
import com.lena.books.publish.model.entity.UserSecretsEntity;
import com.lena.books.publish.model.enums.UserRole;
import com.lena.books.publish.model.request.UserRegisterRequest;
import com.lena.books.publish.repository.BookRepository;
import com.lena.books.publish.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserIntegrationTest extends IntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Given valid user register request, expect success")
    void testRegisterUser_Success() throws Exception {
        //Arrange
        final var request = createRegisterRequest();

        //Act & Assert
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("successfully registered")));
    }

    @Test
    @DisplayName("Given existing username, expect conflict message to be returned")
    void testRegisterUser_ExistingUsername( ) throws Exception {
        //Arrange
        final var request = createRegisterRequest();
        var existingUser = createExistingUser("AnotherAuthor", request.getUsername());
        userRepository.save(existingUser);

        //Act & Assert
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Username already exists")));
    }

    @Test
    @DisplayName("Given existing author pseudonym, expect conflict message to be returned")
    void testRegisterUser_ExistingAuthorPseudonym( ) throws Exception {
        //Arrange
        final var request = createRegisterRequest();
        var existingUser = createExistingUser(request.getAuthorPseudonym(), "anotherusername");
        userRepository.save(existingUser);

        //Act & Assert
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Author pseudonym already exists")));
    }

    @Test
    @WithMockUser(username = "testUser", roles = "ADMIN")
    @DisplayName("Given existing user, expect to add a new role to it successfully")
    void testAddUserRole_expectSuccess () throws Exception {
        //Arrange
        final var existingUser = createExistingUser("testPseud", "testUsername");
        final var userId = userRepository.save(existingUser).getId();

        //Act
        mockMvc.perform(put("/users/{id}/roles", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(UserRole.NONPUBLISHER)))
                .andExpect(status().isOk());

        final var updatedUser = userRepository.findById(userId).orElseThrow();
        assertTrue(updatedUser.getRoles().contains(UserRole.NONPUBLISHER), "User should have the new role");
    }

    @Test
    @WithMockUser(username = "testUser", roles = "USER")
    @DisplayName("Given existing user, expect non admin user not to be able to perform")
    void testAddUserRole_expectsForbidden () throws Exception {
        //Arrange
        final var existingUser = createExistingUser("testPseud", "testUsername");
        final var userId = userRepository.save(existingUser).getId();

        //Act
        mockMvc.perform(put("/users/{id}/roles", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(UserRole.NONPUBLISHER)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access Denied: You don't have permission to access this resource."));

        final var updatedUser = userRepository.findById(userId).orElseThrow();
        assertFalse(updatedUser.getRoles().contains(UserRole.NONPUBLISHER), "User should not have the new role");
    }

    private UserRegisterRequest createRegisterRequest() {
        return UserRegisterRequest.builder()
                .authorPseudonym("testUser")
                .username("testusername")
                .password("testpass")
                .build();
    }

    private UserEntity createExistingUser(final String pseudonym, final String username) {
        return UserEntity.builder()
                .authorPseudonym(pseudonym)
                .sec(UserSecretsEntity.builder()
                        .username(username)
                        .password(passwordEncoder.encode("pass"))
                        .build())
                .roles(Set.of(UserRole.USER))
                .build();
    }
}

