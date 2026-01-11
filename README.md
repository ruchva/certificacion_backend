# Backend Para la Certificación Digital del Diploma de Bachiller

Servicio Spring Boot para gestionar las solicitudes de personas naturales que requieran una certificación digital de su diploma (emisión 2009 - 2024, emisión 2025 en adelante).
Está diseñado para personas nacionales y extranjeras.

## 1. Resumen Funcional
- Solicitud: Las personas deben llenar el formulario de solicitud.
- Aprobación: El funcionario del ministerio debe aprobar las solicitudes y firmar las certificaciones (firma digital).
- Pago: La persona deberá realizar el pago (integración con pasarela de pago estatal).
- Entrega: Finalmente, recibirá una copia de su certificación mediante correo electrónico.

## 2. Requisitos Técnicos

| Componente | Mínimo | Recomendado |
|------------|--------|-------------|
| Java | 21 | 21 Temurin LTS |
| Maven | 3.9.x | 3.9.9 |
| PostgreSQL | 13 | 14+ |
| Redis | 6.2 | 7.2+ (Lettuce) |
| S3 compatible | MinIO 2023+ | MinIO LTS / AWS S3 |
| Docker | 24.0 | 26.x |
| SO | Ubuntu 24.04+ | Ubuntu 24.04 LTS / Debian 13 |

### Stack y Versiones (pom.xml)

| Componente | Versión | Notas |
|------------|---------|-------|
| Spring Boot | 3.5.3 | Web MVC, WebFlux, Data JPA, Security, Redis, Actuator, Mail |
| PostgreSQL Driver | 42.7.8 | JDBC driver para PostgreSQL |
| Redis client | — | Lettuce + `commons-pool2` |
| Casbin (jcasbin) | 1.85.1 | Autorización basada en políticas |
| Casbin JDBC Adapter | 2.10.0 | Persistencia de reglas en BD |
| Casbin Spring Boot Starter | 1.9.0 | Integración y auto-configuración |
| JWT (JJWT) | 0.13.0 | Módulos API / Impl / Jackson |
| AWS SDK v2 | 2.38.3 | S3 + `url-connection-client` |
| SpringDoc OpenAPI UI | 2.8.14 | Documentación OpenAPI/Swagger |
| Lombok | — | Solo compile-time (administrado por Spring Boot) |

## 3. Arquitectura

### 3.1. Estructura de Capas (Código)
```
src/main/java/com/minedu/planificacion/diploma/certificacion_backend/
├── presentation/      # Controladores REST, DTO externos, manejo de errores
├── application/       # Servicios orquestadores, listeners, lógica de casos de uso
├── domain/            # Modelos, enums, interfaces (ports)
├── infrastructure/    # Adaptadores: JPA, Redis, S3, HTTP, seguridad, scheduling, email
├── helpers/           # Utilidades específicas de negocio
├── shared/            # Utilidades transversales (fechas, ZIP, excepciones comunes)
└── CertificacionBackendApplication.java
```

### 3.2. DESCRIPCIÓN DE SERVICIOS DEL SISTEMA

El Sistema de Diplomas Digitales se compone de varios servicios independientes. Cada uno cumple una función específica dentro del proceso de registro, validación, generación, firma digital y almacenamiento de documentos.

A continuación se describe la estructura de los servicios involucrados:

**1. Backend API (Puerto 3001)**
Servicio principal, expone la API REST utilizada por los actores del sistema.
Funciones:
- Gestión del trámite estudiantil.
- Validación de documentos y control de estados.
- Gestión de periodos.
- Integración con servicios externos.

**2. Frontend Web (Puerto 8081)**
Interfaz de usuario desarrollada en React + TypeScript + Vite.
**Usuarios:**
- Publico en general.
- Jefes de legalización departamental.
- Director Departamental
**Funciones:**
- Seguimiento del trámite.
- Revisión y aprobación.
- Envío a firma y descargas de certificaciones.

**3. Servicio de Documentos PDF (Puerto 5000)**
Worker especializado en:
- Generación de declaraciones juradas.
- Documentos previos al diploma.
- Constancias auxiliares.

**4. Base de Datos PostgreSQL (Puerto 5432)**
La base de datos tiene los siguientes esquemas:
- usuarios
- operativo
- parametricas
- sie_fdw (conexcion remota a la base de datos del SIE)

**5. Redis (Puerto 6379)**
Usado para:
- Caché de sesiones y tokens.

**6. MinIO – Almacenamiento S3 (Puerto 9000)**
Almacena:
- PDFs finales de certificaciones.

## 4. Seguridad
- Autenticación JWT HS256 (filtros personalizados para emisión y validación).
- Autorización con Casbin (`model.conf`, `policy.csv`) y tabla `usuarios.casbin_rule`.
- Refresh tokens persistidos (tabla `usuarios.refresh_tokens`) con revocación y limpieza programada.

## 5. Configuración (application.properties) – Variables Recomendadas
| Variable | Descripción | Debe ir a ENV |
|----------|-------------|---------------|
| `spring.datasource.*` | Conexión PostgreSQL principal | Sí |
| `spring.data.redis.*` | Host/puerto Redis | Sí |
| `app.s3.*` | Credenciales y endpoint S3 | Sí |
| `jwt.secret` | Clave firma JWT | Sí |
| `app.token` | Token integración API Core | Sí |
| `spring.mail.*` | SMTP credenciales | Sí |
| `app.jacobitus.*` | Firma externa Jacobitus | Sí |

## 6. Construcción y Ejecución

### Maven Local
```bash
./mvnw clean verify
./mvnw spring-boot:run
```
Swagger: `http://localhost:3001/swagger-ui.html` | Health: `http://localhost:3001/actuator/health`

### Imagen Docker (Multi-stage con Temurin 21)
```bash
docker build -t certificacion-backend:latest .
docker run -p 3001:3001 --env-file env.list certificacion-backend:latest
```
Variables sensibles deben ir en `env.list` o secretos gestionados.

### docker-compose
Configurar servicio junto a PostgreSQL/Redis/MinIO en `docker/docker-compose.yml` (agregar perfiles o variables faltantes).

## 7. Email y Plantillas
Plantillas HTML en `src/main/resources/templates/` (`email.html`, `certification_download_email.html`). Servicio envía notificaciones asíncronas. Cambiar `spring.mail.*` a variables de entorno en producción (TLS 1.2 configurado).

## 8. Almacenamiento S3
Servicio `S3StorageService` maneja subida/descarga y generación de URLs firmadas (presignadas). Bucket por defecto: `certificaciones`. Recomendado habilitar versionado y lifecycle policies para limpieza de artefactos temporales.

## 9. Redis y Jobs Diferidos
Cola `declaracion-juradajob` para generación diferida de certificaciones. Prefijo y patrón configurables (`app.queue.key.*`). Ajustar TTL y políticas de retry según carga real.

## 10. Firma Digital
Integración con el servicio de firma Digital (`app.jacobitus.api.firma.lote`).
