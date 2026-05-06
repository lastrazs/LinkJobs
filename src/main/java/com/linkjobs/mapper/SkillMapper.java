package com.linkjobs.mapper;

import com.linkjobs.dto.skill.SkillRequest;
import com.linkjobs.dto.skill.SkillResponse;
import com.linkjobs.entity.Skill;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SkillMapper {
    Skill toEntity(SkillRequest request);
    SkillResponse toResponse(Skill entity);
}
