package com.linkjobs.repository;

import org.springframework.stereotype.Repository;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface EmpresaProfileRepository extends JpaRepository<EmpresaProfile, Long> {
    Optional<EmpresaProfile> findByUser(User user);
    boolean existsByUser(User user);

    default Optional<EmpresaProfile> findByUserEmail(String email) {
        // Método helper que será implementado en el servicio
        return Optional.empty();
    }
}

