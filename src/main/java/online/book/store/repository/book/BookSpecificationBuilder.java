package online.book.store.repository.book;

import lombok.RequiredArgsConstructor;
import online.book.store.dto.book.BookSearchParametersDto;
import online.book.store.model.Book;
import online.book.store.repository.SpecificationBuilder;
import online.book.store.repository.SpecificationProviderManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BookSpecificationBuilder implements SpecificationBuilder<Book> {
    private static final String TITLE = "title";
    private static final String AUTHOR = "author";
    private static final String ISBN = "isbn";
    private static final String FROM_PRICE = "from_price";
    private static final String TO_PRICE = "to_price";
    private static final String CATEGORY = "category";

    private final SpecificationProviderManager<Book> bookSpecificationProviderManager;

    @Override
    public Specification<Book> build(BookSearchParametersDto searchParameters) {
        Specification<Book> spec = Specification.unrestricted();
        if (searchParameters.title() != null && !searchParameters.title().isEmpty()) {
            spec = spec.and(
                    bookSpecificationProviderManager
                            .getSpecificationProvider(TITLE)
                            .getSpecification(searchParameters.title())
            );
        }
        if (searchParameters.author() != null && searchParameters.author().length > 0) {
            spec = spec.and(
                    bookSpecificationProviderManager
                            .getSpecificationProvider(AUTHOR)
                            .getSpecification(searchParameters.author())
            );
        }
        if (searchParameters.isbn() != null && !searchParameters.isbn().isEmpty()) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider(ISBN)
                    .getSpecification(searchParameters.isbn())
            );
        }
        if (searchParameters.fromPrice() != null) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider(FROM_PRICE)
                    .getSpecification(searchParameters.fromPrice())
            );
        }
        if (searchParameters.toPrice() != null) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider(TO_PRICE)
                    .getSpecification(searchParameters.toPrice())
            );
        }
        if (searchParameters.category() != null) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider(CATEGORY)
                    .getSpecification(searchParameters.category())
            );
        }

        return spec;
    }
}
