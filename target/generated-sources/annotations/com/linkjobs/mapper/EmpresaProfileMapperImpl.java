package com.linkjobs.mapper;

import com.linkjobs.dto.empresa.EmpresaProfileRequest;
import com.linkjobs.dto.empresa.EmpresaProfileResponse;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.User;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-06T12:05:26-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class EmpresaProfileMapperImpl implements EmpresaProfileMapper {

    @Override
    public EmpresaProfile toEntity(EmpresaProfileRequest request) {
        if ( request == null ) {
            return null;
        }

        EmpresaProfile.EmpresaProfileBuilder empresaProfile = EmpresaProfile.builder();

        empresaProfile.ciudad( request.getCiudad() );
        empresaProfile.descripcion( request.getDescripcion() );
        empresaProfile.website( request.getWebsite() );

        return empresaProfile.build();
    }

    @Override
    public EmpresaProfileResponse toResponse(EmpresaProfile entity) {
        if ( entity == null ) {
            return null;
        }

        EmpresaProfileResponse empresaProfileResponse = new EmpresaProfileResponse();

        empresaProfileResponse.setEmail( entityUserEmail( entity ) );
        empresaProfileResponse.setCreatedAt( entityUserCreatedAt( entity ) );
        empresaProfileResponse.setCiudad( entity.getCiudad() );
        empresaProfileResponse.setDescripcion( entity.getDescripcion() );
        empresaProfileResponse.setId( entity.getId() );
        empresaProfileResponse.setNombre( entity.getNombre() );
        empresaProfileResponse.setWebsite( entity.getWebsite() );

        return empresaProfileResponse;
    }

    private String entityUserEmail(EmpresaProfile empresaProfile) {
        if ( empresaProfile == null ) {
            return null;
        }
        User user = empresaProfile.getUser();
        if ( user == null ) {
            return null;
        }
        String email = user.getEmail();
        if ( email == null ) {
            return null;
        }
        return email;
    }

    private Instant entityUserCreatedAt(EmpresaProfile empresaProfile) {
        if ( empresaProfile == null ) {
            return null;
        }
        User user = empresaProfile.getUser();
        if ( user == null ) {
            return null;
        }
        Instant createdAt = user.getCreatedAt();
        if ( createdAt == null ) {
            return null;
        }
        return createdAt;
    }
}
