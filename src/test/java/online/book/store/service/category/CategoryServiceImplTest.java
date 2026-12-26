package online.book.store.service.category;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import online.book.store.dto.category.CategoryDto;
import online.book.store.dto.category.CategoryRequestDto;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.CategoryMapper;
import online.book.store.model.Category;
import online.book.store.repository.category.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {
    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    @DisplayName("Should return a page with categoryDto.")
    void findAll_Valid_ShouldReturnPage() {
        //Given
        Category category1 = new Category();
        category1.setId(1L);
        Category category2 = new Category();
        category2.setId(2L);
        List<Category> categories = List.of(category1, category2);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Category> categoryPage = new PageImpl<Category>(categories, pageable, categories.size());

        CategoryDto categoryDto1 = new CategoryDto(
                1L,
                "name",
                "description"
        );
        CategoryDto categoryDto2 = new CategoryDto(
                2L,
                "name",
                "description"
        );
        List<CategoryDto> categoryDtoList = List.of(categoryDto1, categoryDto2);
        Page<CategoryDto> expected = new PageImpl<>(categoryDtoList, pageable, categoryDtoList.size());

        when(categoryRepository.findAll(pageable)).thenReturn(categoryPage);
        when(categoryMapper.toDto(category1)).thenReturn(categoryDto1);
        when(categoryMapper.toDto(category2)).thenReturn(categoryDto2);

        //When
        Page<CategoryDto> actual = categoryService.findAll(pageable);

        //Then
        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return empty page without categoryDto.")
    void findAll_EmptyCategoriesDb_ShouldReturnEnEmptyPage() {
        //Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Category> categoryPage = new PageImpl<Category>(List.of(), pageable, 0);

        when(categoryRepository.findAll(pageable)).thenReturn(categoryPage);

        //When
        Page<CategoryDto> actual = categoryService.findAll(pageable);


        //Then
        assertEquals(0, actual.getTotalElements());
        assertEquals(0, actual.getNumberOfElements());

        verify(categoryRepository, times(1)).findAll(pageable);
        verifyNoInteractions(categoryMapper);
    }

    @Test
    @DisplayName("Should return category by id")
    void getById_ValidId_ShouldReturnCategoryDto() {
        //Given
        Long id = 1L;

        Category category = new Category();
        category.setId(id);
        category.setName("name");
        category.setDescription("description");

        CategoryDto expected = new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()
        );

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.toDto(category)).thenReturn(expected);

        //When
        CategoryDto actual = categoryService.getById(id);

        //Then
        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findById(id);
        verify(categoryMapper, times(1)).toDto(category);
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException with invalid category id.")
    void getById_InvalidId_ShouldThrowException() {
        //Given
        Long id = 999L;

        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        //When
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> categoryService.getById(id)
        );

        //Then
        String expected = "Can't find category by id: " + id;
        String actual = exception.getMessage();

        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findById(id);
        verifyNoInteractions(categoryMapper);
    }

    @Test
    @DisplayName("Should return CategoryDto. Expected valid request body.")
    void save_ValidRequestBody_ShouldReturnCategoryDto() {
        //Given
        CategoryRequestDto requestDto = new CategoryRequestDto("name", "description");

        Category category = new Category();
        category.setId(1L);
        category.setName(requestDto.name());
        category.setDescription(requestDto.description());

        CategoryDto expected = new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()
        );

        when(categoryMapper.toModel(requestDto)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDto(category)).thenReturn(expected);

        //When
        CategoryDto actual = categoryService.save(requestDto);

        //Then
        assertEquals(expected, actual);

        verify(categoryMapper, times(1)).toModel(requestDto);
        verify(categoryRepository, times(1)).save(category);
        verify(categoryMapper, times(1)).toDto(category);
    }

    @Test
    @DisplayName("Should return CategoryDto. Expected valid request body and valid id")
    void update_WithValidRequestBody_ShouldReturnCategoryDto() {
        //Given
        Long id = 1L;

        CategoryRequestDto requestDto = new CategoryRequestDto("name", "description");

        Category category = new Category();
        category.setId(1L);
        category.setName(requestDto.name());
        category.setDescription(requestDto.description());

        CategoryDto expected = new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()
        );

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        doNothing().when(categoryMapper).updateCategoryFromDto(requestDto, category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toDto(category)).thenReturn(expected);

        //When
        CategoryDto actual = categoryService.update(requestDto, id);

        //Then
        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findById(id);
        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    @DisplayName("Should throw exception. Expected invalid id, but valid request body")
    void update_WithInvalidCategoryId_ShouldThrowException() {
        //Given
        Long id = 999L;

        CategoryRequestDto requestDto = new CategoryRequestDto("name", "description");


        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        //When
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> categoryService.update(requestDto, id)
        );

        //Then
        String expected = "Can't find category by id: " + id;
        String actual = exception.getMessage();

        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findById(id);
        verifyNoInteractions(categoryMapper);
    }

    @Test
    @DisplayName("Should delete category by id")
    void deleteById_WithValidId_ShouldDeleteCategory() {
        // Given
        Long id = 1L;

        // When
        categoryService.deleteById(id);

        // Then
        verify(categoryRepository).deleteById(id);
    }

    @Test
    @DisplayName("Should return a set with categories dto.")
    void getCategoriesByIds_ValidListIds_ShouldReturnSet() {
        //Given
        List<Long> ids = List.of(1L, 2L);

        Category category1 = new Category();
        category1.setId(1L);

        Category category2 = new Category();
        category2.setId(2L);

        List<Category> categories = List.of(category1, category2);

        when(categoryRepository.findAllById(ids)).thenReturn(categories);

        //When
        Set<Category> actual = categoryService.getCategoriesByIds(ids);

        //Then
        assertEquals(new HashSet<>(categories), actual);

        verify(categoryRepository, times(1)).findAllById(ids);
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException, invalid list of ids.")
    void getCategoriesByIds_InvalidListIds_ShouldThrowException() {
        //Given
        List<Long> ids = List.of(998L, 999L);

        Category category1 = new Category();
        category1.setId(1L);

        Category category2 = new Category();
        category2.setId(2L);

        List<Category> categories = List.of(category1, category2);

        when(categoryRepository.findAllById(ids)).thenReturn(List.of());

        //When
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> categoryService.getCategoriesByIds(ids)
        );

        //Then
        String expected = "One or more categories were not found";
        String actual = exception.getMessage();
        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findAllById(ids);
    }
}