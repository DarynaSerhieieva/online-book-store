package online.book.store.repository.book.spec;

import java.util.Arrays;
import online.book.store.model.Book;
import online.book.store.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class AuthorSpecificationProvider implements SpecificationProvider<Book> {
    private static final String SEARCH_FIELD = "author";

    @Override
    public String getKey() {
        return SEARCH_FIELD;
    }

    @Override
    public Specification<Book> getSpecification(Object params) {
        String[] author = (String[]) params;

        return (root, query, criteriaBuilder)
                -> root.get(SEARCH_FIELD).in(Arrays.asList(author));
    }
}
