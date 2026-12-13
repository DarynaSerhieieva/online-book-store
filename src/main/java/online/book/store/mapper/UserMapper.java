package online.book.store.mapper;

import online.book.store.config.MapperConfig;
import online.book.store.dto.user.UserRegistrationRequestDto;
import online.book.store.dto.user.UserResponseDto;
import online.book.store.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface UserMapper {
    UserResponseDto toDto(User user);

    @Mapping(target = "roles", ignore = true)
    User toModel(UserRegistrationRequestDto requestDto);
}
