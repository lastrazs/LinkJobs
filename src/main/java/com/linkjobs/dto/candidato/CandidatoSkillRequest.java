package com.linkjobs.dto.candidato;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CandidatoSkillRequest {

    @NotNull(message = "El skillId es obligatorio")
    private Long skillId;

    @NotNull(message = "El nivelAnios es obligatorio")
    @PositiveOrZero(message = "El nivelAnios debe ser mayor o igual a 0")
    private Integer nivelAnios;
}
