package com.linkjobs.dto.vacante;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class VacanteRequest {

    @NotBlank(message = "El titulo es obligatorio")
    private String titulo;

    private String descripcion;

    private String ciudad;

    private Boolean remoto;

    @PositiveOrZero(message = "El salario minimo debe ser mayor o igual a 0")
    private Integer salarioMin;

    @PositiveOrZero(message = "El salario maximo debe ser mayor o igual a 0")
    private Integer salarioMax;

    @NotEmpty(message = "Debes enviar al menos una skill")
    private List<Long> skillIds;

    @AssertTrue(message = "El salario minimo no puede ser mayor que el salario maximo")
    public boolean isRangoSalarialValido() {
        return salarioMin == null || salarioMax == null || salarioMin <= salarioMax;
    }
}
