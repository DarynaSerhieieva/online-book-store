package online.book.store.repository.book;

import lombok.RequiredArgsConstructor;
import online.book.store.model.Book;
import online.book.store.model.BookSearchParameters;
import online.book.store.repository.SpecificationBuilder;
import online.book.store.repository.SpecificationProviderManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BookSpecificationBuilder implements SpecificationBuilder<Book> {
    private final SpecificationProviderManager<Book> bookSpecificationProviderManager;

    @Override
    public Specification<Book> build(BookSearchParameters searchParameters) {
        Specification<Book> spec = Specification.unrestricted();
        if (searchParameters.title() != null && !searchParameters.title().isEmpty()) {
            spec = spec.and(
                    bookSpecificationProviderManager
                            .getSpecificationProvider("title")
                            .getSpecification(searchParameters.title())
            );
        }
        if (searchParameters.author() != null && searchParameters.author().length > 0) {
            spec = spec.and(
                    bookSpecificationProviderManager
                            .getSpecificationProvider("author")
                            .getSpecification(searchParameters.author())
            );
        }
        if (searchParameters.isbn() != null && !searchParameters.isbn().isEmpty()) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider("isbn")
                    .getSpecification(searchParameters.isbn())
            );
        }
        if (searchParameters.fromPrice() != null) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider("from_price")
                    .getSpecification(searchParameters.fromPrice())
            );
        }
        if (searchParameters.toPrice() != null) {
            spec = spec.and(bookSpecificationProviderManager
                    .getSpecificationProvider("to_price")
                    .getSpecification(searchParameters.toPrice())
            );
        }

        return spec;
    }
}
