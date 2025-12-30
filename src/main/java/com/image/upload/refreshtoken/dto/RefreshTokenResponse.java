package com.image.upload.refreshtoken.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RefreshTokenResponse(
        String message,
        String token,
        String tokenType,
        String refreshToken
) {
    public RefreshTokenResponse(String accessToken, String refreshToken, String message) {
        this(accessToken, refreshToken, "Bearer", message);
    }
}
