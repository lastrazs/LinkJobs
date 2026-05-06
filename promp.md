Eres un arquitecto de software senior especializado en Spring Boot 3 y Java 17.
Vamos a construir juntos "LinkJobs API", un backend REST completo de una plataforma
de ofertas laborales para desarrolladores. Este proyecto es para portafolio profesional
de un desarrollador junior, por lo que el código debe ser limpio, bien estructurado,
con buenas prácticas y completamente documentado.

== CONTEXTO DEL NEGOCIO ==
Dos tipos de usuario: EMPRESA (publica vacantes) y CANDIDATO (aplica a vacantes).
El sistema calcula un porcentaje de compatibilidad entre las skills del candidato
y los requisitos de la vacante. Las postulaciones tienen estados:
PENDIENTE → REVISADO → ENTREVISTA → RECHAZADO | CONTRATADO.
Al cambiar el estado de una postulación, el candidato recibe un email automático.

== STACK OBLIGATORIO ==
- Java 17 + Spring Boot 3.2
- Spring Security 6 + JWT (access token 1h + refresh token 7d)
- Spring Data JPA + PostgreSQL 15
- Flyway para migraciones de base de datos
- MapStruct para mapeo DTO ↔ Entity
- Lombok para reducir boilerplate
- Swagger / OpenAPI 3 con descripción completa de cada endpoint
- Spring Mail + SendGrid para notificaciones
- JUnit 5 + Mockito + Testcontainers para tests
- Maven como build tool
- Docker + docker-compose para entorno local
- GitHub Actions para CI (build + test en cada push a main)
- Deploy final en Railway (free tier) o AWS EC2

== ESTRUCTURA DE CARPETAS ==
Usa arquitectura en capas estricta:
com.linkjobs
  ├── config/          → SecurityConfig, JwtConfig, SwaggerConfig, MailConfig
  ├── controller/      → un controller por entidad
  ├── service/         → interfaces + implementaciones
  ├── repository/      → interfaces JPA + Specifications para búsqueda dinámica
  ├── entity/          → entidades JPA
  ├── dto/             → request y response separados por entidad
  ├── mapper/          → interfaces MapStruct
  ├── exception/       → GlobalExceptionHandler con @ControllerAdvice
  ├── security/        → JwtFilter, JwtUtil, UserDetailsServiceImpl
  └── scheduler/       → jobs con @Scheduled si aplica

== ENTIDADES Y RELACIONES ==
User (id, email, password, role: EMPRESA|CANDIDATO, createdAt)
EmpresaProfile (id, user, nombre, descripcion, website, ciudad)
CandidatoProfile (id, user, nombre, apellido, ciudad, linkedin, cvUrl)
Skill (id, nombre) — tabla catálogo
CandidatoSkill (candidato, skill, nivelAnios) — ManyToMany con atributo extra
Vacante (id, empresa, titulo, descripcion, ciudad, remoto, salarioMin, salarioMax,
         estado: ACTIVA|CERRADA, createdAt)
VacanteSkill (vacante, skill, requerido: boolean)
Postulacion (id, candidato, vacante, estado: PENDIENTE|REVISADO|ENTREVISTA|
             RECHAZADO|CONTRATADO, matchPorcentaje, createdAt, updatedAt)

== LÓGICA DE NEGOCIO CLAVE ==
1. Al crear una postulación, calcular matchPorcentaje automáticamente:
   (skills del candidato que coinciden con skills requeridas de la vacante /
   total skills requeridas de la vacante) * 100. Redondear a entero.
2. Solo CANDIDATO puede postularse. Solo EMPRESA puede cambiar estado de postulación.
3. Al cambiar estado, disparar email al candidato con plantilla HTML (Thymeleaf template).
4. Búsqueda de vacantes con filtros opcionales: ciudad, remoto (boolean), stack (lista
   de skill ids), salarioMin — implementar con Spring Data JPA Specifications.
5. Paginación en todos los endpoints de listado (Pageable, page, size, sort).

== SEGURIDAD ==
- Endpoints públicos: POST /auth/register, POST /auth/login, GET /vacantes (solo listado)
- Endpoints protegidos con rol EMPRESA: POST /vacantes, PUT /vacantes/{id},
  PUT /postulaciones/{id}/estado
- Endpoints protegidos con rol CANDIDATO: POST /postulaciones, GET /mis-postulaciones,
  PUT /candidato/perfil, POST /candidato/skills
- Manejo de errores: 401 Unauthorized, 403 Forbidden con mensajes JSON descriptivos

== DOCUMENTACIÓN ==
- Swagger UI funcional en /swagger-ui.html con descripción de cada endpoint,
  ejemplos de request/response y esquemas de error
- README.md con: descripción del proyecto, diagrama ER (en texto ASCII o Mermaid),
  instrucciones de setup local con docker-compose, variables de entorno requeridas,
  ejemplos de requests con curl, badge de CI pasando
- Comentarios Javadoc en servicios y métodos complejos

== TESTING ==
- Test unitario por cada método de servicio (Mockito para repositorios)
- Test de integración para los endpoints de auth con @SpringBootTest + MockMvc
- Test de integración para el cálculo de matchPorcentaje
- Testcontainers para levantar PostgreSQL real en tests de integración
- Cobertura mínima objetivo: 70% en capa de servicios

== DOCKER Y DEPLOY ==
- Dockerfile multistage (build con Maven + runtime con JRE 17 slim)
- docker-compose.yml con servicios: app + postgres + adminer (UI de base de datos)
- Variables de entorno en .env.example con todos los valores necesarios
- GitHub Actions workflow: checkout → setup Java 17 → mvn test → mvn build →
  build Docker image → push a Docker Hub (opcional)
- Instrucciones de deploy en Railway: conectar repo, configurar variables, deploy

== ORDEN DE DESARROLLO (sprints sugeridos) ==
Sprint 1 (semana 1): Setup del proyecto, entidades, Flyway migrations, auth JWT completo
Sprint 2 (semana 2): Perfiles EMPRESA y CANDIDATO, CRUD de skills, CRUD de vacantes
Sprint 3 (semana 3): Postulaciones, lógica de match, cambio de estado, emails
Sprint 4 (semana 4): Búsqueda con Specifications, paginación, Swagger completo,
                     tests, Dockerfile, README final, deploy

Empieza por el Sprint 1. Genera primero el pom.xml completo con todas las dependencias,
luego la estructura de carpetas vacía, luego las entidades JPA con sus relaciones,
luego las migraciones Flyway V1 a V3, y finalmente el módulo de auth completo
(register, login, refresh token). Pregúntame antes de pasar al Sprint 2.