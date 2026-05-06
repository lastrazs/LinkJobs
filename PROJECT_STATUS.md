# LinkJobs API - Estado del Proyecto (POST Sprint 2)

## 🎯 Objetivo General
Crear un backend REST completo para una plataforma de ofertas laborales (portal de empleo) con dos tipos de usuarios: EMPRESA (publica vacantes) y CANDIDATO (aplica a vacantes).

---

## ✅ Completado - Sprint 1 & Sprint 2

### Sprint 1 (Semana 1)
- [x] Setup Maven con todas las dependencias
- [x] Spring Boot 3.2 + Java 17 configurado
- [x] Entidades JPA con relaciones (User, EmpresaProfile, CandidatoProfile, Skill, etc.)
- [x] Flyway migrations (V1, V2, V3) para estructura DB
- [x] Autenticación JWT completa:
  - [x] Registro de usuarios (EMPRESA/CANDIDATO)
  - [x] Login con tokens
  - [x] Refresh token (7 días)
  - [x] Access token (1 hora)
- [x] Spring Security 6 configurado
- [x] Excepciones globales (@ControllerAdvice)

### Sprint 2 (Semana 2)
- [x] CRUD Skills (catálogo)
  - [x] Crear skill
  - [x] Actualizar skill
  - [x] Eliminar skill
  - [x] Listar con paginación
  - [x] MapStruct mapper
- [x] Perfiles EMPRESA
  - [x] Crear/actualizar perfil
  - [x] Obtener perfil del usuario autenticado
  - [x] Solo EMPRESA puede editar su perfil
- [x] Perfiles CANDIDATO
  - [x] Crear/actualizar perfil
  - [x] Obtener perfil del usuario autenticado
  - [x] Solo CANDIDATO puede editar su perfil
- [x] CRUD Vacantes
  - [x] Crear vacante (solo EMPRESA)
  - [x] Actualizar vacante (solo dueño)
  - [x] Eliminar vacante (solo dueño)
  - [x] Obtener vacante por ID (público)
  - [x] Listar vacantes (público con paginación)
  - [x] Asociación con skills requeridos
- [x] Seguridad por roles (@PreAuthorize)
- [x] DTOs separados para Request/Response
- [x] Swagger/OpenAPI documentación automática

---

## ⏳ Pendiente - Sprint 3 & Sprint 4

### Sprint 3 (Semana 3) - Postulaciones & Notificaciones
- [ ] CRUD Postulaciones
  - [ ] Crear postulación (solo CANDIDATO)
  - [ ] Cambiar estado (solo EMPRESA dueña de vacante)
  - [ ] Calcular matchPorcentaje automáticamente
  - [ ] Estados: PENDIENTE → REVISADO → ENTREVISTA → RECHAZADO|CONTRATADO
- [ ] Envío de emails
  - [ ] Integración SendGrid
  - [ ] Plantillas Thymeleaf para notificaciones
  - [ ] Email al candidato cuando cambia estado
- [ ] Endpoints adicionales
  - [ ] GET `/mis-postulaciones` (para CANDIDATO)
  - [ ] GET `/vacantes/{id}/postulaciones` (para EMPRESA)

### Sprint 4 (Semana 4) - Testing, Búsqueda, Docker & Deploy
- [ ] Tests de integración
  - [ ] Auth endpoints con MockMvc
  - [ ] CRUD endpoints
  - [ ] Cálculo de match
  - [ ] Testcontainers con PostgreSQL real
- [ ] Búsqueda avanzada de vacantes
  - [ ] Specifications para filtros dinámicos
  - [ ] Filtro por ciudad, remoto, skills, salario
  - [ ] Paginación mejorada
- [ ] Documentación
  - [ ] README.md completo
  - [ ] Diagrama ER (Mermaid)
  - [ ] Ejemplos con curl
- [ ] Docker & Deploy
  - [ ] Dockerfile multistage
  - [ ] docker-compose.yml (app + postgres + adminer)
  - [ ] .env.example con variables
  - [ ] GitHub Actions CI/CD
  - [ ] Deploy en Railway

---

## 📊 Estructura Actual del Proyecto

```
LinkJobs/
├── pom.xml                          ✅ Dependencias completas
├── .gitignore                       ✅ Excluir target/, .idea/, etc
├── MAVEN_SETUP.md                   ✅ Guía instalación & ejecución
├── SPRINT_1_SUMMARY.md              ✅ Resumen Sprint 1
│
├── src/main/java/com/linkjobs/
│   ├── LinkJobsApiApplication.java  ✅ Main Spring Boot
│   │
│   ├── config/
│   │   ├── SecurityConfig.java      ✅ JWT + @PreAuthorize
│   │   ├── SwaggerConfig.java       ✅ OpenAPI metadata
│   │   ├── JwtConfig.java           ✅ Placeholder
│   │   └── MailConfig.java          ✅ Placeholder
│   │
│   ├── controller/
│   │   ├── AuthController.java      ✅ POST /auth/{register,login,refresh}
│   │   ├── SkillController.java     ✅ CRUD /skills
│   │   ├── EmpresaProfileController.java    ✅ PUT /empresa/perfil
│   │   ├── CandidatoProfileController.java  ✅ PUT /candidato/perfil
│   │   └── VacanteController.java   ✅ CRUD /vacantes
│   │
│   ├── service/
│   │   ├── AuthService.java         ✅ Interface
│   │   ├── SkillService.java        ✅ Interface
│   │   ├── EmpresaProfileService.java       ✅ Interface
│   │   ├── CandidatoProfileService.java     ✅ Interface
│   │   └── VacanteService.java      ✅ Interface
│   │
│   ├── service/impl/
│   │   ├── AuthServiceImpl.java      ✅ Lógica auth
│   │   ├── SkillServiceImpl.java     ✅ Lógica CRUD skills
│   │   ├── EmpresaProfileServiceImpl.java    ✅ Lógica perfil empresa
│   │   ├── CandidatoProfileServiceImpl.java  ✅ Lógica perfil candidato
│   │   └── VacanteServiceImpl.java   ✅ Lógica CRUD vacantes
│   │
│   ├── repository/
│   │   ├── UserRepository.java      ✅ findByEmail()
│   │   ├── RefreshTokenRepository.java      ✅ Tokens
│   │   ├── SkillRepository.java     ✅ findByNombre()
│   │   ├── EmpresaProfileRepository.java    ✅ findByUser()
│   │   ├── CandidatoProfileRepository.java  ✅ findByUser()
│   │   └── VacanteRepository.java   ✅ Base (Specifications en Sprint 4)
│   │
│   ├── entity/
│   │   ├── Role.java                ✅ Enum: EMPRESA, CANDIDATO
│   │   ├── VacanteEstado.java       ✅ Enum: ACTIVA, CERRADA
│   │   ├── PostulacionEstado.java   ✅ Enum: PENDIENTE, REVISADO, ENTREVISTA, RECHAZADO, CONTRATADO
│   │   ├── User.java                ✅ Con relación OneToOne a perfiles
│   │   ├── EmpresaProfile.java      ✅ nombre, descripcion, website, ciudad
│   │   ├── CandidatoProfile.java    ✅ nombre, apellido, ciudad, linkedin, cvUrl
│   │   ├── Skill.java               ✅ nombre (catálogo)
│   │   ├── CandidatoSkillId.java    ✅ Embeddable para clave compuesta
│   │   ├── CandidatoSkill.java      ✅ ManyToMany con nivelAnios
│   │   ├── Vacante.java             ✅ titulo, descripcion, estado, salario, ciudad, remoto
│   │   ├── VacanteSkill.java        ✅ Relación con requerido flag
│   │   ├── Postulacion.java         ⏳ Creada pero no usada aún
│   │   └── RefreshToken.java        ✅ Para persistir tokens
│   │
│   ├── dto/
│   │   ├── auth/
│   │   │   ├── RegisterRequest.java  ✅
│   │   │   ├── LoginRequest.java     ✅
│   │   │   ├── RefreshTokenRequest.java      ✅
│   │   │   └── AuthResponse.java     ✅
│   │   │
│   │   ├── skill/
│   │   │   ├── SkillRequest.java     ✅
│   │   │   └── SkillResponse.java    ✅
│   │   │
│   │   ├── empresa/
│   │   │   ├── EmpresaProfileRequest.java    ✅
│   │   │   └── EmpresaProfileResponse.java   ✅
│   │   │
│   │   ├── candidato/
│   │   │   ├── CandidatoProfileRequest.java  ✅
│   │   │   └── CandidatoProfileResponse.java ✅
│   │   │
│   │   ├── vacante/
│   │   │   ├── VacanteRequest.java   ✅
│   │   │   └── VacanteResponse.java  ✅
│   │   │
│   │   └── postulacion/              ⏳ Por crear
│   │
│   ├── mapper/
│   │   ├── SkillMapper.java         ✅ MapStruct
│   │   ├── EmpresaProfileMapper.java    ✅ MapStruct
│   │   ├── CandidatoProfileMapper.java  ✅ MapStruct
│   │   ├── VacanteMapper.java       ✅ MapStruct
│   │   └── PostulacionMapper.java   ⏳ Por crear
│   │
│   ├── security/
│   │   ├── JwtUtil.java             ✅ Genera/valida tokens
│   │   ├── JwtAuthenticationFilter.java    ✅ Filtra JWT
│   │   ├── UserDetailsServiceImpl.java     ✅ Carga usuarios
│   │   └── JwtAuthenticationEntryPoint.java    ✅ Error 401
│   │
│   ├── exception/
│   │   ├── ApiErrorResponse.java    ✅ Modelo respuesta
│   │   └── GlobalExceptionHandler.java    ✅ @ControllerAdvice
│   │
│   └── scheduler/                   ⏳ Por usar
│
├── src/main/resources/
│   ├── application.yml              ✅ Config datasource, JWT, mail, swagger
│   │
│   ├── db/migration/
│   │   ├── V1__create_users_profiles_skills.sql       ✅
│   │   ├── V2__create_vacantes_and_skill_relations.sql  ✅
│   │   └── V3__create_postulaciones_and_refresh_tokens.sql  ✅
│   │
│   └── templates/                   ⏳ Para emails Thymeleaf (Sprint 3)
│
├── src/test/java/com/linkjobs/     ⏳ Tests por escribir
│
└── target/                          (generado por Maven, excluido en .gitignore)
```

---

## 🔒 Endpoints Actuales (Sprint 2)

### Públicos
- `POST /auth/register` - Registrar usuario EMPRESA|CANDIDATO
- `POST /auth/login` - Obtener tokens
- `POST /auth/refresh` - Renovar access token
- `GET /swagger-ui.html` - Documentación interactiva

### Privados (autenticados)
- `GET /skills` - Listar skills con paginación
- `GET /skills/{id}` - Obtener skill por ID
- `POST /skills` - Crear skill
- `PUT /skills/{id}` - Actualizar skill
- `DELETE /skills/{id}` - Eliminar skill

- `PUT /empresa/perfil` - Crear/actualizar perfil empresa (solo EMPRESA)
- `GET /empresa/perfil` - Obtener perfil empresa (solo EMPRESA)

- `PUT /candidato/perfil` - Crear/actualizar perfil candidato (solo CANDIDATO)
- `GET /candidato/perfil` - Obtener perfil candidato (solo CANDIDATO)

- `POST /vacantes` - Crear vacante (solo EMPRESA)
- `PUT /vacantes/{id}` - Actualizar vacante (solo dueño)
- `DELETE /vacantes/{id}` - Eliminar vacante (solo dueño)
- `GET /vacantes` - Listar vacantes con paginación (público)
- `GET /vacantes/{id}` - Obtener vacante por ID (público)

---

## 🧪 Próximas Características - Sprint 3

Basadas en el plan original:

1. **Postulaciones**
   - Candidato puede postularse a vacante
   - Cálculo automático del match %
   - Cambio de estado por empresa

2. **Notificaciones por Email**
   - Integración SendGrid
   - Plantillas HTML con Thymeleaf
   - Disparo automático al cambiar estado

3. **Endpoints**
   - `POST /postulaciones` - Aplicar a vacante
   - `GET /mis-postulaciones` - Ver mis aplicaciones (CANDIDATO)
   - `GET /vacantes/{id}/postulaciones` - Ver postulantes (EMPRESA)
   - `PUT /postulaciones/{id}/estado` - Cambiar estado

---

## 🐳 Próximas Características - Sprint 4

1. **Testing**
   - Tests unitarios servicios (70% cobertura)
   - Tests integración endpoints
   - Testcontainers PostgreSQL

2. **Búsqueda Avanzada**
   - Specifications para filtros
   - Ordenamiento dinámico

3. **Documentación**
   - README con diagrama ER
   - curl examples

4. **DevOps**
   - Dockerfile multistage
   - docker-compose con PostgreSQL + Adminer
   - GitHub Actions CI/CD
   - Deploy en Railway

---

## 📝 Cambios a `application.yml` (Para próximas semanas)

En producción, actualiza estos valores:

```yaml
jwt:
  secret: "tu-secret-key-seguro-de-256-bits"  # Cambiar de "change-me-please"
  
spring:
  datasource:
    url: jdbc:postgresql://db-host:5432/linkjobs_prod
    username: postgres_user
    password: secure_password

spring:
  mail:
    password: ${SENDGRID_API_KEY}  # Variable de entorno
```

---

## 🎓 Para Portafolio

El proyecto demuestra:
- ✅ Arquitectura en capas (Clean Architecture principles)
- ✅ Spring Security 6 con JWT
- ✅ Relaciones JPA complejas (OneToMany, ManyToMany)
- ✅ MapStruct para DTOs
- ✅ Swagger/OpenAPI documentation
- ✅ Global exception handling
- ✅ Flyway database versioning
- ⏳ Testing (Spring Boot Test, Mockito, Testcontainers)
- ⏳ Async processing (emails)
- ⏳ Docker & CI/CD

---

## 🚀 Cómo Continuar

1. **Ejecuta el proyecto:**
   ```bash
   mvn spring-boot:run
   ```

2. **Accede a Swagger:**
   ```
   http://localhost:8080/swagger-ui.html
   ```

3. **Prueba los endpoints** siguiendo la guía en `MAVEN_SETUP.md`

4. **Avanza a Sprint 3** cuando hayas verificado todo funciona
