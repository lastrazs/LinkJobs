# Estado del Proyecto - LinkJobs API

## Resumen

Proyecto backend para portafolio con enfoque en empleos tech. El repositorio ya no esta en etapa de sprints; este documento refleja el estado real actual para publicarlo y seguir iterando.

## Implementado

- Registro, login y refresh token con JWT
- Roles `EMPRESA` y `CANDIDATO`
- Perfiles de empresa y candidato
- CRUD de skills
- CRUD de vacantes
- `GET /vacantes` y `GET /vacantes/{id}` publicos
- Filtros dinamicos de vacantes con Specifications
- Gestion de skills del candidato
- Postulaciones con `matchPorcentaje`
- Vista de postulaciones por candidato y por empresa dueña
- Cambio de estado de postulaciones con transiciones validas
- Email HTML al candidato cuando cambia el estado
- Dockerfile y Docker Compose
- CI con GitHub Actions
- Tests unitarios e integracion base
- Integracion inicial con LinkedIn OAuth/OIDC para candidatos

## Estado de LinkedIn

### Ya implementado

- endpoint para construir URL de autorizacion
- endpoint para intercambiar `code` y `state`
- lectura de datos basicos del usuario autenticado
- vinculacion o creacion de cuenta `CANDIDATO`
- emision del JWT propio del sistema

### Falta para dejarlo realmente al dia

- frontend con callback real
- pruebas del flujo completo
- ampliar integracion si se quiere experiencia laboral, educacion o datos enriquecidos
- confirmar producto/tier/permisos de LinkedIn segun el dato que quieras consumir
- validar con cuentas admin si sigues en `Development tier`

## Bloqueadores actuales

- En local, Maven no corre si `JAVA_HOME` sigue apuntando mal o si sigues en Java 8.
- El repo tuvo artefactos en `target/`; deben quedar fuera de Git antes de publicar.

## Checklist para subir a GitHub

- [x] README orientado a uso real
- [x] Variables de entorno documentadas
- [x] Instrucciones Docker
- [x] Instrucciones para Java 17 local
- [x] Estado de LinkedIn documentado
- [x] Workflow CI agregado
- [ ] Confirmar `mvn test` local con Java 17
- [ ] Sacar `target/` del indice de Git si aun aparece trackeado

## Comandos utiles

### Verificar Java local

```powershell
java -version
mvn -version
```

### Levantar con Docker

```bash
docker compose up --build
```

### Correr tests

```bash
mvn test
```
