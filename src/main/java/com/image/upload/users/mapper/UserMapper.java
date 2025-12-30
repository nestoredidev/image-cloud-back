package com.image.upload.users.mapper;

import com.image.upload.users.dto.UpsertUserDto;
import com.image.upload.users.dto.UserDto;
import com.image.upload.users.entity.Users;

import java.util.HashSet;

public class UserMapper {

    public static UserDto toDto(Users users) {
        if (users == null) {
            return null;
        }
        return UserDto.builder()
                .id(users.getId())
                .username(users.getUsername())
                .email(users.getEmail())
                .rol(users.getRole().stream().map(role -> role.getName().name()).toList())
                .build();
    }

    Users toEntity(UpsertUserDto dto) {
        if (dto == null) {
            return null;
        }
        Users users = new Users();
        users.setUsername(dto.getUsername());
        users.setEmail(dto.getEmail());
        users.setPassword(dto.getPassword());
        users.setRole(new HashSet<>());
        return users;
    }
}