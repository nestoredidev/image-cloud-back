package com.image.upload.users.controller;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.users.dto.UserDto;
import com.image.upload.users.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final IUserService userService;

    @GetMapping("/profile")
    public ResponseEntity<PageResponse<UserDto>> getProfileUsers(@RequestParam Long userId) {
        PageResponse<UserDto> response = userService.getProfileUsers(userId);
        return ResponseEntity.ok(response);
    }
}
