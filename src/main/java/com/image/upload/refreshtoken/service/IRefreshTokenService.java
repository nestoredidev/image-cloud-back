package com.image.upload.refreshtoken.service;

import com.image.upload.refreshtoken.dto.RefreshTokenResponse;
import com.image.upload.refreshtoken.entity.RefreshToken;

import java.util.Optional;

public interface IRefreshTokenService {
    Optional<RefreshToken> findByToken(String token);

    RefreshToken createRefreshToken(Long userId);

    RefreshToken verifyExpiration(RefreshToken token);

    void deleteByUserId(Long userId);

    void deleteExpiredTokens();

    RefreshTokenResponse logout(Long userId);
}
