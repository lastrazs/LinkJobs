package com.linkjobs.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.User;

import java.util.Optional;

public interface CandidatoProfileRepository extends JpaRepository<CandidatoProfile, Long> {
    Optional<CandidatoProfile> findByUser(User user);
    boolean existsByUser(User user);

    default Optional<CandidatoProfile> findByUserEmail(String email) {
        // Método helper que será implementado en el servicio
        return Optional.empty();
    }
}
