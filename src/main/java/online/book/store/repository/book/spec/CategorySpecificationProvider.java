package online.book.store.repository.book.spec;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import online.book.store.model.Book;
import online.book.store.model.Category;
import online.book.store.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class CategorySpecificationProvider implements SpecificationProvider<Book> {
    private static final String SEARCH_FIELD = "categories";
    private static final String NAME = "name";
    private static final String KEY = "category";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public Specification<Book> getSpecification(Object params) {
        String category = params.toString().toLowerCase();

        return (root,query,criteriaBuilder) -> {
            Join<Book, Category> categoryJoin =
                    root.join(SEARCH_FIELD, JoinType.INNER);
            query.distinct(true);

            return criteriaBuilder.like(
                    criteriaBuilder.lower(categoryJoin.get(NAME)),
                    "%" + category + "%"
            );
        };
    }
}
