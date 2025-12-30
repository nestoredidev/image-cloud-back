package com.image.upload.refreshtoken.service;

import com.image.upload.exception.BadRequestException;
import com.image.upload.exception.ResourceNotFoundException;
import com.image.upload.refreshtoken.dto.RefreshTokenResponse;
import com.image.upload.refreshtoken.entity.RefreshToken;
import com.image.upload.refreshtoken.repository.RefreshTokenRepository;
import com.image.upload.users.entity.Users;
import com.image.upload.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImplement implements IRefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Value("${security.jwt.refresh.expiration.time}") // 7 días por defecto
    private Long refreshTokenDurationMs;

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Transactional
    @Override
    public RefreshToken createRefreshToken(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + userId));

        // Buscar token existente o crear uno nuevo
        RefreshToken refreshToken = refreshTokenRepository.findByUserId(userId)
                .orElse(new RefreshToken());

        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("El refresh token ha expirado. Por favor inicie sesión nuevamente");
        }
        return token;
    }

    @Transactional
    @Override
    public void deleteByUserId(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + userId));
        refreshTokenRepository.deleteByUser(user);
    }

    @Transactional
    @Override
    public void deleteExpiredTokens() {
        refreshTokenRepository.deleteExpiredTokens();
    }

    @Transactional
    @Override
    public RefreshTokenResponse logout(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + userId));
        refreshTokenRepository.deleteByUser(user);
        return new RefreshTokenResponse(
                "Sesión cerrada exitosamente",
                null,
                null
        );
    }
}