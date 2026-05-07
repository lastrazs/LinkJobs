package com.linkjobs.controller;

import com.linkjobs.dto.candidato.CandidatoSkillRequest;
import com.linkjobs.dto.candidato.CandidatoSkillResponse;
import com.linkjobs.service.CandidatoSkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/candidato/skills")
@RequiredArgsConstructor
@Tag(name = "Candidato Skills", description = "Gestion de skills del candidato autenticado")
public class CandidatoSkillController {

    private final CandidatoSkillService candidatoSkillService;

    @Operation(summary = "Agregar o actualizar skills del candidato")
    @PostMapping
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<List<CandidatoSkillResponse>> createSkills(
            Authentication auth,
            @Valid @RequestBody List<@Valid CandidatoSkillRequest> request) {
        return ResponseEntity.ok(candidatoSkillService.createSkills(auth.getName(), request));
    }

    @Operation(summary = "Reemplazar todas las skills del candidato")
    @PutMapping
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<List<CandidatoSkillResponse>> replaceSkills(
            Authentication auth,
            @Valid @RequestBody List<@Valid CandidatoSkillRequest> request) {
        return ResponseEntity.ok(candidatoSkillService.replaceSkills(auth.getName(), request));
    }

    @Operation(summary = "Listar skills del candidato autenticado")
    @GetMapping
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<List<CandidatoSkillResponse>> findSkills(Authentication auth) {
        return ResponseEntity.ok(candidatoSkillService.findSkills(auth.getName()));
    }

    @Operation(summary = "Eliminar una skill del candidato autenticado")
    @DeleteMapping("/{skillId}")
    @PreAuthorize("hasRole('CANDIDATO')")
    public ResponseEntity<Void> deleteSkill(Authentication auth, @PathVariable Long skillId) {
        candidatoSkillService.deleteSkill(auth.getName(), skillId);
        return ResponseEntity.noContent().build();
    }
}
