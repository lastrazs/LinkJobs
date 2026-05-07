package com.linkjobs.controller;

import com.linkjobs.dto.postulacion.PostulacionEstadoRequest;
import com.linkjobs.dto.postulacion.PostulacionRequest;
import com.linkjobs.dto.postulacion.PostulacionResponse;
import com.linkjobs.service.PostulacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Tag(name = "Postulaciones", description = "Gestion de postulaciones de candidatos")
public class PostulacionController {

    private final PostulacionService postulacionService;

    @Operation(summary = "Crear una nueva postulacion para un candidato")
    @PostMapping("/postulaciones")
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<PostulacionResponse> apply(
            Authentication auth, @Valid @RequestBody PostulacionRequest request) {
        return ResponseEntity.ok(postulacionService.apply(auth.getName(), request));
    }

    @Operation(summary = "Listar las postulaciones del candidato autenticado")
    @GetMapping("/mis-postulaciones")
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<Page<PostulacionResponse>> findMyApplications(
            Authentication auth, Pageable pageable) {
        return ResponseEntity.ok(postulacionService.findMyApplications(auth.getName(), pageable));
    }

    @Operation(summary = "Listar las postulaciones de una vacante para su empresa dueña")
    @GetMapping("/vacantes/{id}/postulaciones")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<Page<PostulacionResponse>> findByVacanteForEmpresa(
            Authentication auth,
            @PathVariable("id") Long vacanteId,
            Pageable pageable) {
        return ResponseEntity.ok(postulacionService.findByVacanteForEmpresa(auth.getName(), vacanteId, pageable));
    }

    @Operation(summary = "Cambiar el estado de una postulacion")
    @PutMapping("/postulaciones/{id}/estado")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<PostulacionResponse> changeStatus(
            Authentication auth,
            @PathVariable("id") Long postulacionId,
            @Valid @RequestBody PostulacionEstadoRequest request) {
        return ResponseEntity.ok(postulacionService.changeStatus(auth.getName(), postulacionId, request));
    }
}
