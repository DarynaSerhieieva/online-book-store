package online.book.store.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import online.book.store.validation.FieldMatch;
import org.hibernate.validator.constraints.Length;

@FieldMatch(message = "Password and confirmation"
        + " password must match.")
public record UserRegistrationRequestDto(
        @NotBlank
        @Email
        String email,

        @NotBlank
        @Length(min = 8, max = 20)
        String password,

        @NotBlank
        @Length(min = 8, max = 20)
        String repeatPassword,

        @NotBlank
        String firstName,

        @NotBlank
        String lastName,
        String shippingAddress
) {}
