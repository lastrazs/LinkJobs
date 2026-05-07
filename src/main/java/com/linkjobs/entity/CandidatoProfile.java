package com.linkjobs.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidato_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    private String ciudad;

    private String linkedin;

    private String linkedinPictureUrl;

    private String cvUrl;
}
