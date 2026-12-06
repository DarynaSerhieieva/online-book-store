package online.book.store.repository.book.spec;

import online.book.store.model.Book;
import online.book.store.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class IsbnSpecificationProvider implements SpecificationProvider<Book> {
    private static final String SEARCH_FIELD = "isbn";

    @Override
    public String getKey() {
        return SEARCH_FIELD;
    }

    @Override
    public Specification<Book> getSpecification(Object params) {
        String isbn = (String) params;

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get(SEARCH_FIELD), isbn);
    }
}
