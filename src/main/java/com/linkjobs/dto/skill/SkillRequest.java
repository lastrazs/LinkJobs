package com.linkjobs.dto.skill;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkillRequest {
    @NotBlank(message = "El nombre de la skill es obligatorio")
    private String nombre;
}
