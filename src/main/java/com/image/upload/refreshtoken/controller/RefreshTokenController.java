package com.image.upload.refreshtoken.controller;

import com.image.upload.common.authentication.JwtUtils;
import com.image.upload.exception.BadRequestException;
import com.image.upload.refreshtoken.dto.RefreshTokenRequest;
import com.image.upload.refreshtoken.dto.RefreshTokenResponse;
import com.image.upload.refreshtoken.entity.RefreshToken;
import com.image.upload.refreshtoken.service.RefreshTokenServiceImplement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/token")
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenController {

    private final RefreshTokenServiceImplement refreshTokenService;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    @PostMapping("/refresh-token")
    public ResponseEntity<RefreshTokenResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        String requestRefreshToken = request.refreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            userDetails.getUsername(),
                            null,
                            userDetails.getAuthorities()
                    );
                    String newAccessToken = jwtUtils.generateToken(authentication);
                    RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());
                    log.info("Refresh token renewed for user ID {}", user.getId());
                    return ResponseEntity.ok(new RefreshTokenResponse(
                            "El token se ha renovado correctamente",
                            newAccessToken,
                            newRefreshToken.getToken()
                    ));

                })
                .orElseThrow(() -> new BadRequestException("Refresh token no válido"));
    }

    @PostMapping("/logout")
    public ResponseEntity<RefreshTokenResponse> logout(@RequestParam Long userId) {
        var response = refreshTokenService.logout(userId);
        log.info("User with ID {} has logged out and refresh token deleted", userId);
        return ResponseEntity.ok(response);
    }
}