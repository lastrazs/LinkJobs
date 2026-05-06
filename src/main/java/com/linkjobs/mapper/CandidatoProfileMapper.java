package com.linkjobs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.linkjobs.dto.candidato.CandidatoProfileRequest;
import com.linkjobs.dto.candidato.CandidatoProfileResponse;
import com.linkjobs.entity.CandidatoProfile;

@Mapper(componentModel = "spring")
public interface CandidatoProfileMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target= "user", ignore = true)
    CandidatoProfile toEntity(CandidatoProfileRequest request);
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.createdAt", target = "createdAt")
    CandidatoProfileResponse toResponse(CandidatoProfile entity);


}
