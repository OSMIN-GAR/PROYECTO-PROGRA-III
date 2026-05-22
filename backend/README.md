# MediCita Backend

Spring Boot 3.3 REST API con JWT, MySQL y Spring Security.

## Requisitos

- Java 17+
- MySQL 8+
- Maven 3.8+ (descarga en https://maven.apache.org/download.cgi)

## Configuración rápida

1. **Instalar Java 17** (si no está): https://adoptium.net/
2. **Instalar Maven**: https://maven.apache.org/download.cgi  
   Descomprime y agrega `bin/` al PATH, o usa tu IDE (IntelliJ / VS Code con Extension Pack for Java).

3. **Crear la base de datos** (MySQL):
   ```sql
   CREATE DATABASE IF NOT EXISTS medicita_db;
   ```
   La app creará las tablas automáticamente con `ddl-auto=update`.

4. **Ajustar credenciales** en `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```

## Ejecutar

```bash
cd backend
mvn spring-boot:run
```

O desde IntelliJ: clic derecho en `MediCitaApplication.java` → Run.

Al iniciar, se crean automáticamente:
- Usuario admin: `admin@medicita.com` / `Admin123!`
- 10 especialidades médicas

## Endpoints principales

| Método | Ruta | Auth |
|--------|------|------|
| POST | /auth/login | Público |
| POST | /auth/register/patient | Público |
| POST | /auth/register/doctor | Público |
| GET  | /doctors | Público |
| GET  | /doctors/{id} | Público |
| GET  | /specialties | Público |
| GET  | /appointments/my | PATIENT |
| GET  | /appointments/doctor | DOCTOR |
| GET  | /doctors/stats | DOCTOR |
| GET  | /admin/stats | ADMIN |

## Frontend

El frontend llama a `http://192.168.56.1:8080`.  
Asegúrate de que tu computadora sea accesible en esa IP desde el emulador/dispositivo.
