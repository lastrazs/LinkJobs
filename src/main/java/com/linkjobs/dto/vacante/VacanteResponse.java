package com.linkjobs.dto.vacante;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class VacanteResponse {
    private Long id;
    private String titulo;
    private String descripcion;
    private String ciudad;
    private Boolean remoto;
    private Integer salarioMin;
    private Integer salarioMax;
    private String estado;
    private Instant createdAt;
    private String empresaNombre;
    private List<String> skills;
}
