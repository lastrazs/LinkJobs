package com.linkjobs.controller;

import com.linkjobs.dto.skill.SkillRequest;
import com.linkjobs.dto.skill.SkillResponse;
import com.linkjobs.service.SkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/skills")
@RequiredArgsConstructor
@Tag(name = "Skills", description = "Gestion de catálogo de skills")
public class SkillController {
    
    private final SkillService skillService;

    @Operation(summary = "Crear una nueva skill")
    @PostMapping
    @PreAuthorize("hasRole('EMPRESA') or hasRole('CANDIDATO')")
    public ResponseEntity<SkillResponse> create(@Valid @RequestBody SkillRequest request) {
        return ResponseEntity.ok(skillService.create(request));
    }


    @Operation(summary = "Actualizar una skill existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA') or hasRole('CANDIDATO')")
    public ResponseEntity<SkillResponse> update(@PathVariable Long id, @Valid @RequestBody SkillRequest request) {
        return ResponseEntity.ok(skillService.update(id, request));
    }

    @Operation(summary = "Eliminar una skill por ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA') or hasRole('CANDIDATO')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        skillService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener una skill por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA') or hasRole('CANDIDATO')")
    public ResponseEntity<SkillResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(skillService.findById(id));
    }
}
