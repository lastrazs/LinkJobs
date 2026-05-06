package com.linkjobs.dto.vacante;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VacanteRequest {
    @NotBlank(message = "El título es obligatorio")
    private String titulo;
    private String descripcion;
    private String ciudad;
    private String remoto;
    private String salarioMin;
    private String salarioMax;
    @NotNull(message = "Los skills son obligatorios")
    private List<Long> skillIds;
}
