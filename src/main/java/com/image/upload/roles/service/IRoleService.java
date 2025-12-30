package com.image.upload.roles.service;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.roles.dto.RoleDto;
import com.image.upload.roles.dto.RoleUpsertDto;
import org.springframework.data.domain.Pageable;

public interface IRoleService {
    PageResponse<RoleDto> getAllRoles(Pageable pageable);

    PageResponse<RoleDto> createRole(RoleUpsertDto roleUpsertDto);

    PageResponse<RoleDto> getRoleById(Long id);

    PageResponse<RoleDto> getRoleByName(String name);

    PageResponse<RoleDto> updateRole(Long id, RoleUpsertDto roleUpsertDto);

    PageResponse<String> deleteRole(Long id);
}
