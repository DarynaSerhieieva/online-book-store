package online.book.store.repository.book.spec;

import online.book.store.model.Book;
import online.book.store.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class TitleSpecificationProvider implements SpecificationProvider<Book> {
    private static final String SEARCH_FIELD = "title";

    @Override
    public String getKey() {
        return SEARCH_FIELD;
    }

    @Override
    public Specification<Book> getSpecification(Object params) {
        String title = (String) params;
        return (root,query,criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get(SEARCH_FIELD)),
                        "%" + title.toLowerCase() + "%"
                );
    }
}
