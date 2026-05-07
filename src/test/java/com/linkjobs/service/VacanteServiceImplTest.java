package com.linkjobs.service;

import com.linkjobs.dto.vacante.VacanteRequest;
import com.linkjobs.dto.vacante.VacanteResponse;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.Skill;
import com.linkjobs.entity.User;
import com.linkjobs.entity.Vacante;
import com.linkjobs.entity.VacanteEstado;
import com.linkjobs.mapper.VacanteMapper;
import com.linkjobs.repository.EmpresaProfileRepository;
import com.linkjobs.repository.SkillRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.repository.VacanteRepository;
import com.linkjobs.service.impl.VacanteServiceImpl;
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
class VacanteServiceImplTest {

    @Mock
    private VacanteRepository vacanteRepository;
    @Mock
    private EmpresaProfileRepository empresaProfileRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SkillRepository skillRepository;
    @Mock
    private VacanteMapper vacanteMapper;

    @InjectMocks
    private VacanteServiceImpl vacanteService;

    @Test
    void createShouldAttachEmpresaSkillsAndDefaultState() {
        VacanteRequest request = new VacanteRequest();
        request.setTitulo("Backend Java");
        request.setRemoto(true);
        request.setSkillIds(List.of(1L, 2L));

        User user = User.builder().id(10L).email("empresa@test.com").role(Role.EMPRESA).build();
        EmpresaProfile empresa = EmpresaProfile.builder().id(20L).user(user).nombre("LinkJobs").build();
        Vacante vacante = new Vacante();
        Vacante savedVacante = new Vacante();
        VacanteResponse response = new VacanteResponse();
        Skill java = Skill.builder().id(1L).nombre("Java").build();
        Skill spring = Skill.builder().id(2L).nombre("Spring").build();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(empresaProfileRepository.findByUser(user)).thenReturn(Optional.of(empresa));
        when(vacanteMapper.toEntity(request)).thenReturn(vacante);
        when(skillRepository.findAllById(any(Iterable.class))).thenReturn(List.of(java, spring));
        when(vacanteRepository.save(vacante)).thenReturn(savedVacante);
        when(vacanteMapper.toResponse(savedVacante)).thenReturn(response);

        VacanteResponse result = vacanteService.create(user.getEmail(), request);

        ArgumentCaptor<Vacante> captor = ArgumentCaptor.forClass(Vacante.class);
        verify(vacanteRepository).save(captor.capture());
        assertThat(captor.getValue().getEmpresa()).isEqualTo(empresa);
        assertThat(captor.getValue().getEstado()).isEqualTo(VacanteEstado.ACTIVA);
        assertThat(captor.getValue().getSkills()).hasSize(2);
        assertThat(result).isSameAs(response);
    }

    @Test
    void updateShouldRejectEditionWhenEmpresaIsNotOwner() {
        VacanteRequest request = new VacanteRequest();
        request.setTitulo("Backend Java");
        request.setSkillIds(List.of(1L));

        User user = User.builder().id(1L).email("empresa@test.com").role(Role.EMPRESA).build();
        EmpresaProfile owner = EmpresaProfile.builder().id(99L).nombre("Otra empresa").build();
        EmpresaProfile requester = EmpresaProfile.builder().id(100L).user(user).nombre("LinkJobs").build();
        Vacante vacante = new Vacante();
        vacante.setEmpresa(owner);

        when(vacanteRepository.findById(5L)).thenReturn(Optional.of(vacante));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(empresaProfileRepository.findByUser(user)).thenReturn(Optional.of(requester));

        assertThatThrownBy(() -> vacanteService.update(user.getEmail(), 5L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("permiso");
    }
}
