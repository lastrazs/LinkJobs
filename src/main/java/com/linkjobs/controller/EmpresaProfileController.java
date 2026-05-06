package com.linkjobs.controller;

import com.linkjobs.dto.empresa.EmpresaProfileRequest;
import com.linkjobs.dto.empresa.EmpresaProfileResponse;
import com.linkjobs.service.EmpresaProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/empresa/profile")
@RequiredArgsConstructor
@Tag(name = "Empresa Profile", description = "Endpoints para gestionar el perfil de la empresa")
public class EmpresaProfileController {

    private final EmpresaProfileService empresaProfileService;

    @Operation(summary = "Crear o actualizar el perfil de la empresa")
    @PutMapping
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<EmpresaProfileResponse> createdOrUpdate(
        Authentication auth, @Valid @RequestBody EmpresaProfileRequest request) {
        String email = auth.getName();
        return ResponseEntity.ok(empresaProfileService.createdOrUpdate(email, request));
    }

    @Operation(summary = "Obtener el perfil de la empresa")
    @GetMapping
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<EmpresaProfileResponse> findByUser(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(empresaProfileService.findByUserEmail(email));
    }


}
