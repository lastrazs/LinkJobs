# LinkJobs API - Sprint 1

Este documento resume todo lo que se creó en el Sprint 1 de `LinkJobs API`, el backend REST basado en Spring Boot 3 y Java 17.

## Objetivo del Sprint 1

- Configurar el proyecto Maven con todas las dependencias del stack obligatorio.
- Crear la estructura de carpetas en capas.
- Definir las entidades JPA principales y sus relaciones.
- Agregar migraciones Flyway iniciales para la base de datos.
- Implementar el módulo de autenticación JWT completo: registro, login y refresh token.
- Preparar la configuración de seguridad, Swagger y excepciones globales.

## Archivos creados y su propósito

### `pom.xml`
Contiene todas las dependencias y plugins necesarios:
- Spring Boot Web, Security, Data JPA, Mail, Thymeleaf, Validation.
- PostgreSQL y Flyway.
- JWT con `jjwt`.
- MapStruct y Lombok.
- OpenAPI/Swagger.
- Testing con Spring Boot Test, Mockito y Testcontainers.

### `src/main/resources/application.yml`
Configuración básica de la aplicación:
- Datasource PostgreSQL.
- JPA y Flyway.
- SMTP para SendGrid.
- Propiedades JWT.
- Swagger/OpenAPI.
- Puerto del servidor.

### `src/main/java/com/linkjobs/LinkJobsApiApplication.java`
Clase principal de Spring Boot que arranca la aplicación.

---

## Estructura de paquetes

### `config`
Configuraciones generales de la aplicación.

- `SecurityConfig.java` - Configura Spring Security, JWT, rutas públicas y protegidas.
- `SwaggerConfig.java` - Define metadatos para OpenAPI.
- `MailConfig.java` - Clase placeholder para configuración de correo.
- `JwtConfig.java` - Clase placeholder para futuras propiedades JWT.

### `controller`
Controladores REST.

- `AuthController.java` - Endpoints de autenticación: `/auth/register`, `/auth/login`, `/auth/refresh`.

### `service`
Interfaces de la lógica de negocio.

- `AuthService.java` - Firma los métodos de auth.

### `service/impl`
Implementaciones de servicios.

- `AuthServiceImpl.java` - Lógica de registro, login y refresh token.
  - Valida existencia de email.
  - Crea usuario con password encriptada.
  - Genera access token y refresh token.
  - Controla expiración de refresh token.

### `repository`
Repositorios JPA para persistencia.

- `UserRepository.java` - Búsqueda de usuarios por email.
- `RefreshTokenRepository.java` - Manejo de refresh tokens.

### `entity`
Entidades JPA del dominio.

- `User.java` - Entidad principal con email, password, role y fecha de creación.
- `EmpresaProfile.java` - Perfil asociado a usuario EMPRESA.
- `CandidatoProfile.java` - Perfil asociado a usuario CANDIDATO.
- `Skill.java` - Catálogo de habilidades.
- `CandidatoSkillId.java` - Llave compuesta para la relación many-to-many entre candidato y skill.
- `CandidatoSkill.java` - Relación con atributo extra `nivelAnios`.
- `Vacante.java` - Vacante publicada por una empresa.
- `VacanteSkill.java` - Habilidad de una vacante con campo `requerido`.
- `Postulacion.java` - Postulación de candidato a vacante con estado, match y timestamps.
- `RefreshToken.java` - Entidad para persistir refresh tokens.

### `dto`
Objetos de transferencia de datos para auth.

- `RegisterRequest.java` - Datos para registrar usuario.
- `LoginRequest.java` - Datos para iniciar sesión.
- `RefreshTokenRequest.java` - Datos para renovar token.
- `AuthResponse.java` - Respuesta con access token y refresh token.

### `security`
JWT y autenticación.

- `JwtUtil.java` - Genera y valida tokens JWT.
- `JwtAuthenticationFilter.java` - Filtra requests y construye autenticación a partir de JWT.
- `UserDetailsServiceImpl.java` - Carga usuario desde base de datos.
- `JwtAuthenticationEntryPoint.java` - Responde `401 Unauthorized` con JSON.

### `exception`
Manejo global de errores.

- `ApiErrorResponse.java` - Modelo de respuesta de error.
- `GlobalExceptionHandler.java` - Captura excepciones comunes y retorna JSON descriptivo.

### `scheduler`
Carpeta creada para futuros jobs con `@Scheduled`.

### `mapper`
Carpeta creada para futuros mapeos MapStruct.

---

## Migraciones Flyway

### `src/main/resources/db/migration/V1__create_users_profiles_skills.sql`
Crea las tablas:
- `users`
- `empresa_profiles`
- `candidato_profiles`
- `skills`

### `src/main/resources/db/migration/V2__create_vacantes_and_skill_relations.sql`
Crea las tablas:
- `vacantes`
- `vacante_skills`
- `candidato_skills`

### `src/main/resources/db/migration/V3__create_postulaciones_and_refresh_tokens.sql`
Crea las tablas:
- `postulaciones`
- `refresh_tokens`

---

## Notas importantes

- El módulo de auth ya está funcional en diseño: registro, login y refresh.
- La seguridad JWT está configurada con rutas públicas y protegidas.
- Falta implementar endpoints de vacantes, perfiles, skills y postulaciones.
- No se ejecutó `mvn compile` en el terminal local porque `mvn` no está disponible en el entorno actual.

---

## Qué sigue

El siguiente paso natural es avanzar a Sprint 2:
1. CRUD de skills.
2. CRUD de vacantes.
3. Gestión de perfiles EMPRESA y CANDIDATO.
4. Mapeos DTO ↔ entity con MapStruct.

Si deseas, puedo continuar creando los primeros endpoints de `skills` y `vacantes` ahora mismo.
