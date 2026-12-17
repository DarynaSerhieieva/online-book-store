package online.book.store.dto.book;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import online.book.store.validation.ValidPriceRange;

@ValidPriceRange
public record BookSearchParametersDto(
        String title,
        String[] author,
        String isbn,
        @DecimalMin("0.0")
        BigDecimal fromPrice,
        @DecimalMin("0.0")
        BigDecimal toPrice,
        String category
) {}
