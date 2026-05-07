package com.linkjobs.service;

import com.linkjobs.dto.postulacion.PostulacionEstadoRequest;
import com.linkjobs.dto.postulacion.PostulacionRequest;
import com.linkjobs.dto.postulacion.PostulacionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostulacionService {
    Page<PostulacionResponse> findMyApplications(String email, Pageable pageable);
    Page<PostulacionResponse> findByVacanteForEmpresa(String email, Long vacanteId, Pageable pageable);
    PostulacionResponse apply(String email, PostulacionRequest request);
    PostulacionResponse changeStatus(String email, Long postulacionId, PostulacionEstadoRequest request);
}
