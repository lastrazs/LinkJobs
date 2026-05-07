package com.linkjobs.dto.candidato;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CandidatoSkillResponse {
    private Long skillId;
    private String skillNombre;
    private Integer nivelAnios;
}
