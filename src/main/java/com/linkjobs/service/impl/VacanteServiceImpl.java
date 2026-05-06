package com.linkjobs.service.impl;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.*;
import com.linkjobs.mapper.VacanteMapper;
import com.linkjobs.repository.*;
import com.linkjobs.service.VacanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VacanteServiceImpl implements VacanteService {

    private final VacanteRepository vacanteRepository;
    private final EmpresaProfileRepository empresaProfileRepository;
    private final SkillRepository skillRepository;
    private final VacanteMapper vacanteMapper;

    @Override
    @Transactional
    public VacanteResponse create(String email, VacanteRequest request) {
        EmpresaProfile empresa = getEmpresaByEmail(email);
        Vacante vacante = vacanteMapper.toEntity(request);
        vacante.setEmpresa(empresa);
        vacante.setEstado(VacanteEstado.ACTIVA);

        // Agregar skills requeridas
        List<Skill> skills = skillRepository.findAllById(request.getSkillIds());
        if (skills.size() != request.getSkillIds().size()) {
            throw new IllegalArgumentException("Una o más skills no existen");
        }
        for (Skill skill : skills) {
            VacanteSkill vacanteSkill = VacanteSkill.builder()
                    .vacante(vacante)
                    .skill(skill)
                    .requerido(true)  // Por defecto requeridas
                    .build();
            vacante.getSkills().add(vacanteSkill);
        }

        Vacante saved = vacanteRepository.save(vacante);
        return vacanteMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public VacanteResponse update(String email, Long id, VacanteRequest request) {
        Vacante vacante = vacanteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vacante no encontrada"));
        EmpresaProfile empresa = getEmpresaByEmail(email);
        if (!vacante.getEmpresa().getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("No tienes permiso para editar esta vacante");
        }

        vacante.setTitulo(request.getTitulo());
        vacante.setDescripcion(request.getDescripcion());
        vacante.setCiudad(request.getCiudad());
        vacante.setRemoto(request.getRemoto());
        vacante.setSalarioMin(request.getSalarioMin());
        vacante.setSalarioMax(request.getSalarioMax());

        // Actualizar skills (simplificado, podrías mejorar)
        vacante.getSkills().clear();
        List<Skill> skills = skillRepository.findAllById(request.getSkillIds());
        for (Skill skill : skills) {
            VacanteSkill vacanteSkill = VacanteSkill.builder()
                    .vacante(vacante)
                    .skill(skill)
                    .requerido(true)
                    .build();
            vacante.getSkills().add(vacanteSkill);
        }

        Vacante saved = vacanteRepository.save(vacante);
        return vacanteMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String email, Long id) {
        Vacante vacante = vacanteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vacante no encontrada"));
        EmpresaProfile empresa = getEmpresaByEmail(email);
        if (!vacante.getEmpresa().getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("No tienes permiso para eliminar esta vacante");
        }
        vacanteRepository.delete(vacante);
    }

    @Override
    public VacanteResponse findById(Long id) {
        Vacante vacante = vacanteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vacante no encontrada"));
        return vacanteMapper.toResponse(vacante);
    }

    @Override
    public Page<VacanteResponse> findAll(Pageable pageable) {
        return vacanteRepository.findAll(pageable).map(vacanteMapper::toResponse);
    }

    private EmpresaProfile getEmpresaByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return empresaProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Perfil de empresa no encontrado"));
    }
}