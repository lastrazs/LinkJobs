package com.linkjobs.dto.vacante;

import java.time.Instant;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VacanteResponse {
    private Long id;
    private String titulo;
    private String descripcion;
    private String ciudad;
    private String remoto;
    private String salarioMin;
    private String salarioMax;
    private String estado;
    private Instant createdAt;
    private String empresaNombre;
    private List<String> skills;
    
}
