package com.linkjobs.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {
    private String email;
    private String tokenType;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}
