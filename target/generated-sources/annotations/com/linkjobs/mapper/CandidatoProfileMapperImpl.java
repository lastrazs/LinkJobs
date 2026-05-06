package com.linkjobs.mapper;

import com.linkjobs.dto.candidato.CandidatoProfileRequest;
import com.linkjobs.dto.candidato.CandidatoProfileResponse;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.User;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-06T12:22:05-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class CandidatoProfileMapperImpl implements CandidatoProfileMapper {

    @Override
    public CandidatoProfile toEntity(CandidatoProfileRequest request) {
        if ( request == null ) {
            return null;
        }

        CandidatoProfile.CandidatoProfileBuilder candidatoProfile = CandidatoProfile.builder();

        candidatoProfile.nombre( request.getNombre() );
        candidatoProfile.apellido( request.getApellido() );
        candidatoProfile.ciudad( request.getCiudad() );
        candidatoProfile.linkedin( request.getLinkedin() );
        candidatoProfile.cvUrl( request.getCvUrl() );

        return candidatoProfile.build();
    }

    @Override
    public CandidatoProfileResponse toResponse(CandidatoProfile entity) {
        if ( entity == null ) {
            return null;
        }

        CandidatoProfileResponse.CandidatoProfileResponseBuilder candidatoProfileResponse = CandidatoProfileResponse.builder();

        candidatoProfileResponse.email( entityUserEmail( entity ) );
        candidatoProfileResponse.createdAt( entityUserCreatedAt( entity ) );
        candidatoProfileResponse.id( entity.getId() );
        candidatoProfileResponse.nombre( entity.getNombre() );
        candidatoProfileResponse.apellido( entity.getApellido() );
        candidatoProfileResponse.ciudad( entity.getCiudad() );
        candidatoProfileResponse.linkedin( entity.getLinkedin() );
        candidatoProfileResponse.cvUrl( entity.getCvUrl() );

        return candidatoProfileResponse.build();
    }

    private String entityUserEmail(CandidatoProfile candidatoProfile) {
        if ( candidatoProfile == null ) {
            return null;
        }
        User user = candidatoProfile.getUser();
        if ( user == null ) {
            return null;
        }
        String email = user.getEmail();
        if ( email == null ) {
            return null;
        }
        return email;
    }

    private Instant entityUserCreatedAt(CandidatoProfile candidatoProfile) {
        if ( candidatoProfile == null ) {
            return null;
        }
        User user = candidatoProfile.getUser();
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
