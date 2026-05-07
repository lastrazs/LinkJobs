package com.linkjobs.service;

import com.linkjobs.dto.candidato.CandidatoSkillRequest;
import com.linkjobs.dto.candidato.CandidatoSkillResponse;

import java.util.List;

public interface CandidatoSkillService {
    List<CandidatoSkillResponse> createSkills(String email, List<CandidatoSkillRequest> request);
    List<CandidatoSkillResponse> replaceSkills(String email, List<CandidatoSkillRequest> request);
    List<CandidatoSkillResponse> findSkills(String email);
    void deleteSkill(String email, Long skillId);
}
