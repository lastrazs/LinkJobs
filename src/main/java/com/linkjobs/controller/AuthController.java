package com.linkjobs.controller;

import com.linkjobs.dto.AuthResponse;
import com.linkjobs.dto.LoginRequest;
import com.linkjobs.dto.RefreshTokenRequest;
import com.linkjobs.dto.RegisterRequest;
import com.linkjobs.dto.linkedin.LinkedInAuthUrlResponse;
import com.linkjobs.dto.linkedin.LinkedInExchangeRequest;
import com.linkjobs.service.AuthService;
import com.linkjobs.service.LinkedInAuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LinkedInAuthService linkedInAuthService;

    @Operation(summary = "Registrar un nuevo usuario EMPRESA o CANDIDATO")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @Operation(summary = "Iniciar sesión y obtener access token / refresh token")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Renovar access token usando refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @Operation(summary = "Construir la URL de autorizacion de LinkedIn para login real de candidatos")
    @GetMapping("/linkedin/authorize")
    public ResponseEntity<LinkedInAuthUrlResponse> linkedinAuthorize() {
        return ResponseEntity.ok(linkedInAuthService.buildAuthorizationUrl());
    }

    @Operation(summary = "Intercambiar el code de LinkedIn y emitir JWT propio de LinkJobs")
    @PostMapping("/linkedin/exchange")
    public ResponseEntity<AuthResponse> linkedinExchange(@Valid @RequestBody LinkedInExchangeRequest request) {
        return ResponseEntity.ok(linkedInAuthService.authenticateCandidate(request));
    }
}
