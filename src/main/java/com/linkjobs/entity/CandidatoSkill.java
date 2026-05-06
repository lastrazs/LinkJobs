package com.linkjobs.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidato_skills")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoSkill {

    @EmbeddedId
    private CandidatoSkillId id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId("candidatoId")
    @JoinColumn(name = "candidato_id", nullable = false)
    private CandidatoProfile candidato;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false)
    private Integer nivelAnios;
}
