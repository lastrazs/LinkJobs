package com.linkjobs.service;

import com.linkjobs.dto.empresa.EmpresaProfileResponse;
import com.linkjobs.dto.empresa.EmpresaProfileRequest;

public interface EmpresaProfileService {
    EmpresaProfileResponse createdOrUpdate(String email, EmpresaProfileRequest request);
    EmpresaProfileResponse findByUserEmail(String email);
}
