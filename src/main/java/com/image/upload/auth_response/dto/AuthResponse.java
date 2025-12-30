package com.image.upload.auth_response.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"id", "role", "username", "message", "token", "refresh-token", "status"})
public record AuthResponse(
        String id,
        String role,
        String username,
        String message,
        String token,
        String refreshToken,
        Boolean status
) {
}
