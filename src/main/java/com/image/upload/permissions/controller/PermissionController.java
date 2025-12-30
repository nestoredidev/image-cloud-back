package com.image.upload.permissions.controller;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.common.pagination.Pagination;
import com.image.upload.permissions.dto.PermissionDto;
import com.image.upload.permissions.dto.PermissionUpsertDto;
import com.image.upload.permissions.service.impl.PermissionServiceImplement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionController {
    private final PermissionServiceImplement permissionService;

    public PermissionController(PermissionServiceImplement permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping("/all")
    public ResponseEntity<PageResponse<PermissionDto>> getAllPermissions(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = Pagination.createPageable(page, size, sortBy, direction);
        PageResponse<PermissionDto> response = permissionService.getAllPermissions(pageable);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<PageResponse<PermissionDto>> getPermissionById(@PathVariable Long id) {
        PageResponse<PermissionDto> response = permissionService.findPermissionById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<PermissionDto>> getPermissionByName(@RequestParam String name) {
        PageResponse<PermissionDto> response = permissionService.findPermissionByName(name);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping("/create")
    public ResponseEntity<PageResponse<PermissionDto>> post(@Valid @RequestBody PermissionUpsertDto permissionDto) {
        PageResponse<PermissionDto> response = permissionService.createPermission(permissionDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<PageResponse<PermissionDto>> update(
            @PathVariable Long id,
            @Valid @RequestBody PermissionUpsertDto permissionDto) {
        PageResponse<PermissionDto> response = permissionService.updatePermission(id, permissionDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<PageResponse<String>> delete(@PathVariable Long id) {
        PageResponse<String> response = permissionService.deletePermission(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
