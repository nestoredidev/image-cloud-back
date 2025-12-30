package com.image.upload.permissions.mapper;

import com.image.upload.permissions.dto.PermissionDto;
import com.image.upload.permissions.dto.PermissionUpsertDto;
import com.image.upload.permissions.entity.Permissions;

public class PermissionMapper {

    public static PermissionDto toDto(Permissions permissions) {
        if (permissions == null) {
            return null;
        }
        return PermissionDto.builder()
                .id(permissions.getId())
                .name(permissions.getName())
                .build();

    }

    public static Permissions toEntity(PermissionUpsertDto dto) {
        if (dto == null) {
            return null;
        }
        Permissions permissions = new Permissions();
        permissions.setName(dto.getName());
        return permissions;
    }
}