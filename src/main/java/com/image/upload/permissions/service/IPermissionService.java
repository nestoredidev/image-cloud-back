package com.image.upload.permissions.service;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.permissions.dto.PermissionDto;
import com.image.upload.permissions.dto.PermissionUpsertDto;
import org.springframework.data.domain.Pageable;

public interface IPermissionService {

    PageResponse<PermissionDto> getAllPermissions(Pageable pageable);

    PageResponse<PermissionDto> createPermission(PermissionUpsertDto permissionDto);

    PageResponse<PermissionDto> updatePermission(Long id, PermissionUpsertDto permissionDto);

    PageResponse<PermissionDto> findPermissionById(Long id);

    PageResponse<PermissionDto> findPermissionByName(String name);

    PageResponse<String> deletePermission(Long id);

}
