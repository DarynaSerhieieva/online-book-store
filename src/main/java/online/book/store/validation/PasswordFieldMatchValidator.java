package online.book.store.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Objects;
import online.book.store.dto.user.UserRegistrationRequestDto;

public class PasswordFieldMatchValidator implements
        ConstraintValidator<FieldMatch, UserRegistrationRequestDto> {

    @Override
    public boolean isValid(UserRegistrationRequestDto value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        String password = value.password();
        String repeatPassword = value.repeatPassword();

        if (password == null || repeatPassword == null) {
            return true;
        }

        return Objects.equals(password, repeatPassword);
    }
}
