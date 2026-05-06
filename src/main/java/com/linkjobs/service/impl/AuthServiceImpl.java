package com.linkjobs.service.impl;

import com.linkjobs.dto.AuthResponse;
import com.linkjobs.dto.LoginRequest;
import com.linkjobs.dto.RefreshTokenRequest;
import com.linkjobs.dto.RegisterRequest;
import com.linkjobs.entity.RefreshToken;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.User;
import com.linkjobs.repository.RefreshTokenRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.security.JwtUtil;
import com.linkjobs.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con ese correo electrónico.");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.valueOf(request.getRole()))
                .build();

        User savedUser = userRepository.save(user);
        String accessToken = jwtUtil.generateAccessToken(savedUser);
        RefreshToken refreshToken = createRefreshToken(savedUser);

        return buildResponse(savedUser.getEmail(), accessToken, refreshToken.getToken());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (AuthenticationException cause) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos.");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        String accessToken = jwtUtil.generateAccessToken(user);
        RefreshToken refreshToken = createRefreshToken(user);

        return buildResponse(user.getEmail(), accessToken, refreshToken.getToken());
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido."));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new IllegalArgumentException("Refresh token expirado.");
        }

        User user = refreshToken.getUser();
        String accessToken = jwtUtil.generateAccessToken(user);
        RefreshToken newRefreshToken = createRefreshToken(user);
        refreshTokenRepository.delete(refreshToken);

        return buildResponse(user.getEmail(), accessToken, newRefreshToken.getToken());
    }

    private RefreshToken createRefreshToken(User user) {
        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(jwtUtil.getRefreshTokenExpirationMs()))
                .build();
        refreshTokenRepository.deleteByUser(user);
        return refreshTokenRepository.save(token);
    }

    private AuthResponse buildResponse(String email, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .email(email)
                .tokenType("Bearer")
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtUtil.getAccessTokenExpirationMs())
                .build();
    }
}
