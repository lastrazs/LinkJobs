package com.linkjobs.controller;

import com.linkjobs.dto.candidato.CandidatoProfileRequest;
import com.linkjobs.dto.candidato.CandidatoProfileResponse;
import com.linkjobs.service.CandidatoProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("candidato/perfil")
@RequiredArgsConstructor
@Tag(name = "Candidato Profile", description = "Endpoints relacionados al perfil del candidato")
public class CandidatoProfileController {

    private final CandidatoProfileService candidatoProfileService;
    
    @Operation(summary = "Crear o actualizar perfil del candidato")
    @PutMapping
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<CandidatoProfileResponse> createOrUpdate
            (Authentication auth, @Valid @RequestBody CandidatoProfileRequest request) {
       String email = auth.getName();
       return ResponseEntity.ok(candidatoProfileService.createOrUpdate(email, request));
    }
    
    @Operation(summary = "Obtener perfil del candidato")
    @GetMapping
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<CandidatoProfileResponse> findByUser(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(candidatoProfileService.findByUserEmail(email));
    }

}
