package eshopUser.userService.dto.mapper;

import eshopUser.userService.dto.UserDto;
import eshopUser.userService.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserDtoMapper {

    UserDto toDto(User user);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "wishlistProductIds", ignore = true)
    User toEntity(UserDto dto);
}