package online.book.store.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;
import online.book.store.dto.book.BookSearchParametersDto;

public class PriceRangeValidator implements
        ConstraintValidator<ValidPriceRange, BookSearchParametersDto> {

    @Override
    public boolean isValid(BookSearchParametersDto parameters, ConstraintValidatorContext context) {
        if (parameters == null) {
            return true;
        }

        BigDecimal fromPrice = parameters.fromPrice();
        BigDecimal toPrice = parameters.toPrice();

        if (fromPrice == null || toPrice == null) {
            return true;
        }

        return fromPrice.compareTo(toPrice) <= 0;
    }
}
