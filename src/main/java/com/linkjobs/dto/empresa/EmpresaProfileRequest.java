package com.linkjobs.dto.empresa;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpresaProfileRequest {
    @NotBlank(message = "El nombre de la empresa es obligatorio")
    private String nombre;
    private String descripcion;
    private String website;
    private String ciudad;
}
