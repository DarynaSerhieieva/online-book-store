package online.book.store.repository.book.spec;

import java.math.BigDecimal;
import online.book.store.model.Book;
import online.book.store.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class ToPriceSpecificationProvider implements SpecificationProvider<Book> {
    private static final String KEY_FIELD = "to_price";
    private static final String SEARCH_FIELD = "price";

    @Override
    public String getKey() {
        return KEY_FIELD;
    }

    @Override
    public Specification<Book> getSpecification(Object params) {
        BigDecimal toPrice = (BigDecimal) params;

        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(root.get(SEARCH_FIELD), toPrice)
            );
    }
}
