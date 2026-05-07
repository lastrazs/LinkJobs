package com.linkjobs.repository;

import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.Postulacion;
import com.linkjobs.entity.Vacante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {
    boolean existsByCandidatoAndVacante(CandidatoProfile candidato, Vacante vacante);
    Page<Postulacion> findByCandidato(CandidatoProfile candidato, Pageable pageable);
    Page<Postulacion> findByVacante(Vacante vacante, Pageable pageable);
}
