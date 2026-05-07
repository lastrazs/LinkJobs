package com.linkjobs.controller;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.VacanteEstado;
import com.linkjobs.service.VacanteService;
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

import java.util.List;

@RestController
@RequestMapping("/vacantes")
@RequiredArgsConstructor
@Tag(name = "Vacantes", description = "Gestion de vacantes laborales")
public class VacanteController {

    private final VacanteService vacanteService;

    @Operation(summary = "Crear una nueva vacante")
    @PostMapping
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<VacanteResponse> create(
            Authentication auth, @Valid @RequestBody VacanteRequest request) {
        return ResponseEntity.ok(vacanteService.create(auth.getName(), request));
    }

    @Operation(summary = "Actualizar una vacante existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<VacanteResponse> update(
            Authentication auth, @PathVariable Long id, @Valid @RequestBody VacanteRequest request) {
        return ResponseEntity.ok(vacanteService.update(auth.getName(), id, request));
    }

    @Operation(summary = "Eliminar una vacante")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        vacanteService.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener una vacante por ID")
    @GetMapping("/{id}")
    public ResponseEntity<VacanteResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(vacanteService.findById(id));
    }

    @Operation(summary = "Listar vacantes con filtros opcionales, paginacion y ordenamiento")
    @GetMapping
    public ResponseEntity<Page<VacanteResponse>> findAll(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) Boolean remoto,
            @RequestParam(required = false) List<Long> skillIds,
            @RequestParam(required = false) Integer salarioMin,
            @RequestParam(required = false) VacanteEstado estado,
            Pageable pageable) {
        return ResponseEntity.ok(
                vacanteService.findAll(ciudad, remoto, skillIds, salarioMin, estado, pageable));
    }
}
