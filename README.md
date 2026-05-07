# LinkJobs API

Backend REST para una plataforma de empleos orientada a perfiles de desarrollo. Permite autenticacion con JWT, gestion de perfiles para empresa y candidato, publicacion de vacantes, postulaciones con calculo de match, emails de estado e integracion base con LinkedIn para candidatos autenticados.

## Estado actual

- API funcional con Spring Boot 3.2 y Java 17
- Seguridad JWT con access token y refresh token
- CRUD de skills, perfiles y vacantes
- Postulaciones con `matchPorcentaje`
- Cambio de estado con validacion de transiciones
- Filtros dinamicos de vacantes con JPA Specifications
- Docker, Docker Compose y CI con GitHub Actions
- Base de integracion real con LinkedIn OAuth/OIDC para candidatos

## Stack

- Java 17
- Spring Boot 3.2
- Spring Security 6 + JWT
- Spring Data JPA + Specifications
- PostgreSQL
- Flyway
- MapStruct
- Lombok
- Thymeleaf + Spring Mail
- Swagger / OpenAPI
- JUnit 5, Mockito, MockMvc, Testcontainers
- Docker / Docker Compose
- Railway

## Arquitectura

- `controller`: expone endpoints REST y validacion de entrada.
- `service`: concentra reglas de negocio y permisos.
- `repository`: persistencia con Spring Data JPA.
- `entity`: modelo relacional.
- `dto`: contratos request/response.
- `mapper`: conversion entity/DTO.
- `security`: JWT, filtros y autenticacion.
- `config`: configuracion transversal.

## Modelo ER

```mermaid
erDiagram
    USERS ||--o| EMPRESA_PROFILES : tiene
    USERS ||--o| CANDIDATO_PROFILES : tiene
    USERS ||--o{ REFRESH_TOKENS : usa
    EMPRESA_PROFILES ||--o{ VACANTES : publica
    CANDIDATO_PROFILES ||--o{ CANDIDATO_SKILLS : posee
    SKILLS ||--o{ CANDIDATO_SKILLS : referencia
    VACANTES ||--o{ VACANTE_SKILLS : requiere
    SKILLS ||--o{ VACANTE_SKILLS : referencia
    CANDIDATO_PROFILES ||--o{ POSTULACIONES : realiza
    VACANTES ||--o{ POSTULACIONES : recibe
```

## Como levantar el proyecto

### Opcion recomendada: Docker

```bash
docker compose up --build
```

La API queda disponible en:

- `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`

### Opcion local con Maven

Este proyecto requiere Java 17. Si `mvn -version` falla con `JAVA_HOME is not defined correctly`, el problema es tu entorno local, no Docker.

Verifica:

```powershell
java -version
mvn -version
```

Si sigues en Java 8, instala JDK 17:

```powershell
winget install EclipseAdoptium.Temurin.17.JDK
```

Luego configura la sesion actual:

```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
mvn -version
```

Cuando eso funcione:

```bash
mvn test
mvn spring-boot:run
```

## Variables de entorno

Usa `.env.example` como base.

Variables principales:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `JWT_ACCESS_TOKEN_EXPIRATION_MS`
- `JWT_REFRESH_TOKEN_EXPIRATION_MS`
- `SPRING_MAIL_HOST`
- `SPRING_MAIL_PORT`
- `SPRING_MAIL_USERNAME`
- `SPRING_MAIL_PASSWORD`
- `MAIL_FROM`
- `LINKEDIN_ENABLED`
- `LINKEDIN_CLIENT_ID`
- `LINKEDIN_CLIENT_SECRET`
- `LINKEDIN_REDIRECT_URI`
- `PORT`

## Tests

```bash
mvn test
```

Los tests de integracion usan Testcontainers con PostgreSQL real.

## Endpoints destacados

### Auth

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"empresa@test.com","password":"123456","role":"EMPRESA"}'
```

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"empresa@test.com","password":"123456"}'
```

### Vacantes publicas con filtros

```bash
curl "http://localhost:8080/vacantes?ciudad=Bogota&remoto=true&salarioMin=4000&estado=ACTIVA"
```

```bash
curl "http://localhost:8080/vacantes?skillIds=1&skillIds=2&page=0&size=10&sort=createdAt,desc"
```

### Skills del candidato

```bash
curl -X POST http://localhost:8080/candidato/skills \
  -H "Authorization: Bearer TU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '[{"skillId":1,"nivelAnios":3},{"skillId":2,"nivelAnios":2}]'
```

### Postulacion

```bash
curl -X POST http://localhost:8080/postulaciones \
  -H "Authorization: Bearer TU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"vacanteId":1}'
```

### LinkedIn real

1. Pide al backend la URL de autorizacion:

```bash
curl http://localhost:8080/auth/linkedin/authorize
```

2. Redirige al usuario a `authorizationUrl`.
3. LinkedIn devuelve `code` y `state` a tu frontend.
4. Intercambia esos valores:

```bash
curl -X POST http://localhost:8080/auth/linkedin/exchange \
  -H "Content-Type: application/json" \
  -d '{"code":"CODE_DE_LINKEDIN","state":"STATE_DE_LINKEDIN"}'
```

## Seguridad y permisos

- `GET /vacantes` y `GET /vacantes/{id}` son publicos.
- Gestion de vacantes y revision de postulaciones pertenece a `EMPRESA`.
- Gestion de perfil, skills y postulaciones propias pertenece a `CANDIDATO`.
- Las transiciones validas de postulacion son:
  `PENDIENTE -> REVISADO -> ENTREVISTA -> RECHAZADO | CONTRATADO`

## Calculo de match

`matchPorcentaje = coincidencias / skills requeridas * 100`

- Si la vacante requiere 4 skills y el candidato tiene 2, el resultado es `50`.
- Si no hay skills requeridas, el resultado es `0`.

## Estado de LinkedIn

La integracion implementada hoy usa OAuth2/OIDC real para el candidato autenticado y permite:

- construir la URL de autorizacion
- intercambiar `code` por token
- leer datos reales basicos del usuario autenticado
- crear o vincular una cuenta `CANDIDATO`
- emitir el JWT propio de LinkJobs

### Que falta para dejar LinkedIn mas completo

- frontend con pantalla de callback que capture `code` y `state`
- pruebas automatizadas del flujo OAuth
- documentar mejor la UX de vinculacion de cuenta
- si quieres experiencia laboral, educacion o mas datos de perfil, debes extender a `/identityMe` y asegurarte de tener el producto/tier/permisos correctos de LinkedIn
- en entorno `Development`, LinkedIn limita pruebas a cuentas administradoras de la app

## CI/CD

El workflow en `.github/workflows/ci.yml` ejecuta:

- checkout
- Java 17
- cache de Maven
- `mvn test`
- `mvn package`
- `docker build`

## Deploy en Railway

1. Crea un proyecto nuevo en Railway.
2. Conecta tu repositorio GitHub.
3. Agrega PostgreSQL administrado.
4. Configura variables de entorno.
5. Deja Railway construir desde el `Dockerfile`.
6. Publica el dominio.
7. Verifica Swagger en `https://TU-DOMINIO/swagger-ui.html`

Railway es la opcion recomendada para este backend Spring Boot. Vercel no es la opcion principal para un monolito Spring Boot.
