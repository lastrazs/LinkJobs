package com.linkjobs.repository;

import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.CandidatoSkill;
import com.linkjobs.entity.CandidatoSkillId;
import com.linkjobs.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidatoSkillRepository extends JpaRepository<CandidatoSkill, CandidatoSkillId> {
    List<CandidatoSkill> findByCandidato(CandidatoProfile candidato);
    void deleteByCandidatoAndSkill(CandidatoProfile candidato, Skill skill);
}
