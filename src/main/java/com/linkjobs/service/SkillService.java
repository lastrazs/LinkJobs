package com.linkjobs.service;

import com.linkjobs.dto.skill.SkillRequest;
import com.linkjobs.dto.skill.SkillResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SkillService {
    SkillResponse create(SkillRequest request);
    SkillResponse update(Long id, SkillRequest request);
    void delete(Long id);
    SkillResponse findById(Long id);
    Page<SkillResponse> findAll(Pageable pageable);
    List<SkillResponse> findAll();
}
