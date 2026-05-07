package com.linkjobs.dto.postulacion;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostulacionRequest {

    @NotNull(message = "El id de la vacante es obligatorio")
    private Long vacanteId;
}
