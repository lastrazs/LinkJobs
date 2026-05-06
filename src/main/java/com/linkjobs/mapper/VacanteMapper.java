package com.linkjobs.mapper;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.Vacante;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VacanteMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "empresa", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Vacante toEntity(VacanteRequest request);

    @Mapping(source = "estado", target = "estado")
    @Mapping(source = "empresa.nombre", target = "empresaNombre")
    @Mapping(expression = "java(entity.getSkills().stream().map(vs -> vs.getSkill().getNombre()).toList())", target = "skills")

    VacanteResponse toResponse(Vacante entity);

}
