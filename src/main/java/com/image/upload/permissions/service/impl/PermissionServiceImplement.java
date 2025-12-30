package com.image.upload.permissions.service.impl;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.exception.BadRequestException;
import com.image.upload.exception.ResourceNotFoundException;
import com.image.upload.permissions.dto.PermissionDto;
import com.image.upload.permissions.dto.PermissionUpsertDto;
import com.image.upload.permissions.entity.Permissions;
import com.image.upload.permissions.mapper.PermissionMapper;
import com.image.upload.permissions.repository.PermissionRepository;
import com.image.upload.permissions.service.IPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImplement implements IPermissionService {
    private final PermissionRepository permissionRepository;

    @Override
    public PageResponse<PermissionDto> getAllPermissions(Pageable pageable) {
        Page<Permissions> permissions = permissionRepository.findAll(pageable);
        Page<PermissionDto> response = permissions.map(PermissionMapper::toDto);
        return PageResponse.fromPage(
                response,
                200,
                "No permissions found"
        );
    }

    @Override
    public PageResponse<PermissionDto> createPermission(PermissionUpsertDto permissionDto) {
        Permissions permission = PermissionMapper.toEntity(permissionDto);
        permission.setName(permissionDto.getName().toUpperCase());
        Permissions savedPermission = permissionRepository.save(permission);
        PermissionDto responseDto = PermissionMapper.toDto(savedPermission);
        return PageResponse.single(
                responseDto,
                201,
                "Permission created successfully"
        );
    }

    @Override
    public PageResponse<PermissionDto> updatePermission(Long id, PermissionUpsertDto permissionDto) {
        Permissions permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con id: " + id));
        permission.setName(permissionDto.getName());
        Permissions updatedPermission = permissionRepository.save(permission);
        PermissionDto responseDto = PermissionMapper.toDto(updatedPermission);
        return PageResponse.single(
                responseDto,
                200,
                "Permiso actualizado exitosamente"
        );
    }

    @Override
    public PageResponse<PermissionDto> findPermissionById(Long id) {
        Permissions permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con id: " + id));
        PermissionDto responseDto = PermissionMapper.toDto(permission);
        return PageResponse.single(
                responseDto,
                200,
                "Permiso encontrado exitosamente"
        );
    }

    @Override
    public PageResponse<PermissionDto> findPermissionByName(String name) {
        boolean valid = name.length() >= 3; // Validar que el nombre tenga al menos 3 caracteres
        if (!valid) {
            throw new BadRequestException("El nombre debe tener al menos 3 caracteres");
        }
        List<Permissions> permissions = permissionRepository.findByNameContainingIgnoreCase(name);
        if (permissions.isEmpty()) {
            throw new ResourceNotFoundException("No se encontraron permisos con el nombre: " + name);
        }
        List<PermissionDto> responseDtos = permissions.stream()
                .map(PermissionMapper::toDto)
                .toList();
        return PageResponse.listOf(
                responseDtos,
                200,
                "Permisos encontrados exitosamente"
        );
    }

    @Override
    public PageResponse<String> deletePermission(Long id) {
        Permissions permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado con id: " + id));
        permissionRepository.delete(permission);
        return PageResponse.single(
                permission.getName(),
                200,
                "Permiso eliminado exitosamente"
        );
    }
}
