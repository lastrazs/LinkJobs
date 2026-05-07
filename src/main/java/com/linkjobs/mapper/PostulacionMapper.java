package com.linkjobs.mapper;

import com.linkjobs.dto.postulacion.PostulacionResponse;
import com.linkjobs.entity.Postulacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PostulacionMapper {

    @Mapping(source = "vacante.id", target = "vacanteId")
    @Mapping(source = "vacante.titulo", target = "vacanteTitulo")
    @Mapping(source = "candidato.id", target = "candidatoId")
    @Mapping(expression = "java(postulacion.getCandidato().getNombre() + ' ' + postulacion.getCandidato().getApellido())", target = "candidatoNombre")
    PostulacionResponse toResponse(Postulacion postulacion);
}
