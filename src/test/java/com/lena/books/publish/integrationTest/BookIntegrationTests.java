package com.lena.books.publish.integrationTest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.lena.books.publish.model.entity.BookEntity;
import com.lena.books.publish.model.request.CreateUpdateBookRequest;
import com.lena.books.publish.model.response.BookResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.util.UriComponentsBuilder;

import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ActiveProfiles("test")
class BookIntegrationTests extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM user_roles");
        jdbcTemplate.execute("DELETE FROM books");
        jdbcTemplate.execute("DELETE FROM users");
        jdbcTemplate.execute("DELETE FROM user_sec");

        jdbcTemplate.update("INSERT INTO user_sec (id, username, password) VALUES (1, 'testUser', ?)", passwordEncoder.encode("password"));
        jdbcTemplate.update("INSERT INTO user_sec (id, username, password) VALUES (2, 'otherUser', ?)", passwordEncoder.encode("password2"));
        jdbcTemplate.update("INSERT INTO users (id, author_pseudonym, user_secrets_id) VALUES (1, 'test_author', 1)");
        jdbcTemplate.update("INSERT INTO users (id, author_pseudonym, user_secrets_id) VALUES (2, 'other_author', 2)");

        jdbcTemplate.update("INSERT INTO books (id, title, description, price, author_id) VALUES (10, 'Test_Book_1', 'Description _2', 10.00, 1)");
        jdbcTemplate.update("INSERT INTO books (id, title, description, price, author_id) VALUES (20, 'Test_Book_2', 'Description _2', 20.00, 1)");
        jdbcTemplate.update("INSERT INTO books (id, title, description, price, author_id) VALUES (30, 'Another_book', 'Another_description_3', 15.00, 2)");
    }

    static Stream<Arguments> findBooksByCriteriaArguments() {
        return Stream.of(
                Arguments.of("Test", null, null, Arrays.asList("Test_Book_1", "Test_Book_2")),
                Arguments.of(null, "test_author", null, Arrays.asList("Test_Book_1", "Test_Book_2")),
                Arguments.of(null, null, "15.00", List.of("Another_book")),
                Arguments.of("Test_Book_1", "test_author", null, List.of("Test_Book_1")),
                Arguments.of(null, "other_author", "15.00", List.of("Another_book")),
                Arguments.of("Test_Book_2", "test_author", "20.00", List.of("Test_Book_2")),
                Arguments.of("Unknown", null, null, Collections.emptyList()),
                Arguments.of(null, "Unknown", null, Collections.emptyList()),
                Arguments.of(null, null, "100.00", Collections.emptyList()),
                Arguments.of(null, null, null, Arrays.asList("Test_Book_1", "Test_Book_2", "Another_book"))
        );
    }

    static Stream<Arguments> unpublishBookFailureScenarios() {
        return Stream.of(
                Arguments.of(99L, 404, "Book with id 99 was not found."),
                Arguments.of(30L, 403, "It is not allowed to remove the book of other publishers.")
        );
    }

    @ParameterizedTest
    @MethodSource("findBooksByCriteriaArguments")
    @DisplayName("Given different criteria via endpoint, expect the correct books in the response")
    void getAllBooks_withCriteria_returnsExpectedBooks(String title, String author, String price, List<String> expectedBookTitles) throws Exception {
        // Arrange
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString("/books");
        if (title != null) builder.queryParam("title", title);
        if (author != null) builder.queryParam("author", author);
        if (price != null) builder.queryParam("price", price);

        // Act & Assert
        final var mvcResult = mockMvc.perform(get(builder.toUriString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        final var responseBody = mvcResult.getResponse().getContentAsString();
        final List<BookResponse> actualBooks = objectMapper.readValue(responseBody, new TypeReference<List<BookResponse>>() {});
        List<String> actualBookTitles = actualBooks.stream()
                .map(BookResponse::getTitle)
                .toList();

        // Assert
        assertThat(actualBookTitles).containsExactlyInAnyOrderElementsOf(expectedBookTitles);
    }

    @Test
    @DisplayName("Given an invalid format of a price parameter, expect the exception to be thrown")
    void testGetAllBooks_invalidPriceFormat_returnsBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/books?price=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString(
                        "Invalid format for parameter: price")));
    }


    @Test
    @DisplayName("Given existing book, expect success")
    void testGetBookById_Success() throws Exception {
        //Arrange
        long bookId = 10L;

        // Act & Assert
        mockMvc.perform(get("/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Test_Book_1"))
                .andExpect(jsonPath("$.price").value(10.00))
                .andExpect(jsonPath("$.author").value("test_author"));
    }

    @Test
    @DisplayName("Given non-existing book id, expect ResourceNotFoundException to be thrown")
    void testGetBookById_NonExistingBook() throws Exception {
        //Arrange
        long bookId = 99L;

        // Act & Assert
        mockMvc.perform(get("/books/" + bookId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Book with id 99 was not found."));
    }

    @Test
    @DisplayName("Given authenticated user, expect only this users books to be returned")
    @WithMockUser(username = "testUser")
    void testGetBooksForCurrentUser_Success() throws Exception {
        //Act & Assert
        mockMvc.perform(MockMvcRequestBuilders.get("/books/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].author", everyItem(is("test_author"))));
    }

    @Test
    @DisplayName("Given an existing book of an authenticated user, expect success")
    @WithMockUser(username = "testUser")
    void testGetBookByIdForCurrentUser_success() throws Exception {
        //Arrange
        final long bookId = 10L;

        // Act & Assert
        mockMvc.perform(get("/books/me/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test_Book_1"))
                .andExpect(jsonPath("$.author").value("test_author"));
    }

    @Test
    @DisplayName("Given non existing book of an authenticated user, expect ResourceNotFoundException to be thrown")
    @WithMockUser(username = "testUser")
    void testGetBookByIdForCurrentUser_nonExistingBook() throws Exception {
        //Arrange
        final long bookId = 99L;

        // Act & Assert
        mockMvc.perform(get("/books/me/" + bookId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Book with id 99 was not found."));
    }

    @Test
    @DisplayName("Given valid publish request, expect success")
    @WithMockUser(username = "testUser")
    void testPublish_success() throws Exception {
        //Arrange
        final var bookToPublish = prepareNewBook();

        //Act & Assert
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookToPublish)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New book"))
                .andExpect(jsonPath("$.author").value("test_author"));
    }

    @Test
    @DisplayName("User with non-publisher role is not allowed to publish a book")
    @WithMockUser(username = "testUser", roles = "NONPUBLISHER")
    void testPublish_wrongRoleUser() throws Exception {
        //Arrange
        final var bookToPublish = prepareNewBook();

        //Act & Assert
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookToPublish)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access Denied: You don't have permission to access this resource."));
    }


    @Test
    @DisplayName("Given valid update request, expect success")
    @WithMockUser(username = "testUser")
    void testUpdateBook_success() throws Exception {
        //Arrange
        final var newBookValues = prepareBookUpdateRequest();
        final long bookId = 10L;

        //Act & Assert
        mockMvc.perform(put("/books/" + bookId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBookValues)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"));
    }

    @Test
    @DisplayName("Given update request for non-existing book, expect exception to be thrown")
    @WithMockUser(username = "testUser")
    void testUpdateBook_nonExistingBook() throws Exception {
        //Arrange
        final var newBookValues = prepareBookUpdateRequest();
        final var bookId = 99L;

        //Act & Assert
        mockMvc.perform(put("/books/" + bookId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBookValues)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Book with id 99 was not found."));
    }

    @Test
    @DisplayName("Given update request for another users book, expect exception to be thrown")
    @WithMockUser(username = "testUser")
    void testUpdateBook_anotherUsersBook() throws Exception {
        //Arrange
        final var newBookValues = prepareBookUpdateRequest();
        final var bookId = 30L;

        //Act & Assert
        mockMvc.perform(put("/books/" + bookId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBookValues)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("It is not allowed to update the book of other publishers."));

    }

    @Test
    @DisplayName("Given existing book id, expect it to be deleted")
    @WithMockUser(username = "testUser")
    void testUnpublish_success() throws Exception {
        //Arrange
        final long bookId = 20L;

        //Act & Assert
        mockMvc.perform(delete("/books/" + bookId))
                .andExpect(status().isOk());
        mockMvc.perform(get("/books"))
                .andExpect(jsonPath("$[*].id", not(hasItem(20))));
    }

    @ParameterizedTest
    @MethodSource("unpublishBookFailureScenarios")
    @DisplayName("Given book id {0}, expect status code {1} and message: {2}")
    @WithMockUser(username = "testUser")
    void testUnpublish_differentFailureScenarios(
            final long bookId, final int expectedStatus, final String expectedMessage) throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/books/" + bookId))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().string(expectedMessage));
    }

    @Test
    @DisplayName("Given call with no specified Content-Type header, expect JSON response by default")
    void testGetAllBooks_returnsJsonByDefault() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Given call with application/xml Content-Type header , expect XML as a response")
    void testGetAllBooks_returnsXmlWhenRequested() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/books").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_XML));
    }

    private BookEntity prepareNewBook() {
        return BookEntity.builder()
                .title("New book")
                .description("The very new one of testUser")
                .price(BigDecimal.valueOf(12.36))
                .build();
    }

    private CreateUpdateBookRequest prepareBookUpdateRequest() {
        return CreateUpdateBookRequest.builder()
                .title("Updated title")
                .description("Updated book description")
                .author("test_author")
                .build();
    }
}
