package com.linkjobs.service.impl;

import com.linkjobs.dto.postulacion.PostulacionEstadoRequest;
import com.linkjobs.dto.postulacion.PostulacionRequest;
import com.linkjobs.dto.postulacion.PostulacionResponse;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.Postulacion;
import com.linkjobs.entity.PostulacionEstado;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.User;
import com.linkjobs.entity.Vacante;
import com.linkjobs.mapper.PostulacionMapper;
import com.linkjobs.repository.CandidatoProfileRepository;
import com.linkjobs.repository.CandidatoSkillRepository;
import com.linkjobs.repository.EmpresaProfileRepository;
import com.linkjobs.repository.PostulacionRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.repository.VacanteRepository;
import com.linkjobs.service.EmailService;
import com.linkjobs.service.PostulacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostulacionServiceImpl implements PostulacionService {

    private static final Map<PostulacionEstado, Set<PostulacionEstado>> ALLOWED_TRANSITIONS =
            new EnumMap<>(PostulacionEstado.class);

    static {
        ALLOWED_TRANSITIONS.put(PostulacionEstado.PENDIENTE, Set.of(PostulacionEstado.REVISADO));
        ALLOWED_TRANSITIONS.put(PostulacionEstado.REVISADO, Set.of(PostulacionEstado.ENTREVISTA));
        ALLOWED_TRANSITIONS.put(PostulacionEstado.ENTREVISTA, Set.of(PostulacionEstado.RECHAZADO, PostulacionEstado.CONTRATADO));
        ALLOWED_TRANSITIONS.put(PostulacionEstado.RECHAZADO, Set.of());
        ALLOWED_TRANSITIONS.put(PostulacionEstado.CONTRATADO, Set.of());
    }

    private final PostulacionRepository postulacionRepository;
    private final VacanteRepository vacanteRepository;
    private final CandidatoProfileRepository candidatoProfileRepository;
    private final EmpresaProfileRepository empresaProfileRepository;
    private final CandidatoSkillRepository candidatoSkillRepository;
    private final UserRepository userRepository;
    private final PostulacionMapper postulacionMapper;
    private final EmailService emailService;

    @Override
    @Transactional(readOnly = true)
    public Page<PostulacionResponse> findMyApplications(String email, Pageable pageable) {
        User user = findUserByEmail(email);
        validateRole(user, Role.CANDIDATO);

        CandidatoProfile candidato = candidatoProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Perfil de candidato no encontrado"));

        return postulacionRepository.findByCandidato(candidato, pageable)
                .map(postulacionMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostulacionResponse> findByVacanteForEmpresa(String email, Long vacanteId, Pageable pageable) {
        EmpresaProfile empresa = getEmpresaByEmail(email);
        Vacante vacante = findVacanteOwnedByEmpresa(vacanteId, empresa);
        return postulacionRepository.findByVacante(vacante, pageable).map(postulacionMapper::toResponse);
    }

    @Override
    @Transactional
    public PostulacionResponse apply(String email, PostulacionRequest request) {
        User user = findUserByEmail(email);
        validateRole(user, Role.CANDIDATO);

        CandidatoProfile candidato = candidatoProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Perfil de candidato no encontrado"));

        Vacante vacante = vacanteRepository.findById(request.getVacanteId())
                .orElseThrow(() -> new IllegalArgumentException("Vacante no encontrada"));

        if (postulacionRepository.existsByCandidatoAndVacante(candidato, vacante)) {
            throw new IllegalArgumentException("Ya te has postulado a esta vacante");
        }

        int matchPorcentaje = calcularMatch(vacante, candidato);

        Postulacion postulacion = Postulacion.builder()
                .candidato(candidato)
                .vacante(vacante)
                .estado(PostulacionEstado.PENDIENTE)
                .matchPorcentaje(matchPorcentaje)
                .build();

        return postulacionMapper.toResponse(postulacionRepository.save(postulacion));
    }

    @Override
    @Transactional
    public PostulacionResponse changeStatus(String email, Long postulacionId, PostulacionEstadoRequest request) {
        EmpresaProfile empresa = getEmpresaByEmail(email);

        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new IllegalArgumentException("Postulacion no encontrada"));

        if (!postulacion.getVacante().getEmpresa().getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("No tienes permiso para cambiar el estado de esta postulacion");
        }

        validateTransition(postulacion.getEstado(), request.getEstado());
        postulacion.setEstado(request.getEstado());

        Postulacion saved = postulacionRepository.save(postulacion);
        emailService.sendPostulacionEstadoCambio(saved);
        return postulacionMapper.toResponse(saved);
    }

    /**
     * El match se calcula sobre skills requeridas de la vacante.
     * Si la vacante exige 4 skills y el candidato tiene 3 de ellas, el resultado es 75.
     */
    private int calcularMatch(Vacante vacante, CandidatoProfile candidato) {
        List<Long> skillIdsDeCandidato = candidatoSkillRepository.findByCandidato(candidato).stream()
                .map(candidatoSkill -> candidatoSkill.getSkill().getId())
                .toList();

        List<Long> skillIdsRequeridas = vacante.getSkills().stream()
                .filter(vs -> Boolean.TRUE.equals(vs.getRequerido()))
                .map(vs -> vs.getSkill().getId())
                .toList();

        if (skillIdsRequeridas.isEmpty()) {
            return 0;
        }

        Set<Long> coincidencias = skillIdsDeCandidato.stream()
                .filter(skillIdsRequeridas::contains)
                .collect(Collectors.toSet());

        return (int) Math.round(coincidencias.size() * 100.0 / skillIdsRequeridas.size());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    private EmpresaProfile getEmpresaByEmail(String email) {
        User user = findUserByEmail(email);
        validateRole(user, Role.EMPRESA);
        return empresaProfileRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Perfil de empresa no encontrado"));
    }

    private Vacante findVacanteOwnedByEmpresa(Long vacanteId, EmpresaProfile empresa) {
        Vacante vacante = vacanteRepository.findById(vacanteId)
                .orElseThrow(() -> new IllegalArgumentException("Vacante no encontrada"));

        if (!vacante.getEmpresa().getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("No tienes permiso para ver las postulaciones de esta vacante");
        }

        return vacante;
    }

    private void validateRole(User user, Role esperado) {
        if (user.getRole() != esperado) {
            throw new IllegalArgumentException("No tienes permiso para ejecutar esta accion");
        }
    }

    private void validateTransition(PostulacionEstado actual, PostulacionEstado nuevo) {
        Set<PostulacionEstado> siguientesEstados = ALLOWED_TRANSITIONS.getOrDefault(actual, Set.of());
        if (!siguientesEstados.contains(nuevo)) {
            throw new IllegalArgumentException(
                    "Transicion de estado no permitida: " + actual + " -> " + nuevo);
        }
    }
}
