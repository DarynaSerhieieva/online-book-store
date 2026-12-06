package online.book.store.service;

import java.util.List;
import online.book.store.dto.BookDto;
import online.book.store.dto.BookSearchParametersDto;
import online.book.store.dto.CreateBookRequestDto;
import online.book.store.dto.UpdateBookRequestDto;

public interface BookService {
    BookDto save(CreateBookRequestDto bookDto);

    BookDto findById(Long id);

    List<BookDto> findAll();

    void deleteById(Long id);

    BookDto update(UpdateBookRequestDto bookDto, Long id);

    List<BookDto> search(BookSearchParametersDto params);
}
