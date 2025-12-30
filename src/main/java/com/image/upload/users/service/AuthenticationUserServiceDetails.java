package com.image.upload.users.service;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.image.upload.auth_response.dto.AuthLoginRequest;
import com.image.upload.auth_response.dto.AuthResponse;
import com.image.upload.common.authentication.JwtUtils;
import com.image.upload.exception.BadRequestException;
import com.image.upload.exception.ResourceNotFoundException;
import com.image.upload.refreshtoken.entity.RefreshToken;
import com.image.upload.refreshtoken.service.IRefreshTokenService;
import com.image.upload.roles.entity.Roles;
import com.image.upload.roles.repository.RoleRepository;
import com.image.upload.users.dto.UpsertUserDto;
import com.image.upload.users.entity.Users;
import com.image.upload.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticationUserServiceDetails implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final IRefreshTokenService refreshTokenService;
    private final JwtUtils jwtUtils;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users users = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
        List<GrantedAuthority> authorities = new ArrayList<>();
        users.getRole().forEach(role -> {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().name()));
        });

        users.getRole().stream()
                .flatMap(roles -> roles.getPermissions().stream())
                .forEach(permissions ->
                        authorities.add(new SimpleGrantedAuthority(permissions.getName())));

        return new User(
                users.getUsername(),
                users.getPassword(),
                users.getIsEnabled(),
                users.getIsAccountNonExpired(),
                users.getAccountNonLocked(),
                users.getIsAccountNonLocked(),
                authorities
        );
    }

    public Authentication authenticate(String username, String password) {
        UserDetails userDetails = loadUserByUsername(username);
        if (userDetails == null) {
            throw new BadRequestException("El username no existe");
        }
        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new BadRequestException("La contraseña es invalido");
        }
        return new UsernamePasswordAuthenticationToken(username, userDetails.getPassword(), userDetails.getAuthorities());
    }

    public AuthResponse login(AuthLoginRequest authLoginRequest) {
        String username = authLoginRequest.username();
        String password = authLoginRequest.password();
        Authentication authentication = authenticate(username, password);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateToken(authentication);

        Users user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado " + username));

        // Generar refresh token
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        String roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .collect(Collectors.joining(","));

        return new AuthResponse(
                user.getId().toString(),
                roles.substring(5),
                username,
                "Inicio de sesión exitoso",
                token,
                refreshToken.getToken(), // Agregar este campo al DTO
                true
        );
    }

    public AuthResponse verifyToken(String token) {
        try {
            DecodedJWT decodedJWT = jwtUtils.validateToken(token);
            String username = jwtUtils.extractUsername(decodedJWT);
            Users user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado " + username));
            List<String> roles = user.getRole().stream()
                    .map(role -> "ROLE_" + role.getName().name())
                    .toList();
            return new AuthResponse(
                    user.getId().toString(),
                    roles.stream()
                            .map(role -> role.substring(5))
                            .collect(Collectors.joining(",")),
                    username,
                    "Token válido",
                    null,
                    null,
                    true
            );
        } catch (Exception ex) {
            throw new BadRequestException("Token no valido, " + ex.getMessage());
        }

    }

    public AuthResponse createUser(UpsertUserDto upsertUserDto) {
        String username = upsertUserDto.getUsername();
        String password = upsertUserDto.getPassword();
        String email = upsertUserDto.getEmail();
        List<String> roles = upsertUserDto.getRol();
        Set<Roles> roleEntitySet = roleRepository.findByNameIn(roles)
                .stream().collect(Collectors.toSet());
        if (roleEntitySet.isEmpty()) {
            throw new BadRequestException("Roles proporcionados no son validos");
        }

        Users newUser = Users.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .role(roleEntitySet)
                .isEnabled(true)
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .accountNonLocked(true)
                .isAccountNonLocked(true)
                .build();
        Users savedUser = userRepository.save(newUser);
        return new AuthResponse(
                savedUser.getId().toString(),
                String.join(",", roles),
                savedUser.getUsername(),
                "Usuario creado exitosamente",
                null,
                null,
                true
        );

    }
}
