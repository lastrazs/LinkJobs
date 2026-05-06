package com.linkjobs.service;

import com.linkjobs.dto.candidato.CandidatoProfileRequest;
import com.linkjobs.dto.candidato.CandidatoProfileResponse;

public interface CandidatoProfileService {
    CandidatoProfileResponse createOrUpdate(String email, CandidatoProfileRequest request);
    CandidatoProfileResponse findByUserEmail(String email);
}
