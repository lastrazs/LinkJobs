package com.linkjobs.service;

import com.linkjobs.dto.AuthResponse;
import com.linkjobs.dto.RefreshTokenRequest;
import com.linkjobs.dto.RegisterRequest;
import com.linkjobs.entity.RefreshToken;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.User;
import com.linkjobs.repository.RefreshTokenRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.security.JwtUtil;
import com.linkjobs.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerShouldPersistEncodedPasswordAndReturnTokens() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("empresa@test.com");
        request.setPassword("123456");
        request.setRole("EMPRESA");

        User savedUser = User.builder().id(1L).email(request.getEmail()).role(Role.EMPRESA).password("encoded").build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateAccessToken(savedUser)).thenReturn("access-token");
        when(jwtUtil.getRefreshTokenExpirationMs()).thenReturn(60000L);
        when(jwtUtil.getAccessTokenExpirationMs()).thenReturn(3600000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded");
        assertThat(response.getEmail()).isEqualTo(request.getEmail());
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isNotBlank();
    }

    @Test
    void refreshTokenShouldRejectExpiredToken() {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("expired-token");

        RefreshToken refreshToken = RefreshToken.builder()
                .token("expired-token")
                .expiryDate(Instant.now().minusSeconds(60))
                .user(User.builder().id(1L).email("user@test.com").role(Role.CANDIDATO).build())
                .build();

        when(refreshTokenRepository.findByToken("expired-token")).thenReturn(Optional.of(refreshToken));

        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expirado");

        verify(refreshTokenRepository).delete(refreshToken);
    }
}
