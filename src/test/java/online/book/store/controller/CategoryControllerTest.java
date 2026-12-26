package online.book.store.controller;

import online.book.store.dto.category.CategoryDto;
import online.book.store.dto.category.CategoryRequestDto;
import online.book.store.repository.category.CategoryRepository;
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
import tools.jackson.databind.json.JsonMapper;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.apache.commons.lang3.builder.EqualsBuilder.reflectionEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CategoryControllerTest {
    protected static MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private CategoryRepository categoryRepository;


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
                "database/categories/insert-categories.sql"
        );
    }

    @AfterAll
    static void afterAll(
            @Autowired DataSource dataSource
    ) throws SQLException {
        DatabaseTestUtils.executeSqlScript(dataSource,
                "database/categories/delete-all-categories.sql"
        );
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Create a new category")
    @Sql(
            scripts = "classpath:database/categories/delete-thriller-category.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createCategory_ValidRequestBody_Success() throws Exception {
        //Given
        CategoryRequestDto requestDto = new CategoryRequestDto(
                "Thriller",
                "designed to keep you on the edge of your seat through suspense, tension, high stakes, and surprise"
        );

        CategoryDto expected = new CategoryDto(
                5L,
                requestDto.name(),
                requestDto.description()
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When
        MvcResult result = mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andReturn();

        //Then
        CategoryDto actual = jsonMapper.readValue(
                result.getResponse().getContentAsString(),
                CategoryDto.class
        );

        assertNotNull(actual);
        assertNotNull(actual.id());
        reflectionEquals(expected, actual, "id");
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Should not pass validation. Throw exception")
    void createCategory_InvalidRequestBody_ShouldReturnBadRequest() throws Exception {
        //Given
        CategoryRequestDto requestDto = new CategoryRequestDto(
                null,
                null
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When&Then
         mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Get all categories from db.")
    void getAll_Success() throws Exception {
        //Given
        int expected = (int) categoryRepository.count();

        //When&Then
        mockMvc.perform(get("/categories")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(expected));
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Get Category By valid ID.")
    void getCategoryById_ValidId_Success() throws Exception {
        //Given
        Long id = 1L;

        String expected = "horror";

        //When
        MvcResult result = mockMvc.perform(get("/categories/{id}", id))
                .andExpect(status().isOk())
                .andReturn();

        //Then
        CategoryDto actual = jsonMapper.readValue(
                result.getResponse().getContentAsString(),
                CategoryDto.class
        );

        assertNotNull(actual);
        assertEquals(id, actual.id());
        assertEquals(expected, actual.name());
    }

    @WithMockUser(username = "user")
    @Test
    @DisplayName("Should return 404 when category does not exist")
    void getCategoryById_InvalidId_Unsuccess() throws Exception {
        //Given
        Long id = 99L;

        //When&Then
         mockMvc.perform(get("/categories/{id}", id))
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Update category description by id")
    @Sql(
            scripts = "classpath:database/categories/restore-category-description.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateCategory_ValidCategoryIdAddDescription_Success() throws Exception {
        //Given
        Long id = 1L;

        String description = "horror is scary.";

        CategoryRequestDto requestDto = new CategoryRequestDto(
                "horror",
                description
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When
        MvcResult result = mockMvc.perform(put("/categories/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andReturn();

        //Then

        CategoryDto actual = jsonMapper.readValue(
                result.getResponse().getContentAsString(),
                CategoryDto.class
        );

        assertNotNull(actual);
        assertEquals(id, actual.id());
        assertEquals(description, actual.description());
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Update non-existing category")
    void updateCategory_InvalidCategoryId_NotFound() throws Exception {
        //Given
        Long id = 99L;

        String description = "horror is scary.";

        CategoryRequestDto requestDto = new CategoryRequestDto(
                "horror",
                description
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When&Then
         mockMvc.perform(put("/categories/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Update category with null name")
    void updateCategory_NullName_BadRequest() throws Exception {
        //Given
        Long id = 1L;

        String description = "horror is scary.";

        CategoryRequestDto requestDto = new CategoryRequestDto(
                null,
                description
        );

        String jsonRequest = jsonMapper.writeValueAsString(requestDto);

        //When&Then
        mockMvc.perform(put("/categories/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Delete category by id")
    @Sql(
            scripts = "classpath:database/categories/restore-deleted-category.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void deleteCategory_ValidCategoryId_Success() throws Exception {
        //Given
        Long id = 1L;

        int sizeBeforeDeletingCategory = (int) categoryRepository.count();

        //When
        mockMvc.perform(delete("/categories/{id}", id))
                .andExpect(status().isNoContent());

        //Then
        int actual = (int) categoryRepository.count();

        assertEquals(sizeBeforeDeletingCategory - 1, actual);
        assertFalse(categoryRepository.existsById(id));
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    @DisplayName("Delete category by non-existing ID. Nothing should happen.")
    void deleteCategory_InvalidCategoryId_Nothing() throws Exception {
        //Given
        Long id = 99L;

        int expected = (int) categoryRepository.count();

        //When
        mockMvc.perform(delete("/categories/{id}", id))
                .andExpect(status().isNoContent());

        //Then
        int actual = (int) categoryRepository.count();

        assertEquals(expected, actual);
        assertFalse(categoryRepository.existsById(id));
    }
}