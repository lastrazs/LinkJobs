package com.linkjobs.service;

import com.linkjobs.entity.Postulacion;

public interface EmailService {
    void sendPostulacionEstadoCambio(Postulacion postulacion);
}
