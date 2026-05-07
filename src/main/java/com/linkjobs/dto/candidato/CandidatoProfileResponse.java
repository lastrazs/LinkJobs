package com.linkjobs.dto.candidato;

import java.time.Instant;

import lombok.Builder;
import lombok.Getter;


@Getter
@Builder
public class CandidatoProfileResponse {
    private Long id;
    private String nombre;
    private String apellido;
    private String ciudad;
    private String linkedin;
    private String linkedinPictureUrl;
    private String cvUrl;
    private String email;
    private Instant createdAt;
}
