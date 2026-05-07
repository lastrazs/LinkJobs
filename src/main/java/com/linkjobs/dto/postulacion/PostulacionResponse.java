package com.linkjobs.dto.postulacion;

import com.linkjobs.entity.PostulacionEstado;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostulacionResponse {

    private Long id;
    private Long vacanteId;
    private String vacanteTitulo;
    private Long candidatoId;
    private String candidatoNombre;
    private PostulacionEstado estado;
    private Integer matchPorcentaje;
    private Instant createdAt;
    private Instant updatedAt;
}
