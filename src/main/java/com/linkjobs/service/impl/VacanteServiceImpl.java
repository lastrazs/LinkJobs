package com.linkjobs.service.impl;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.Skill;
import com.linkjobs.entity.User;
import com.linkjobs.entity.Vacante;
import com.linkjobs.entity.VacanteEstado;
import com.linkjobs.entity.VacanteSkill;
import com.linkjobs.mapper.VacanteMapper;
import com.linkjobs.repository.EmpresaProfileRepository;
import com.linkjobs.repository.SkillRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.repository.VacanteRepository;
import com.linkjobs.repository.specification.VacanteSpecification;
import com.linkjobs.service.VacanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class VacanteServiceImpl implements VacanteService {

    private final VacanteRepository vacanteRepository;
    private final EmpresaProfileRepository empresaProfileRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final VacanteMapper vacanteMapper;

    @Override
    @Transactional
    public VacanteResponse create(String email, VacanteRequest request) {
        EmpresaProfile empresa = getEmpresaByEmail(email);
        Vacante vacante = vacanteMapper.toEntity(request);
        vacante.setEmpresa(empresa);
        vacante.setEstado(VacanteEstado.ACTIVA);
        attachSkills(vacante, request.getSkillIds());

        return vacanteMapper.toResponse(vacanteRepository.save(vacante));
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

        vacante.getSkills().clear();
        attachSkills(vacante, request.getSkillIds());

        return vacanteMapper.toResponse(vacanteRepository.save(vacante));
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
    @Transactional(readOnly = true)
    public VacanteResponse findById(Long id) {
        Vacante vacante = vacanteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vacante no encontrada"));
        return vacanteMapper.toResponse(vacante);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VacanteResponse> findAll(
            String ciudad,
            Boolean remoto,
            List<Long> skillIds,
            Integer salarioMin,
            VacanteEstado estado,
            Pageable pageable) {
        Specification<Vacante> specification = Specification.where(VacanteSpecification.hasCiudad(ciudad))
                .and(VacanteSpecification.isRemoto(remoto))
                .and(VacanteSpecification.hasSkillIds(skillIds))
                .and(VacanteSpecification.hasSalarioMinimo(salarioMin))
                .and(VacanteSpecification.hasEstado(estado));

        return vacanteRepository.findAll(specification, pageable).map(vacanteMapper::toResponse);
    }

    private EmpresaProfile getEmpresaByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return empresaProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Perfil de empresa no encontrado"));
    }

    private void attachSkills(Vacante vacante, List<Long> skillIds) {
        Set<Long> uniqueSkillIds = new LinkedHashSet<>(skillIds);
        List<Skill> skills = skillRepository.findAllById(uniqueSkillIds);

        if (skills.size() != uniqueSkillIds.size()) {
            throw new IllegalArgumentException("Una o mas skills no existen");
        }

        for (Skill skill : skills) {
            vacante.getSkills().add(VacanteSkill.builder()
                    .vacante(vacante)
                    .skill(skill)
                    .requerido(true)
                    .build());
        }
    }
}
