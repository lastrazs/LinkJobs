package com.linkjobs.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "empresa_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 1024)
    private String descripcion;

    private String website;

    private String ciudad;
}
