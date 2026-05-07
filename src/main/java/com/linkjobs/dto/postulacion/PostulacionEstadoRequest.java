package com.linkjobs.dto.postulacion;

import com.linkjobs.entity.PostulacionEstado;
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
public class PostulacionEstadoRequest {

    @NotNull(message = "El estado de la postulación es obligatorio")
    private PostulacionEstado estado;
}
