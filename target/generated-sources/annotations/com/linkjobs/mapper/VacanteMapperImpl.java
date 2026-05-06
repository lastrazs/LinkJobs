package com.linkjobs.mapper;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.Vacante;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-06T12:48:58-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class VacanteMapperImpl implements VacanteMapper {

    @Override
    public Vacante toEntity(VacanteRequest request) {
        if ( request == null ) {
            return null;
        }

        Vacante.VacanteBuilder vacante = Vacante.builder();

        vacante.titulo( request.getTitulo() );
        vacante.descripcion( request.getDescripcion() );
        vacante.ciudad( request.getCiudad() );
        if ( request.getRemoto() != null ) {
            vacante.remoto( Boolean.parseBoolean( request.getRemoto() ) );
        }
        if ( request.getSalarioMin() != null ) {
            vacante.salarioMin( Integer.parseInt( request.getSalarioMin() ) );
        }
        if ( request.getSalarioMax() != null ) {
            vacante.salarioMax( Integer.parseInt( request.getSalarioMax() ) );
        }

        return vacante.build();
    }

    @Override
    public VacanteResponse toResponse(Vacante entity) {
        if ( entity == null ) {
            return null;
        }

        VacanteResponse vacanteResponse = new VacanteResponse();

        if ( entity.getEstado() != null ) {
            vacanteResponse.setEstado( entity.getEstado().name() );
        }
        vacanteResponse.setEmpresaNombre( entityEmpresaNombre( entity ) );
        vacanteResponse.setId( entity.getId() );
        vacanteResponse.setTitulo( entity.getTitulo() );
        vacanteResponse.setDescripcion( entity.getDescripcion() );
        vacanteResponse.setCiudad( entity.getCiudad() );
        if ( entity.getRemoto() != null ) {
            vacanteResponse.setRemoto( String.valueOf( entity.getRemoto() ) );
        }
        if ( entity.getSalarioMin() != null ) {
            vacanteResponse.setSalarioMin( String.valueOf( entity.getSalarioMin() ) );
        }
        if ( entity.getSalarioMax() != null ) {
            vacanteResponse.setSalarioMax( String.valueOf( entity.getSalarioMax() ) );
        }
        vacanteResponse.setCreatedAt( entity.getCreatedAt() );

        vacanteResponse.setSkills( entity.getSkills().stream().map(vs -> vs.getSkill().getNombre()).toList() );

        return vacanteResponse;
    }

    private String entityEmpresaNombre(Vacante vacante) {
        if ( vacante == null ) {
            return null;
        }
        EmpresaProfile empresa = vacante.getEmpresa();
        if ( empresa == null ) {
            return null;
        }
        String nombre = empresa.getNombre();
        if ( nombre == null ) {
            return null;
        }
        return nombre;
    }
}
