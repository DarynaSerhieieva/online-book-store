package online.book.store.model;

import java.math.BigDecimal;

public record BookSearchParameters(
        String title,
        String[] author,
        String isbn,
        BigDecimal fromPrice,
        BigDecimal toPrice
) {}
