package com.linkjobs.service;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.VacanteEstado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VacanteService {
    VacanteResponse create(String email, VacanteRequest request);
    VacanteResponse update(String email, Long id, VacanteRequest request);
    void delete(String email, Long id);
    VacanteResponse findById(Long id);
    Page<VacanteResponse> findAll(
            String ciudad,
            Boolean remoto,
            List<Long> skillIds,
            Integer salarioMin,
            VacanteEstado estado,
            Pageable pageable);
}
