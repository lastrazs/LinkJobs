package com.linkjobs.service;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VacanteService {
    VacanteResponse create(String email, VacanteRequest request);
    VacanteResponse update(String email, Long id, VacanteRequest request);
    void delete(String email, Long id);
    VacanteResponse findById(Long id);
    Page<VacanteResponse> findAll(Pageable pageable);
}
