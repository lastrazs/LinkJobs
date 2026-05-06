package com.linkjobs.repository;

import org.springframework.stereotype.Repository;
import com.linkjobs.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
}
