package eshopUser.userService.dto;

import eshopUser.userService.model.Role;

public record UserDto(
        Integer id,
        String login,
        String name,
        String surname,
        String email,
        String phoneNumber,
        Role role ) {}
