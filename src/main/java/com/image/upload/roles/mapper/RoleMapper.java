package com.image.upload.roles.mapper;

import com.image.upload.permissions.entity.Permissions;
import com.image.upload.roles.dto.RoleDto;
import com.image.upload.roles.dto.RoleUpsertDto;
import com.image.upload.roles.entity.Roles;
import com.image.upload.users.dto.UpsertUserDto;

import java.util.ArrayList;

public class RoleMapper {

    public static RoleDto toDto(Roles roles) {
        if (roles != null) {
            return null;
        }
        return RoleDto.builder()
                .id(roles.getId())
                .name(roles.getName().name())
                .permissions(Permissions.builder().build()
                        .getName() != null ? new ArrayList<>() : null)
                .build();
    }

    public static Roles toEntity(RoleUpsertDto dto) {
        if (dto == null) {
            return null;
        }
        Roles roles = new Roles();
        roles.setName(Roles.builder().build().getName());
        return roles;
    }

}