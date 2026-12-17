package online.book.store.service.category;

import java.util.List;
import java.util.Set;
import online.book.store.dto.category.CategoryDto;
import online.book.store.dto.category.CategoryRequestDto;
import online.book.store.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {
    Page<CategoryDto> findAll(Pageable pageable);

    CategoryDto getById(Long id);

    CategoryDto save(CategoryRequestDto categoryDto);

    CategoryDto update(CategoryRequestDto categoryDto, Long id);

    void deleteById(Long id);

    Set<Category> getCategoriesByIds(List<Long> ids);
}
