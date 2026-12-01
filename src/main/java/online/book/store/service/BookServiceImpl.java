package online.book.store.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.BookDto;
import online.book.store.dto.CreateBookRequestDto;
import online.book.store.dto.UpdateBookRequestDto;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.BookMappers;
import online.book.store.model.Book;
import online.book.store.repository.BookRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final BookMappers bookMappers;

    @Override
    public BookDto save(CreateBookRequestDto bookDto) {
        Book book = bookRepository.save(bookMappers.toModel(bookDto));
        return bookMappers.toDto(book);
    }

    @Override
    public BookDto findById(Long id) {
        return bookMappers.toDto(getBookOrThrow(id));
    }

    @Override
    public List<BookDto> findAll() {
        return bookRepository.findAll().stream()
                .map(bookMappers::toDto)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    @Override
    public BookDto update(UpdateBookRequestDto bookDto, Long id) {
        Book book = getBookOrThrow(id);
        bookMappers.updateBookFromDto(bookDto, book);
        return bookMappers.toDto(bookRepository.save(book));
    }

    private Book getBookOrThrow(Long id) {
        return bookRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Can't find book by id: " + id)
        );
    }
}
