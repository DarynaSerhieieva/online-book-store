package online.book.store.repository.book.spec;

import java.math.BigDecimal;
import online.book.store.model.Book;
import online.book.store.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class FromPriceSpecificationProvider implements SpecificationProvider<Book> {
    private static final String SEARCH_FIELD = "from_price";

    @Override
    public String getKey() {
        return SEARCH_FIELD;
    }

    @Override
    public Specification<Book> getSpecification(Object params) {
        BigDecimal fromPrice = (BigDecimal) params;
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(root.get("price"), fromPrice)
            );
    }
}
