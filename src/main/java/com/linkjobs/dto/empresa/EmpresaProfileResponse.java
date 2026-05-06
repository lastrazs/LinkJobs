package com.linkjobs.dto.empresa;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class EmpresaProfileResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private String website;
    private String ciudad;
    private String email;
    private Instant createdAt;
}