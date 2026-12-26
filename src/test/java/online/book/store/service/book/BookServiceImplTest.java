package online.book.store.service.book;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import online.book.store.dto.book.BookDto;
import online.book.store.dto.book.BookDtoWithoutCategoryIds;
import online.book.store.dto.book.CreateBookRequestDto;
import online.book.store.dto.book.UpdateBookRequestDto;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.BookMapper;
import online.book.store.model.Book;
import online.book.store.model.Category;
import online.book.store.repository.book.BookRepository;
import online.book.store.service.category.CategoryService;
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
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CategoryService categoryService;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    @DisplayName("Should return BookDto after successfully saving a book")
    void save_WithValidRequestBody_ShouldReturnBookDto() {
        //Given
        CreateBookRequestDto requestDto = new CreateBookRequestDto(
                "Harry Potter and the Philosopher's Stone",
                "J. K. Rowling",
                "978-0590353403",
                BigDecimal.valueOf(56.7),
                "Description",
                "some_img",
                List.of(1L)
        );

        Category category1 = new Category();
        category1.setId(1L);
        Set<Category> categories = Set.of(category1);

        Book book = new Book();
        book.setTitle(requestDto.title());
        book.setAuthor(requestDto.author());
        book.setIsbn(requestDto.isbn());
        book.setPrice(requestDto.price());
        book.setDescription(requestDto.description());
        book.setCoverImage(requestDto.coverImage());

        BookDto expected = new BookDto();
        expected.setTitle(requestDto.title());
        expected.setAuthor(requestDto.author());
        expected.setIsbn(requestDto.isbn());
        expected.setPrice(requestDto.price());
        expected.setDescription(requestDto.description());
        expected.setCoverImage(requestDto.coverImage());
        expected.setCategories(requestDto.categoryIds());


        when(bookMapper.toModel(requestDto)).thenReturn(book);
        when(categoryService.getCategoriesByIds(requestDto.categoryIds()))
                .thenReturn(categories);
        when(bookRepository.save(book)).thenReturn(book);
        when(bookMapper.toDto(book)).thenReturn(expected);

        //When
        BookDto actual = bookService.save(requestDto);

        //Then
        assertEquals(expected, actual);
        assertEquals(categories, book.getCategories());

        verify(categoryService, times(1)).getCategoriesByIds(requestDto.categoryIds());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    @DisplayName("Should return BookDto when book exists")
    void findById_WithValidBookId_ShouldReturnBookDto() {
        //Given
        Long id = 1L;
        Book book = new Book();
        book.setId(id);
        BookDto expected = new BookDto();

        when(bookRepository.findById(id)).thenReturn(Optional.of(book));
        when(bookMapper.toDto(book)).thenReturn(expected);

        //When
        BookDto actual = bookService.findById(id);

        //Then
        assertEquals(expected, actual);
        verify(bookRepository, times(1)).findById(id);
        verify(bookMapper, times(1)).toDto(book);
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when book does not exist")
    void findById_WithInvalidBookId_ShouldThrowException() {
        //Given
        Long id = 999L;

        when(bookRepository.findById(id)).thenReturn(Optional.empty());

        //When
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> bookService.findById(id)
        );

        //Then
        String expected = "Can't find book by id: " + id;
        String actual = exception.getMessage();
        assertEquals(expected, actual);

        verify(bookRepository, times(1)).findById(id);
        verifyNoInteractions(bookMapper);
    }

    @Test
    @DisplayName("Should return a Page<BookDto> with all books")
    void findAll_Valid_ShouldReturnPage() {
        //Given
        Pageable pageable = PageRequest.of(0, 10);
        Book book1 = new Book();
        book1.setId(1L);

        Book book2 = new Book();
        book2.setId(2L);

        List<Book> books = List.of(book1, book2);

        Page<Book> bookPage = new PageImpl<>(books, pageable, books.size());

        BookDto bookDto1 = new BookDto();
        bookDto1.setId(1L);

        BookDto bookDto2 = new BookDto();
        bookDto2.setId(2L);

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(bookMapper.toDto(book1)).thenReturn(bookDto1);
        when(bookMapper.toDto(book2)).thenReturn(bookDto2);

        //When
        Page<BookDto> actual = bookService.findAll(pageable);

        // Then
        assertEquals(2, actual.getTotalElements());
        assertEquals(2, actual.getContent().size());
        assertEquals(bookDto1, actual.getContent().get(0));
        assertEquals(bookDto2, actual.getContent().get(1));

        verify(bookRepository, times(1)).findAll(pageable);
        verify(bookMapper, times(1)).toDto(book1);
        verify(bookMapper, times(1)).toDto(book2);
    }

    @Test
    @DisplayName("Should return empty Page<BookDto> without books")
    void findAll_EmptyCategories_ShouldReturnEmptyPage() {
        //Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Book> books = List.of();
        Page<Book> bookPage = new PageImpl<>(books, pageable, 0);

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);

        //When
        Page<BookDto> actual = bookService.findAll(pageable);

        // Then
        assertEquals(0, actual.getTotalElements());
        assertEquals(0, actual.getContent().size());

        verify(bookRepository, times(1)).findAll(pageable);
        verifyNoInteractions(bookMapper);
    }

    @Test
    @DisplayName("Should return BookDto, expected request body and path variable.")
    void update_WithValidRequestBody_ShouldReturnBookDto() {
        //Given
        Long id = 1L;
        UpdateBookRequestDto requestDto = new UpdateBookRequestDto(
                "Harry Potter and the Philosopher's Stone",
                "J. K. Rowling",
                "978-0590353403",
                BigDecimal.valueOf(76.8),
                "Description",
                "some_img",
                List.of(1L)
        );

        Category category1 = new Category();
        category1.setId(1L);
        Set<Category> categories = Set.of(category1);

        Book book = new Book();
        book.setTitle(requestDto.title());
        book.setAuthor(requestDto.author());
        book.setIsbn(requestDto.isbn());
        book.setPrice(requestDto.price());
        book.setDescription(requestDto.description());
        book.setCoverImage(requestDto.coverImage());

        BookDto expected = new BookDto();
        expected.setTitle(requestDto.title());
        expected.setAuthor(requestDto.author());
        expected.setIsbn(requestDto.isbn());
        expected.setPrice(requestDto.price());
        expected.setDescription(requestDto.description());
        expected.setCoverImage(requestDto.coverImage());
        expected.setCategories(requestDto.categoryIds());

        when(bookRepository.findById(id)).thenReturn(Optional.of(book));
        when(categoryService.getCategoriesByIds(requestDto.categoryIds())).thenReturn(categories);
        doNothing().when(bookMapper).updateBookFromDto(requestDto, book);
        when(bookRepository.save(book)).thenReturn(book);
        when(bookMapper.toDto(book)).thenReturn(expected);

        //When
        BookDto actual = bookService.update(requestDto, id);

        //Then
        assertEquals(expected, actual);
        assertEquals(categories, book.getCategories());

        verify(categoryService, times(1)).getCategoriesByIds(requestDto.categoryIds());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException, invalid id for book.")
    void update_InvalidBookId_ShouldThrowException() {
        //Given
        Long id = 999L;

        UpdateBookRequestDto requestDto = new UpdateBookRequestDto(
                "Harry Potter and the Philosopher's Stone",
                "J. K. Rowling",
                "978-0590353403",
                BigDecimal.valueOf(54.9),
                "Description",
                "some_img",
                List.of(1L)
        );

        when(bookRepository.findById(id)).thenReturn(Optional.empty());

        //When

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> bookService.update(requestDto, id)
        );

        //Then
        String expected = "Can't find book by id: " + id;
        String actual = exception.getMessage();

        assertEquals(expected, actual);

        verify(bookRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Should return Page with BookDtoWithoutCategoryIds.")
    void getBooksByCategoryId_WithValidBookCategoryId_ShouldReturnPage() {
        //Given
        Pageable pageable = PageRequest.of(0, 10);
        Long id = 1L;

        Book book = new Book();
        book.setId(1L);

        List<Book> books = List.of(book);
        Page<Book> bookPage = new PageImpl<>(books, pageable, books.size());

        BookDtoWithoutCategoryIds bookDto = new BookDtoWithoutCategoryIds(
                1L,
                "title",
                "author",
                "isbn",
                BigDecimal.valueOf(78.0),
                "description",
                "coverImage"
        );


        when(bookRepository.findAllByCategories_Id(id, pageable)).thenReturn(bookPage);
        when(bookMapper.toDtoWithoutCategories(book)).thenReturn(bookDto);

        //When
        Page<BookDtoWithoutCategoryIds> actual = bookService.getBooksByCategoryId(id, pageable);

        List<BookDtoWithoutCategoryIds> booksDto = List.of(bookDto);
        Page<BookDtoWithoutCategoryIds> expected = new PageImpl<>(booksDto, pageable, booksDto.size());

        //Then
        assertEquals(expected, actual);

        verify(bookRepository, times(1)).findAllByCategories_Id(id, pageable);
    }
}