package com.linkjobs.service;

import com.linkjobs.dto.AuthResponse;
import com.linkjobs.dto.LoginRequest;
import com.linkjobs.dto.RefreshTokenRequest;
import com.linkjobs.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
}
