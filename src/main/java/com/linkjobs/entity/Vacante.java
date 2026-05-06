package com.linkjobs.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vacantes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vacante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private EmpresaProfile empresa;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 2048)
    private String descripcion;

    private String ciudad;

    private Boolean remoto;

    private Integer salarioMin;

    private Integer salarioMax;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VacanteEstado estado;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "vacante", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @Builder.Default
    private List<VacanteSkill> skills = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
    }
}
