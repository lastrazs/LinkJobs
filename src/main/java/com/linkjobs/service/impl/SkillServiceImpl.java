package com.linkjobs.service.impl;

import com.linkjobs.dto.skill.SkillRequest;
import com.linkjobs.dto.skill.SkillResponse;
import com.linkjobs.entity.Skill;
import com.linkjobs.mapper.SkillMapper;
import com.linkjobs.repository.SkillRepository;
import com.linkjobs.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {
    private final SkillRepository skillRepository;
    private final SkillMapper skillMapper;

    @Override
    @Transactional
    public SkillResponse create(SkillRequest request) {
        if (skillRepository.existsByNombre(request.getNombre())) {
            throw new IllegalArgumentException("Skill with name '" + request.getNombre() + "' already exists");
        }
        Skill skill = skillMapper.toEntity(request);
        skill = skillRepository.save(skill);
        return skillMapper.toResponse(skill);
    }

    @Override
    @Transactional
    public SkillResponse update(Long id, SkillRequest request) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Skill with id '" + id + "' not found"));
        if (!skill.getNombre().equals(request.getNombre()) && skillRepository.existsByNombre(request.getNombre())) {
            throw new IllegalArgumentException("Skill with name '" + request.getNombre() + "' already exists");
        }
        skill.setNombre(request.getNombre());
        skill = skillRepository.save(skill);
        return skillMapper.toResponse(skill);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!skillRepository.existsById(id)) {
            throw new IllegalArgumentException("Skill with id '" + id + "' not found");
        }
        skillRepository.deleteById(id);
    }

    @Override
    public SkillResponse findById(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Skill with id '" + id + "' not found"));
        return skillMapper.toResponse(skill);
    }

    @Override
    public Page<SkillResponse> findAll(Pageable pageable) {
        return skillRepository.findAll(pageable).map(skillMapper::toResponse);
    }
    @Override
    public List<SkillResponse> findAll(){
        return skillRepository.findAll().stream()
            .map(skillMapper::toResponse)
            .toList();
    }
}
