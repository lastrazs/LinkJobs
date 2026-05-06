# Guía: Instalar Maven y Ejecutar LinkJobs API

## 1. Instalar Maven en Windows

### Opción A: Descargar Manual (Recomendado para desarrollo local)

1. **Descargar Maven:**
   - Ve a: https://maven.apache.org/download.cgi
   - Descarga la versión más reciente (ej: `apache-maven-3.9.5-bin.zip`)

2. **Extraer el archivo:**
   - Extrae en una carpeta sin espacios, ej: `C:\apache-maven-3.9.5`

3. **Configurar variables de entorno:**
   - Abre "Variables de entorno" (Win + X → Configuración → Avanzado → Variables de entorno)
   - Agrega una nueva variable de sistema:
     - **Variable:** `MAVEN_HOME`
     - **Valor:** `C:\apache-maven-3.9.5` (ajusta la versión según la que descargaste)
   - Edita la variable `Path` y agrega: `%MAVEN_HOME%\bin`

4. **Verificar instalación:**
   ```powershell
   mvn -version
   ```
   Deberías ver algo como:
   ```
   Apache Maven 3.9.5
   Maven home: C:\apache-maven-3.9.5
   Java version: 17.x.x
   ```

### Opción B: Usar Maven desde VS Code (Sin instalación manual)

Si usas VS Code con la extensión oficial de Maven:
- Instala: "Extension Pack for Java" (Microsoft)
- El Maven viene integrado automáticamente

---

## 2. Ejecutar el Proyecto

### Desde Terminal/PowerShell

```powershell
# Navega a la carpeta del proyecto
cd "C:\Users\sebas\OneDrive\Escritorio\LinkJobs"

# Compilar el proyecto (verifica errores)
mvn clean compile

# Ejecutar tests
mvn test

# Ejecutar la aplicación
mvn spring-boot:run
```

### Desde VS Code

1. **Instala la extensión "Extension Pack for Java"** (Microsoft)
2. **En la paleta de comandos** (Ctrl + Shift + P):
   ```
   Maven: Run as Maven build
   ```
   Selecciona: `spring-boot:run`

---

## 3. Acceder a Swagger UI

Una vez ejecutado `mvn spring-boot:run`, abre en tu navegador:

```
http://localhost:8080/swagger-ui.html
```

Deberías ver:
- Listado completo de endpoints (Skills, Vacantes, Perfiles, Auth)
- Documentación interactiva de cada endpoint
- Panel para hacer pruebas directamente

---

## 4. Primeros Pasos para Testear

### A. Registrar un usuario EMPRESA

**POST** `/auth/register`
```json
{
  "email": "empresa@test.com",
  "password": "Password123!",
  "role": "EMPRESA"
}
```

**Respuesta esperada:**
```json
{
  "email": "empresa@test.com",
  "tokenType": "Bearer",
  "accessToken": "eyJhbGc...",
  "refreshToken": "uuid-string",
  "expiresIn": 3600000
}
```

### B. Crear Skills (con token de acceso)

**POST** `/skills`

Header: `Authorization: Bearer {accessToken}`

```json
{
  "nombre": "Java"
}
```

### C. Completar perfil de empresa

**PUT** `/empresa/perfil`

Header: `Authorization: Bearer {accessToken}`

```json
{
  "nombre": "TechCorp",
  "descripcion": "Empresa de software",
  "website": "https://techcorp.com",
  "ciudad": "Madrid"
}
```

### D. Crear una vacante

**POST** `/vacantes`

Header: `Authorization: Bearer {accessToken}`

```json
{
  "titulo": "Java Developer Senior",
  "descripcion": "Buscamos desarrollador Java con 5+ años",
  "ciudad": "Madrid",
  "remoto": true,
  "salarioMin": 45000,
  "salarioMax": 60000,
  "skillIds": [1, 2]  // IDs de skills creadas
}
```

---

## 5. Errores Comunes

| Error | Solución |
|-------|----------|
| `mvn: no se reconoce como comando` | Reinicia PowerShell o verifica `MAVEN_HOME` |
| `PostgreSQL connection refused` | Inicia PostgreSQL con Docker: `docker run --name postgres15 -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:15` |
| `Port 8080 already in use` | Cambia en `application.yml`: `server.port: 8081` |
| `JWT secret change-me-please` | En producción, actualiza en `application.yml` |

---

## 6. Próximos Pasos

- Sprint 3: Postulaciones, lógica de match, notificaciones por email
- Sprint 4: Tests, Docker, CI/CD, deploy
