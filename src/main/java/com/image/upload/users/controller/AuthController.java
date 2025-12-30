package com.image.upload.users.controller;

import com.image.upload.auth_response.dto.AuthLoginRequest;
import com.image.upload.auth_response.dto.AuthResponse;
import com.image.upload.users.dto.UpsertUserDto;
import com.image.upload.users.service.AuthenticationUserServiceDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationUserServiceDetails authenticationUserService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthLoginRequest authLoginRequest) {
        AuthResponse authResponse = authenticationUserService.login(authLoginRequest);
        log.info("User logged in with username: {}", authLoginRequest.username());
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody UpsertUserDto upsertUserDto) {
        AuthResponse authResponse = authenticationUserService.createUser(upsertUserDto);
        log.info("User registered with username: {}", upsertUserDto.getUsername());
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/verify-token")
    public ResponseEntity<AuthResponse> verifyToken(@RequestHeader String token) {
        AuthResponse authResponse = authenticationUserService.verifyToken(token);
        log.info("Token verified");
        return ResponseEntity.ok(authResponse);
    }
}
