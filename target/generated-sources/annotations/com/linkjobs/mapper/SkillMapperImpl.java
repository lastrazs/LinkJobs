package com.linkjobs.mapper;

import com.linkjobs.dto.skill.SkillRequest;
import com.linkjobs.dto.skill.SkillResponse;
import com.linkjobs.entity.Skill;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-06T12:05:26-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class SkillMapperImpl implements SkillMapper {

    @Override
    public Skill toEntity(SkillRequest request) {
        if ( request == null ) {
            return null;
        }

        Skill.SkillBuilder skill = Skill.builder();

        skill.nombre( request.getNombre() );

        return skill.build();
    }

    @Override
    public SkillResponse toResponse(Skill entity) {
        if ( entity == null ) {
            return null;
        }

        SkillResponse skillResponse = new SkillResponse();

        skillResponse.setId( entity.getId() );
        skillResponse.setNombre( entity.getNombre() );

        return skillResponse;
    }
}
