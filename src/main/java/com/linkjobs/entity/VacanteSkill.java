package com.linkjobs.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vacante_skills", uniqueConstraints = {@UniqueConstraint(columnNames = {"vacante_id", "skill_id"})})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VacanteSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vacante_id", nullable = false)
    private Vacante vacante;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false)
    private Boolean requerido;
}
