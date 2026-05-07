package com.linkjobs.service.impl;

import com.linkjobs.dto.candidato.CandidatoSkillRequest;
import com.linkjobs.dto.candidato.CandidatoSkillResponse;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.CandidatoSkill;
import com.linkjobs.entity.CandidatoSkillId;
import com.linkjobs.entity.Skill;
import com.linkjobs.entity.User;
import com.linkjobs.repository.CandidatoProfileRepository;
import com.linkjobs.repository.CandidatoSkillRepository;
import com.linkjobs.repository.SkillRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.service.CandidatoSkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CandidatoSkillServiceImpl implements CandidatoSkillService {

    private final CandidatoSkillRepository candidatoSkillRepository;
    private final CandidatoProfileRepository candidatoProfileRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public List<CandidatoSkillResponse> createSkills(String email, List<CandidatoSkillRequest> request) {
        CandidatoProfile candidato = getCandidatoByEmail(email);
        Map<Long, CandidatoSkillRequest> requestBySkillId = validateUniqueRequest(request);

        List<CandidatoSkill> currentSkills = candidatoSkillRepository.findByCandidato(candidato);
        Map<Long, CandidatoSkill> currentBySkillId = new LinkedHashMap<>();
        for (CandidatoSkill currentSkill : currentSkills) {
            currentBySkillId.put(currentSkill.getSkill().getId(), currentSkill);
        }

        for (CandidatoSkillRequest skillRequest : requestBySkillId.values()) {
            Skill skill = findSkill(skillRequest.getSkillId());
            CandidatoSkill candidatoSkill = currentBySkillId.get(skill.getId());

            if (candidatoSkill == null) {
                candidatoSkill = CandidatoSkill.builder()
                        .id(new CandidatoSkillId(candidato.getId(), skill.getId()))
                        .candidato(candidato)
                        .skill(skill)
                        .nivelAnios(skillRequest.getNivelAnios())
                        .build();
            } else {
                candidatoSkill.setNivelAnios(skillRequest.getNivelAnios());
            }

            candidatoSkillRepository.save(candidatoSkill);
        }

        return mapResponses(candidatoSkillRepository.findByCandidato(candidato));
    }

    @Override
    @Transactional
    public List<CandidatoSkillResponse> replaceSkills(String email, List<CandidatoSkillRequest> request) {
        CandidatoProfile candidato = getCandidatoByEmail(email);
        Map<Long, CandidatoSkillRequest> requestBySkillId = validateUniqueRequest(request);

        candidatoSkillRepository.deleteAll(candidatoSkillRepository.findByCandidato(candidato));

        List<CandidatoSkill> newSkills = new ArrayList<>();
        for (CandidatoSkillRequest skillRequest : requestBySkillId.values()) {
            Skill skill = findSkill(skillRequest.getSkillId());
            newSkills.add(CandidatoSkill.builder()
                    .id(new CandidatoSkillId(candidato.getId(), skill.getId()))
                    .candidato(candidato)
                    .skill(skill)
                    .nivelAnios(skillRequest.getNivelAnios())
                    .build());
        }

        return mapResponses(candidatoSkillRepository.saveAll(newSkills));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidatoSkillResponse> findSkills(String email) {
        return mapResponses(candidatoSkillRepository.findByCandidato(getCandidatoByEmail(email)));
    }

    @Override
    @Transactional
    public void deleteSkill(String email, Long skillId) {
        CandidatoProfile candidato = getCandidatoByEmail(email);
        Skill skill = findSkill(skillId);
        candidatoSkillRepository.deleteByCandidatoAndSkill(candidato, skill);
    }

    private CandidatoProfile getCandidatoByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        return candidatoProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Perfil de candidato no encontrado"));
    }

    private Skill findSkill(Long skillId) {
        return skillRepository.findById(skillId)
                .orElseThrow(() -> new IllegalArgumentException("Skill no encontrada: " + skillId));
    }

    private Map<Long, CandidatoSkillRequest> validateUniqueRequest(List<CandidatoSkillRequest> request) {
        if (request == null || request.isEmpty()) {
            throw new IllegalArgumentException("Debes enviar al menos una skill");
        }

        Map<Long, CandidatoSkillRequest> requestBySkillId = new LinkedHashMap<>();
        for (CandidatoSkillRequest skillRequest : request) {
            if (requestBySkillId.putIfAbsent(skillRequest.getSkillId(), skillRequest) != null) {
                throw new IllegalArgumentException("No puedes repetir skills en la misma solicitud");
            }
        }

        return requestBySkillId;
    }

    private List<CandidatoSkillResponse> mapResponses(List<CandidatoSkill> skills) {
        return skills.stream()
                .map(skill -> CandidatoSkillResponse.builder()
                        .skillId(skill.getSkill().getId())
                        .skillNombre(skill.getSkill().getNombre())
                        .nivelAnios(skill.getNivelAnios())
                        .build())
                .toList();
    }
}
