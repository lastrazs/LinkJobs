package com.linkjobs.controller;

import com.linkjobs.entity.CandidatoProfile;
import com.linkjobs.entity.CandidatoSkill;
import com.linkjobs.entity.CandidatoSkillId;
import com.linkjobs.entity.EmpresaProfile;
import com.linkjobs.entity.Role;
import com.linkjobs.entity.Skill;
import com.linkjobs.entity.User;
import com.linkjobs.entity.Vacante;
import com.linkjobs.entity.VacanteEstado;
import com.linkjobs.entity.VacanteSkill;
import com.linkjobs.repository.CandidatoProfileRepository;
import com.linkjobs.repository.CandidatoSkillRepository;
import com.linkjobs.repository.EmpresaProfileRepository;
import com.linkjobs.repository.SkillRepository;
import com.linkjobs.repository.UserRepository;
import com.linkjobs.repository.VacanteRepository;
import com.linkjobs.security.JwtUtil;
import com.linkjobs.support.AbstractPostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PostulacionIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidatoProfileRepository candidatoProfileRepository;

    @Autowired
    private EmpresaProfileRepository empresaProfileRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private VacanteRepository vacanteRepository;

    @Autowired
    private CandidatoSkillRepository candidatoSkillRepository;

    @BeforeEach
    void cleanData() {
        candidatoSkillRepository.deleteAll();
        vacanteRepository.deleteAll();
        candidatoProfileRepository.deleteAll();
        empresaProfileRepository.deleteAll();
        userRepository.deleteAll();
        skillRepository.deleteAll();
    }

    @Test
    void applyShouldPersistCalculatedMatchPercentage() throws Exception {
        User candidatoUser = userRepository.save(User.builder()
                .email("candidate@test.com")
                .password("secret")
                .role(Role.CANDIDATO)
                .build());

        User empresaUser = userRepository.save(User.builder()
                .email("empresa@test.com")
                .password("secret")
                .role(Role.EMPRESA)
                .build());

        CandidatoProfile candidato = candidatoProfileRepository.save(CandidatoProfile.builder()
                .user(candidatoUser)
                .nombre("Ana")
                .apellido("Dev")
                .ciudad("Bogota")
                .build());

        EmpresaProfile empresa = empresaProfileRepository.save(EmpresaProfile.builder()
                .user(empresaUser)
                .nombre("LinkJobs")
                .descripcion("Hiring developers")
                .build());

        Skill java = skillRepository.save(Skill.builder().nombre("Java").build());
        Skill spring = skillRepository.save(Skill.builder().nombre("Spring").build());

        candidatoSkillRepository.save(CandidatoSkill.builder()
                .id(new CandidatoSkillId(candidato.getId(), java.getId()))
                .candidato(candidato)
                .skill(java)
                .nivelAnios(3)
                .build());

        Vacante vacante = Vacante.builder()
                .empresa(empresa)
                .titulo("Backend Developer")
                .descripcion("Spring Boot 3")
                .ciudad("Bogota")
                .remoto(true)
                .salarioMin(4000)
                .salarioMax(6000)
                .estado(VacanteEstado.ACTIVA)
                .build();

        vacante.setSkills(List.of(
                VacanteSkill.builder().vacante(vacante).skill(java).requerido(true).build(),
                VacanteSkill.builder().vacante(vacante).skill(spring).requerido(true).build()
        ));

        Vacante savedVacante = vacanteRepository.save(vacante);
        String token = jwtUtil.generateAccessToken(candidatoUser);

        String body = """
                {
                  "vacanteId": %d
                }
                """.formatted(savedVacante.getId());

        mockMvc.perform(post("/postulaciones")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.matchPorcentaje").value(50));
    }
}
