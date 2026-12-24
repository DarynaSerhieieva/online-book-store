package online.book.store.controller;

import static org.apache.commons.lang3.builder.EqualsBuilder.reflectionEquals;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import online.book.store.dto.book.BookDto;
import online.book.store.dto.book.CreateBookRequestDto;
import online.book.store.dto.book.UpdateBookRequestDto;
import online.book.store.repository.book.BookRepository;
import online.book.store.utils.DatabaseTestUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookControllerTest {
    protected static MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private BookRepository bookRepository;

    @BeforeAll
    static void beforeAll(
            @Autowired DataSource dataSource,
            @Autowired WebApplicationContext applicationContext
    ) throws SQLException {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();
        DatabaseTestUtils.executeSqlScript(dataSource,
                "database/categories/insert-categories.sql",
                "database/books/insert-books.sql",
                "database/bookscategories/insert-books-categories.sql"
        );
    }

    @AfterAll
    static void afterAll(
            @Autowired DataSource dataSource
    ) throws SQLException {
        DatabaseTestUtils.executeSqlScript(dataSource,
                "database/bookscategories/delete-books-categories.sql",
                "database/books/delete-all-books.sql",
                "database/categories/delete-all-categories.sql"
        );
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("Create a new book.")
    @Sql(
            scripts = "classpath:database/books/delete-kolobok-book.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createBook_ValidRequestDto_Success() throws Exception {
        //Given
        CreateBookRequestDto requestDto = new CreateBookRequestDto(
                "kolobok",
                "author",
                "isbn",
                BigDecimal.valueOf(34.8),
                "description",
                "coverImage",
                List.of(1L, 2L)
        );

        BookDto expected = new BookDto();
        expected.setTitle(requestDto.title());
        expected.setAuthor(requestDto.author());
        expected.setIsbn(requestDto.isbn());
        expected.setPrice(requestDto.price());
        expected.setDescription(requestDto.description());
        expected.setCoverImage(requestDto.coverImage());
        expected.setCategories(requestDto.categoryIds());

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When
        MvcResult result = mockMvc.perform(post("/books")
                .content(jsonRequest)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn();

        //Then
        BookDto actual = jsonMapper.readValue(
                result.getResponse().getContentAsString(),
                BookDto.class
        );

        assertNotNull(actual);
        assertNotNull(actual.getId());
        reflectionEquals(expected, actual, "id");
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("Should not pass validation. Throw exception")
    void createBook_WithNullTitle_ShouldReturnBadRequest() throws Exception {
        //Given
        CreateBookRequestDto requestDto = new CreateBookRequestDto(
                null,
                "author",
                "isbn",
                BigDecimal.valueOf(34.8),
                "description",
                "coverImage",
                List.of(1L, 2L)
        );


        String jsonRequest = jsonMapper.writeValueAsString(requestDto);
        long initialBooksTableSize = bookRepository.count();

        //When
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isArray())
                .andExpect(jsonPath("$.error", hasItem("title must not be blank")));

        //Then
        assertEquals(initialBooksTableSize, bookRepository.count());
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Get book by id.")
    void getBookById_ValidId_Success() throws Exception {
        //Given

        Long id = 1L;

        //When
        MvcResult result = mockMvc.perform(get("/books/{id}", id))
                .andExpect(status().isOk())
                .andReturn();

        BookDto actual = jsonMapper.readValue(
                result.getResponse().getContentAsString(),
                BookDto.class
        );

        //Then
        assertEquals(id, actual.getId());
        assertEquals("1984", actual.getTitle());
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Should return 404 when book does not exist")
    void getBookById_InvalidId_Unsuccess() throws Exception {
        //Given
        Long id = 70L;

        //When&Then
        mockMvc.perform(get("/books/{id}", id))
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Get all books from db")
    void getAll_Success() throws Exception {
        // Given
        int expectedBooksCount = (int) bookRepository.count();


        //When&Then
        mockMvc.perform(get("/books")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(expectedBooksCount));
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Search books by title.")
    void searchBooks_ByExistingTitle_Success() throws Exception {
        //Given
        String title = "Harry";

        //When
        MvcResult result = mockMvc.perform(get("/books/search")
                        .param("page", "0")
                        .param("size", "10")
                        .param("title", title))
                .andExpect(status().isOk())
                .andReturn();

        //Then
        JsonNode response = jsonMapper.readTree(result.getResponse().getContentAsString());

        List<BookDto> actual = jsonMapper.convertValue(
                response.get("content"),
                new TypeReference<>() {}
        );

        assertEquals(1, actual.size());
        assertEquals("Harry Potter", actual.get(0).getTitle());
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Search books by from price.")
    void searchBooks_ByFromPrice_Success() throws Exception {
        //Given
        String price = "40";

        //When
        MvcResult result = mockMvc.perform(get("/books/search")
                        .param("page", "0")
                        .param("size", "10")
                        .param("fromPrice", price))
                .andExpect(status().isOk())
                .andReturn();

        //Then
        JsonNode response = jsonMapper.readTree(result.getResponse().getContentAsString());

        List<BookDto> actual = jsonMapper.convertValue(
                response.get("content"),
                new TypeReference<>() {}
        );

        assertEquals(1, actual.size());
        assertTrue(actual.get(0).getPrice().compareTo(BigDecimal.valueOf(40)) > 0);
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Search books by from price to price.")
    void searchBooks_ByFromPriceToPrice_Success() throws Exception {
        //Given
        String fromPrice = "10";
        String toPrice = "50";

        //When
        MvcResult result = mockMvc.perform(get("/books/search")
                        .param("page", "0")
                        .param("size", "10")
                        .param("fromPrice", fromPrice)
                        .param("toPrice", toPrice))
                .andExpect(status().isOk())
                .andReturn();

        //Then
        JsonNode response = jsonMapper.readTree(result.getResponse().getContentAsString());

        List<BookDto> actual = jsonMapper.convertValue(
                response.get("content"),
                new TypeReference<>() {}
        );

        BigDecimal minPrice = new BigDecimal(fromPrice);
        BigDecimal maxPrice = new BigDecimal(toPrice);

        assertEquals(2, actual.size());
        assertTrue(actual.stream().allMatch( book ->
                book.getPrice().compareTo(minPrice) >= 0
                && book.getPrice().compareTo(maxPrice) <= 0
        ));
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Delete book by existing id")
    @Sql(
            scripts = "classpath:database/books/restore-deleted-book.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void delete_ValidBookId_Success() throws Exception {
        //Given
        Long id = 1L;
        int sizeBeforeDeletingBook = (int) bookRepository.count();

        //When
        mockMvc.perform(delete("/books/{id}", id))
                .andExpect(status().isNoContent());

        //Then
        int actual = (int) bookRepository.count();
        assertEquals(sizeBeforeDeletingBook - 1 , actual);
        assertFalse(bookRepository.existsById(id));
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Delete book by non-existing ID. Nothing should happen.")
    void delete_InvalidBookId_Nothing() throws Exception {
        //Given
        Long id = 99L;
        int expected = (int) bookRepository.count();

        //When
        mockMvc.perform(delete("/books/{id}", id))
                .andExpect(status().isNoContent());

        //Then
        int actual = (int) bookRepository.count();
        assertEquals(expected , actual);
        assertFalse(bookRepository.existsById(id));
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Update book by id and correct request body. Add description.")
    @Sql(
            scripts = "classpath:database/books/restore-book-description.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateBookById_ValidBookIdAddDescription_Success() throws Exception {
        //Given
        Long id = 1L;
        String expected = "follows a low-ranking citizen trying to hold onto truth and freedom under total authoritarian control.";
        UpdateBookRequestDto updateBookRequestDto = new UpdateBookRequestDto(
                "1984",
                "George Orwell",
                "9780451524935",
                BigDecimal.valueOf(19.99),
                expected,
                null,
                List.of(2L, 3L)
        );

        String jsonRequest = jsonMapper.writeValueAsString(updateBookRequestDto);

        //When
        MvcResult result = mockMvc.perform(put("/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andReturn();

        //Then
        BookDto actual = jsonMapper.readValue(
                result.getResponse().getContentAsString(),
                BookDto.class
        );

        assertEquals(id, actual.getId());
        assertEquals(expected, actual.getDescription());
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Update non-existing book")
    void updateBookById_InvalidId_NotFound() throws Exception {
        //Given
        Long id = 99L;

        String expected = "follows a low-ranking citizen trying to hold onto truth and freedom under total authoritarian control.";
        UpdateBookRequestDto requestDto = new UpdateBookRequestDto(
                "1984",
                "George Orwell",
                "9780451524935",
                BigDecimal.valueOf(19.99),
                expected,
                null,
                List.of(2L, 3L)
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When&Then

        mockMvc.perform(put("/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound());
    }


    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Update book with null title")
    void updateBookById_NullTitle_BadRequest() throws Exception {
        // Given
        Long id = 1L;
        UpdateBookRequestDto requestDto = new UpdateBookRequestDto(
                null,
                "George Orwell",
                "9780451524935",
                BigDecimal.valueOf(19.99),
                "Description",
                null,
                List.of(2L, 3L)
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        // When & Then
        mockMvc.perform(put("/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }
}