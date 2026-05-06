package com.linkjobs.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class CandidatoSkillId implements Serializable {
    private Long candidatoId;
    private Long skillId;
}
