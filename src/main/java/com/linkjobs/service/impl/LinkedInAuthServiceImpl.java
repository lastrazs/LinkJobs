package com.linkjobs.service.impl;

import com.linkjobs.config.LinkedInProperties;
import com.linkjobs.dto.AuthResponse;
import com.linkjobs.dto.linkedin.LinkedInAuthUrlResponse;
import com.linkjobs.dto.linkedin.LinkedInExchangeRequest;
import com.linkjobs.dto.linkedin.LinkedInTokenResponse;
import com.linkjobs.dto.linkedin.LinkedInUserInfoResponse;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.RefreshToken;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.User;
import com.linkjobs.repository.CandidatoProfileRepository;
import com.linkjobs.repository.RefreshTokenRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.security.JwtUtil;
import com.linkjobs.service.LinkedInAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LinkedInAuthServiceImpl implements LinkedInAuthService {

    private final LinkedInProperties linkedInProperties;
    private final RestClient restClient;
    private final UserRepository userRepository;
    private final CandidatoProfileRepository candidatoProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LinkedInAuthUrlResponse buildAuthorizationUrl() {
        validateConfiguration();

        String state = jwtUtil.generateLinkedInState();
        String authorizationUrl = UriComponentsBuilder.fromUriString(linkedInProperties.getAuthorizationUri())
                .queryParam("response_type", "code")
                .queryParam("client_id", linkedInProperties.getClientId())
                .queryParam("redirect_uri", linkedInProperties.getRedirectUri())
                .queryParam("scope", String.join(" ", linkedInProperties.getScopes()))
                .queryParam("state", state)
                .build(true)
                .toUriString();

        return LinkedInAuthUrlResponse.builder()
                .authorizationUrl(authorizationUrl)
                .state(state)
                .build();
    }

    @Override
    @Transactional
    public AuthResponse authenticateCandidate(LinkedInExchangeRequest request) {
        validateConfiguration();
        if (!jwtUtil.validateLinkedInState(request.getState())) {
            throw new IllegalArgumentException("State de LinkedIn invalido o expirado");
        }

        LinkedInTokenResponse tokenResponse = exchangeCodeForToken(request.getCode());
        LinkedInUserInfoResponse userInfo = fetchUserInfo(tokenResponse.getAccessToken());

        if (userInfo.getSub() == null || userInfo.getSub().isBlank()) {
            throw new IllegalArgumentException("LinkedIn no devolvio el identificador del usuario");
        }
        if (userInfo.getEmail() == null || userInfo.getEmail().isBlank()) {
            throw new IllegalArgumentException("LinkedIn no devolvio un email. Verifica el scope email y la cuenta usada.");
        }

        User user = findOrCreateCandidateUser(userInfo);
        syncCandidateProfile(user, userInfo);

        String accessToken = jwtUtil.generateAccessToken(user);
        RefreshToken refreshToken = createRefreshToken(user);
        return buildResponse(user.getEmail(), accessToken, refreshToken.getToken());
    }

    private LinkedInTokenResponse exchangeCodeForToken(String code) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("code", code);
        formData.add("client_id", linkedInProperties.getClientId());
        formData.add("client_secret", linkedInProperties.getClientSecret());
        formData.add("redirect_uri", linkedInProperties.getRedirectUri());

        try {
            LinkedInTokenResponse response = restClient.post()
                    .uri(linkedInProperties.getTokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(formData)
                    .retrieve()
                    .body(LinkedInTokenResponse.class);

            if (response == null || response.getAccessToken() == null || response.getAccessToken().isBlank()) {
                throw new IllegalArgumentException("LinkedIn no devolvio un access token valido");
            }
            return response;
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("Error al intercambiar el code con LinkedIn: " + ex.getResponseBodyAsString(), ex);
        }
    }

    private LinkedInUserInfoResponse fetchUserInfo(String accessToken) {
        try {
            LinkedInUserInfoResponse response = restClient.get()
                    .uri(linkedInProperties.getUserInfoUri())
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(LinkedInUserInfoResponse.class);

            if (response == null) {
                throw new IllegalArgumentException("LinkedIn no devolvio informacion del usuario");
            }
            return response;
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("Error al consultar userinfo de LinkedIn: " + ex.getResponseBodyAsString(), ex);
        }
    }

    private User findOrCreateCandidateUser(LinkedInUserInfoResponse userInfo) {
        Optional<User> byLinkedinSub = userRepository.findByLinkedinSub(userInfo.getSub());
        if (byLinkedinSub.isPresent()) {
            User user = byLinkedinSub.get();
            if (user.getRole() != Role.CANDIDATO) {
                throw new IllegalArgumentException("La cuenta vinculada con LinkedIn no pertenece a un candidato");
            }
            if (!user.getEmail().equalsIgnoreCase(userInfo.getEmail())) {
                user.setEmail(userInfo.getEmail());
            }
            return userRepository.save(user);
        }

        Optional<User> byEmail = userRepository.findByEmail(userInfo.getEmail());
        if (byEmail.isPresent()) {
            User existingUser = byEmail.get();
            if (existingUser.getRole() != Role.CANDIDATO) {
                throw new IllegalArgumentException("Ya existe una cuenta con ese email y no es de tipo CANDIDATO");
            }
            if (existingUser.getLinkedinSub() != null && !existingUser.getLinkedinSub().equals(userInfo.getSub())) {
                throw new IllegalArgumentException("Ese email ya esta vinculado a otra cuenta de LinkedIn");
            }
            existingUser.setLinkedinSub(userInfo.getSub());
            return userRepository.save(existingUser);
        }

        User newUser = User.builder()
                .email(userInfo.getEmail())
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .linkedinSub(userInfo.getSub())
                .role(Role.CANDIDATO)
                .build();
        return userRepository.save(newUser);
    }

    private void syncCandidateProfile(User user, LinkedInUserInfoResponse userInfo) {
        CandidatoProfile profile = candidatoProfileRepository.findByUser(user)
                .orElseGet(() -> CandidatoProfile.builder().user(user).build());

        String firstName = firstNonBlank(userInfo.getGiven_name(), extractFirstName(userInfo.getName()), profile.getNombre());
        String lastName = firstNonBlank(userInfo.getFamily_name(), extractLastName(userInfo.getName()), profile.getApellido());

        profile.setNombre(firstName != null ? firstName : "LinkedIn");
        profile.setApellido(lastName != null ? lastName : "User");
        if (userInfo.getPicture() != null && !userInfo.getPicture().isBlank()) {
            profile.setLinkedinPictureUrl(userInfo.getPicture());
        }

        candidatoProfileRepository.save(profile);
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

    private void validateConfiguration() {
        if (!linkedInProperties.isEnabled()) {
            throw new IllegalStateException("La integracion con LinkedIn esta deshabilitada");
        }
        if (isBlank(linkedInProperties.getClientId())
                || isBlank(linkedInProperties.getClientSecret())
                || isBlank(linkedInProperties.getRedirectUri())) {
            throw new IllegalStateException("Faltan variables de entorno obligatorias de LinkedIn");
        }
    }

    private String extractFirstName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return null;
        }
        String[] parts = fullName.trim().split("\\s+", 2);
        return parts[0];
    }

    private String extractLastName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return null;
        }
        String[] parts = fullName.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[1] : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
