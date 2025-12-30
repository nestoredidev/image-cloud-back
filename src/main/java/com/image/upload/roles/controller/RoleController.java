package com.image.upload.roles.controller;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.common.pagination.Pagination;
import com.image.upload.roles.dto.RoleDto;
import com.image.upload.roles.dto.RoleUpsertDto;
import com.image.upload.roles.service.impl.RoleServiceImplement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleServiceImplement roleService;

    @GetMapping("/all")
    public ResponseEntity<PageResponse<RoleDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = Pagination.createPageable(page, size, sortBy, direction);
        PageResponse<RoleDto> response = roleService.getAllRoles(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<PageResponse<RoleDto>> getRoleById(@PathVariable Long id) {
        PageResponse<RoleDto> response = roleService.getRoleById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<RoleDto>> getRoleByName(@RequestParam String name) {
        PageResponse<RoleDto> response = roleService.getRoleByName(name);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/create")
    public ResponseEntity<PageResponse<RoleDto>> createRole(@Valid @RequestBody RoleUpsertDto roleDto) {
        PageResponse<RoleDto> response = roleService.createRole(roleDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<PageResponse<RoleDto>> updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpsertDto roleDto) {
        PageResponse<RoleDto> response = roleService.updateRole(id, roleDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<PageResponse<String>> deleteRole(@PathVariable Long id) {
        PageResponse<String> response = roleService.deleteRole(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
