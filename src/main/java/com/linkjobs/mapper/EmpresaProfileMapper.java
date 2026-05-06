package com.linkjobs.mapper;

import com.linkjobs.dto.empresa.EmpresaProfileRequest;
import com.linkjobs.dto.empresa.EmpresaProfileResponse;
import com.linkjobs.entity.EmpresaProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmpresaProfileMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nombre", ignore = true)
    EmpresaProfile toEntity(EmpresaProfileRequest request);

    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.createdAt", target = "createdAt")
    EmpresaProfileResponse toResponse(EmpresaProfile entity);
}
