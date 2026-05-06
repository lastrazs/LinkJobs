package com.linkjobs.service.impl;

import com.linkjobs.dto.candidato.CandidatoProfileRequest;
import com.linkjobs.dto.candidato.CandidatoProfileResponse;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.User;
import com.linkjobs.mapper.CandidatoProfileMapper;
import com.linkjobs.repository.CandidatoProfileRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.service.CandidatoProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CandidatoProfileServiceImpl implements CandidatoProfileService{
    
    private final CandidatoProfileRepository candidatoProfileRepository;
    private final UserRepository userRepository;
    private final CandidatoProfileMapper candidatoProfileMapper;

    @Override
    @Transactional
    public CandidatoProfileResponse createOrUpdate(String email, CandidatoProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        CandidatoProfile profile = candidatoProfileRepository.findByUser(user)
                .orElse(new CandidatoProfile());

        profile.setUser(user);
        profile.setNombre(request.getNombre());
        profile.setApellido(request.getApellido());
        profile.setCiudad(request.getCiudad());
        profile.setLinkedin(request.getLinkedin());
        profile.setCvUrl(request.getCvUrl());

        CandidatoProfile saved = candidatoProfileRepository.save(profile);
        return candidatoProfileMapper.toResponse(saved);
    }

    @Override
    public CandidatoProfileResponse findByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con email: " + email));
        CandidatoProfile profile = candidatoProfileRepository.findByUser(user)
            .orElseThrow(() -> new IllegalArgumentException("Perfil de candidato no encontrado para el usuario con email: " + email));
        return candidatoProfileMapper.toResponse(profile);
    }

}
