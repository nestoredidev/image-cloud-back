package com.image.upload.roles.service.impl;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.exception.BadRequestException;
import com.image.upload.exception.ResourceNotFoundException;
import com.image.upload.permissions.entity.Permissions;
import com.image.upload.permissions.repository.PermissionRepository;
import com.image.upload.roles.dto.RoleDto;
import com.image.upload.roles.dto.RoleUpsertDto;
import com.image.upload.roles.entity.Roles;
import com.image.upload.roles.mapper.RoleMapper;
import com.image.upload.roles.repository.RoleRepository;
import com.image.upload.roles.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImplement implements IRoleService {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public PageResponse<RoleDto> getAllRoles(Pageable pageable) {
        Page<Roles> roles = roleRepository.findAll(pageable);
        Page<RoleDto> response = roles.map(RoleMapper::toDto);
        if (roles.isEmpty()) {
            return PageResponse.empty(
                    response,
                    201,
                    "No existen roles registrados"
            );
        }
        return PageResponse.fromPage(
                response,
                200,
                "Roles obtenidos exitosamente"
        );
    }

    @Override
    public PageResponse<RoleDto> createRole(RoleUpsertDto roleUpsertDto) {
        boolean exists = roleRepository.existsByName(roleUpsertDto.getName());
        if (exists) {
            throw new ResourceNotFoundException("El rol " + roleUpsertDto.getName() + " ya existe");
        }
        List<Permissions> uniquePermissions = permissionRepository.findByNameIn(roleUpsertDto.getPermissions());
        if (uniquePermissions.size() != roleUpsertDto.getPermissions().size()) {
            throw new BadRequestException("Algunos permisos proporcionados no son válidos");
        }

        Roles role = RoleMapper.toEntity(roleUpsertDto);
        Roles savedRole = roleRepository.save(role);
        RoleDto responseDto = RoleMapper.toDto(savedRole);
        return PageResponse.single(
                responseDto,
                201,
                "Rol creado exitosamente"
        );
    }

    @Override
    public PageResponse<RoleDto> getRoleById(Long id) {
        Roles role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con id: " + id));
        RoleDto responseDto = RoleMapper.toDto(role);
        return PageResponse.single(
                responseDto,
                200,
                "Rol obtenido exitosamente"
        );
    }

    @Override
    public PageResponse<RoleDto> getRoleByName(String name) {
        List<Roles> roles = roleRepository.findByNameContainingIgnoreCase(name);
        List<RoleDto> response = roles.stream()
                .map(RoleMapper::toDto)
                .toList();
        if (roles.isEmpty()) {
            throw new ResourceNotFoundException("No se encontraron roles con el nombre: " + name);
        }
        return PageResponse.listOf(
                response,
                200,
                "Roles obtenidos exitosamente"
        );
    }

    @Override
    public PageResponse<RoleDto> updateRole(Long id, RoleUpsertDto roleUpsertDto) {
        Roles role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con id: " + id));

        // Eliminar duplicados
        List<String> uniquePermissions = roleUpsertDto.getPermissions().stream()
                .distinct()
                .toList();

        role.setName(roleUpsertDto.getName());
        role.setPermissions(new HashSet<>(
                uniquePermissions.stream()
                        .map(permissionRepository::findByName)
                        .filter(java.util.Optional::isPresent)
                        .map(java.util.Optional::get)
                        .toList()
        ));
        Roles updatedRole = roleRepository.save(role);
        RoleDto responseDto = RoleMapper.toDto(updatedRole);
        return PageResponse.single(
                responseDto,
                200,
                "Rol actualizado exitosamente"
        );
    }

    @Override
    public PageResponse<String> deleteRole(Long id) {
        Roles rol = roleRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con id: " + id));
        roleRepository.delete(rol);
        return PageResponse.single(
                "Rol eliminado",
                200,
                "Rol eliminado exitosamente"
        );
    }
}
