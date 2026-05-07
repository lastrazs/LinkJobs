package com.linkjobs.service.impl;

import com.linkjobs.dto.empresa.EmpresaProfileRequest;
import com.linkjobs.dto.empresa.EmpresaProfileResponse;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.User;
import com.linkjobs.mapper.EmpresaProfileMapper;
import com.linkjobs.repository.EmpresaProfileRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.service.EmpresaProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmpresaProfileServiceImpl implements EmpresaProfileService {
    
    private final EmpresaProfileRepository empresaProfileRepository;
    private final UserRepository userRepository;
    private final EmpresaProfileMapper empresaProfileMapper;

    @Override
    @Transactional
    public EmpresaProfileResponse createdOrUpdate(String email, EmpresaProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        EmpresaProfile profile = empresaProfileRepository.findByUser(user)
            .orElseGet(() -> new EmpresaProfile());

        empresaProfileMapper.toEntity(request);
        profile.setUser(user);
        profile.setNombre(request.getNombre());
        profile.setDescripcion(request.getDescripcion());
        profile.setWebsite(request.getWebsite());
        profile.setCiudad(request.getCiudad());

        EmpresaProfile saved = empresaProfileRepository.save(profile);
        return empresaProfileMapper.toResponse(saved);
    }

@Override
public EmpresaProfileResponse findByUserEmail(String email) {
    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    
    EmpresaProfile profile = empresaProfileRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Empresa profile not found for user with email: " + email));
    
    return empresaProfileMapper.toResponse(profile);
    }
}