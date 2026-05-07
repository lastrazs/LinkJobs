package com.linkjobs.service;

import com.linkjobs.dto.postulacion.PostulacionEstadoRequest;
import com.linkjobs.dto.postulacion.PostulacionRequest;
import com.linkjobs.dto.postulacion.PostulacionResponse;
import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.CandidatoSkill;
import com.linkjobs.entity.CandidatoSkillId;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.Postulacion;
import com.linkjobs.entity.PostulacionEstado;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.Skill;
import com.linkjobs.entity.User;
import com.linkjobs.entity.Vacante;
import com.linkjobs.entity.VacanteSkill;
import com.linkjobs.mapper.PostulacionMapper;
import com.linkjobs.repository.CandidatoProfileRepository;
import com.linkjobs.repository.CandidatoSkillRepository;
import com.linkjobs.repository.EmpresaProfileRepository;
import com.linkjobs.repository.PostulacionRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.repository.VacanteRepository;
import com.linkjobs.service.impl.PostulacionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostulacionServiceImplTest {

    @Mock
    private PostulacionRepository postulacionRepository;
    @Mock
    private VacanteRepository vacanteRepository;
    @Mock
    private CandidatoProfileRepository candidatoProfileRepository;
    @Mock
    private EmpresaProfileRepository empresaProfileRepository;
    @Mock
    private CandidatoSkillRepository candidatoSkillRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PostulacionMapper postulacionMapper;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private PostulacionServiceImpl postulacionService;

    @Test
    void applyShouldCalculateMatchPercentage() {
        User user = User.builder().id(1L).email("candidate@test.com").role(Role.CANDIDATO).build();
        CandidatoProfile candidato = CandidatoProfile.builder().id(10L).user(user).nombre("Ana").apellido("Dev").build();
        Skill java = Skill.builder().id(100L).nombre("Java").build();
        Skill spring = Skill.builder().id(200L).nombre("Spring").build();

        Vacante vacante = new Vacante();
        vacante.setId(30L);
        vacante.setSkills(List.of(
                VacanteSkill.builder().skill(java).requerido(true).build(),
                VacanteSkill.builder().skill(spring).requerido(true).build()
        ));

        PostulacionRequest request = PostulacionRequest.builder().vacanteId(30L).build();
        PostulacionResponse response = PostulacionResponse.builder().matchPorcentaje(50).build();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(candidatoProfileRepository.findByUser(user)).thenReturn(Optional.of(candidato));
        when(vacanteRepository.findById(30L)).thenReturn(Optional.of(vacante));
        when(postulacionRepository.existsByCandidatoAndVacante(candidato, vacante)).thenReturn(false);
        when(candidatoSkillRepository.findByCandidato(candidato)).thenReturn(List.of(
                CandidatoSkill.builder()
                        .id(new CandidatoSkillId(candidato.getId(), java.getId()))
                        .candidato(candidato)
                        .skill(java)
                        .nivelAnios(2)
                        .build()
        ));
        when(postulacionRepository.save(any(Postulacion.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(postulacionMapper.toResponse(any(Postulacion.class))).thenReturn(response);

        PostulacionResponse result = postulacionService.apply(user.getEmail(), request);

        ArgumentCaptor<Postulacion> postulacionCaptor = ArgumentCaptor.forClass(Postulacion.class);
        verify(postulacionRepository).save(postulacionCaptor.capture());
        assertThat(postulacionCaptor.getValue().getMatchPorcentaje()).isEqualTo(50);
        assertThat(postulacionCaptor.getValue().getEstado()).isEqualTo(PostulacionEstado.PENDIENTE);
        assertThat(result.getMatchPorcentaje()).isEqualTo(50);
    }

    @Test
    void changeStatusShouldRejectInvalidTransition() {
        User empresaUser = User.builder().id(5L).email("empresa@test.com").role(Role.EMPRESA).build();
        EmpresaProfile empresa = EmpresaProfile.builder().id(15L).user(empresaUser).nombre("LinkJobs").build();
        Vacante vacante = new Vacante();
        vacante.setEmpresa(empresa);
        Postulacion postulacion = Postulacion.builder()
                .id(99L)
                .vacante(vacante)
                .estado(PostulacionEstado.PENDIENTE)
                .build();

        PostulacionEstadoRequest request = PostulacionEstadoRequest.builder()
                .estado(PostulacionEstado.CONTRATADO)
                .build();

        when(userRepository.findByEmail(empresaUser.getEmail())).thenReturn(Optional.of(empresaUser));
        when(empresaProfileRepository.findByUser(empresaUser)).thenReturn(Optional.of(empresa));
        when(postulacionRepository.findById(99L)).thenReturn(Optional.of(postulacion));

        assertThatThrownBy(() -> postulacionService.changeStatus(empresaUser.getEmail(), 99L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Transicion");
    }
}
