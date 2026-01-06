# Manual de Despliegue - Diplomas Digitales

Documentación oficial para la instalación, actualización y operación en Docker
de los componentes productivos:

- `diploma_frontend` (Next.js)
- `diploma-backend` (Spring Boot)
- `documentos-pdf` (Spring Boot)
- `firma-digital` (servicio ADSIB Dockerfile)
- `firma-digital-wrapper` (FastAPI/Uvicorn)
- `servicio-diploma` (Spring Boot)

---

## 1. Arquitectura General

```mermaid
flowchart TB
    subgraph Frontend
        FE[diploma-frontend<br/>Puerto 8080]
    end

    subgraph Backend
        API[diploma-backend<br/>Puerto 5000]
        Worker[servicio-diploma<br/>Puerto 3100]
        Docs[documentos-pdf<br/>Puerto 5001]
    end

    subgraph Firma
        Wrapper[firma-digital-wrapper<br/>Puertos 8080 a 7171]
        ADSIB[firma-digital<br/>docker-compose ADSIB]
    end

    subgraph Infraestructura
        Storage[(MinIO / S3<br/>Storage Service)]
        DB[(PostgreSQL)]
        Redis[(Redis Queue)]
    end

    %% Relaciones principales
    FE -->|REST| API
    API -->|Generación de PDFs| Docs
    API -->|Jobs asíncronos| Worker
    API -->|Firma Digital| Wrapper
    Wrapper -->|Docker ADSIB| ADSIB

    %% Dependencias de infraestructura
    API --> Storage
    Worker --> Storage
    API --> DB
    API --> Redis
    Worker --> Redis


```


---

## 2. Requisitos Técnicos

### 2.1 Servidores de despliegue

| Recurso |  | Notas |
|---------|-------------|-------|
| CPU | 4 vCPU | Contenedores concurrentes |
| RAM | 8 GB | Uvicorn + JVMs |
| Disco | 40 GB SSD | Persistencia de artefactos |
| OS | Ubuntu 22.04 LTS | Cualquier distro con Docker CE |

### 2.2 Software requerido

| Componente | Versión mínima | Uso |
|------------|----------------|-----|
| Docker Engine | 24.0 | Ejecución de contenedores |
| Docker Compose Plugin | 2.20 | Despliegues mediante `deploy.sh` |
| GitLab Runner (Docker executor) | 16.x | Pipelines de CI/CD |
| Java Eclipse Temurin | 21 | Builds Maven (`diploma-backend`, `documentos-pdf`, `servicio-diploma`) |
| Node.js | 22.16 | Build Next.js (`diploma_frontend`) |
| Python | 3.11 | Entorno `firma-digital-wrapper` |
| Gradle Wrapper | Incluido | Build `firma-digital` |

---

## 3. Preparación del Entorno

### 3.1 Servidor
1. Crear usuario `deployer` con acceso SSH y sin contraseña interactiva.
2. Instalar Docker y Docker Compose plugin:
   ```bash
   sudo apt update
   sudo apt install -y ca-certificates curl gnupg
   curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
   echo \
     "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
     $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list
   sudo apt update
   sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
   sudo usermod -aG docker deployer
   ```
3. Crear directorios remotos según servicio si no existen:
   ```bash
   sudo -u deployer mkdir -p ~/diploma-backend/{config,logs} \
     ~/documentos-pdf/{config,logs} \
     ~/diploma-front \
     ~/diploma-worker/{config,logs} \
     ~/firma-digital \
     ~/firma-digital-wrapper/{config,logs}
   ```

### 3.2 GitLab
1. Configurar un Runner con executor Docker y privilegios para usar `docker:dind`.
2. Registrar variables protegidas:

| Variable | Descripción | Repositorios |
|----------|-------------|--------------|
| `CI_REGISTRY_USER` / `CI_REGISTRY_PASSWORD` | Credenciales del Container Registry | Todos |
| `SSH_PRIVATE_KEY` | Llave del usuario `deployer` | Todos |
| `SSH_IP_DEVELOP` | IP o FQDN del servidor | Todos |
| `SONAR_HOST_URL`, `SONAR_TOKEN` | Análisis estático | `diploma-backend`, `servicio-diploma`, `diploma_frontend` |
| `ENV_DEV` | Contenido del `.env` para frontend | `diploma_frontend` |
| `GIT_CUSTOM_COMMIT_OR_TAG` (input) | Commit/Tag en despliegues manuales | `diploma-backend`, `servicio-diploma`, `diploma_frontend` |

> Todas las variables deben marcarse como **Protected** y **Masked**.

---

## 5. Operación y Actualizaciones

### 5.1 Flujo estándar (CI/CD)
1. Merge en ramas protegidas (`main` para backend/worker/pdfs, `develop` para frontend).
2. Pipeline automático:
   - `build-sonar` (si aplica): análisis estático, `allow_failure`.
   - `build`: compila artefactos (`mvn clean package -DskipTests`, `npm install && npm run build`).
   - `docker-build`: autentica y publica imagen (`DOCKER_TLS_CERTDIR=""` para evitar problemas de certificados).
   - `deploy`: SSH al servidor, copia artefactos y ejecuta `deploy.sh`.
   - `release` (`diploma_frontend`): `semantic-release` genera tag y changelog.
3. Supervisar logs en GitLab y en el servidor (`docker compose logs`).

### 5.2 Despliegue manual / rollback
1. Lanzar pipeline `Run pipeline` seleccionando commit/tag (`GIT_CUSTOM_COMMIT_OR_TAG`) y tag de imagen (`TAG`).
2. Una vez completado, acceder al servidor:
# Revertir al tag anterior
```
docker compose -f <ruta>/docker-compose.yml pull
docker compose -f <ruta>/docker-compose.yml up -d
```

3. Si el rollback es completo, eliminar la imagen problemática del registro.

---

## 6. Detalle por Servicio

### 6.1 Resumen de imágenes y puertos

| Proyecto | Imagen publicada | Puerto contenedor | Puerto host (compose) |
|----------|------------------|-------------------|-----------------------|
| diploma-backend | `registry.gitlab.com/diplomas-digitales-bachiller/diploma-backend:latest` | 5000 | 3000 (configurable) |
| documentos-pdf | `registry.gitlab.com/diplomas-digitales-bachiller/documentos-pdf:latest` | 5000 | 5000 |
| servicio-diploma | `registry.gitlab.com/diplomas-digitales-bachiller/servicio-diploma:latest` | 3100 | 3100 |
| diploma_frontend | `registry.gitlab.com/diplomas-digitales-bachiller/diploma_frontend:latest` | 8080 | 8080 / 7171 |
| firma-digital-wrapper | `registry.gitlab.com/diplomas-digitales-bachiller/firma-digital-wrapper:latest` | 8080 | 7171 |

### 6.2 diploma-backend
- **Dockerfile** (`diploma-backend/Dockerfile`): multi-stage Temurin 21 que ejecuta `./mvnw clean package -DskipTests` y arranca con `PropertiesLauncher`.
- **Pipeline** (`diploma-backend/.gitlab-ci.yml`):
  - `build-sonar`: `mvn verify sonar:sonar` habilitado en `main`, `allow_failure`.
  - `build`: evita ejecución si el pipeline se dispara manualmente vía UI (`CI_PIPELINE_SOURCE=web`).
  - `docker-build`: ejecutado automáticamente en `main`, manual en otras ramas; usa `docker:dind`.
  - `deploy`: copia `deploy.sh`, `docker-compose.yml`, archivos de configuración y ejecuta `deploy.sh` dentro de `~/diploma-backend/`.
- **Archivos remotos**: `application.properties`, `model.conf`, `policy.csv`.

### 6.3 documentos-pdf
- **Dockerfile** (`documentos-pdf/Dockerfile`): idéntico a backend, empaqueta `documentos_pdf-0.0.1-SNAPSHOT.jar`.
- **Pipeline** (`documentos-pdf/.gitlab-ci.yml`):
  - `build`: `mvn clean package -DskipTests`.
  - `docker-build`: activo en `main`.
  - `deploy`: sincroniza `deploy.sh`, `docker-compose.yml`, `static/`, `templates/`, `application.properties`.
- **Notas**: dependerá de `diploma-backend` para endpoints y firma; asegurar accesos de red internos.

### 6.4 servicio-diploma
- **Dockerfile** (`servicio-diploma/Dockerfile`): multi-stage Temurin 21, produce `diploma-batik-pdfbox-1.0.0.jar`.
- **Pipeline** (`servicio-diploma/.gitlab-ci.yml`):
  - `build-sonar`: placeholder actual (`ls -lha`), pendiente habilitar comando Sonar real.
  - `build`: Maven wrapper (`CI_PIPELINE_SOURCE=web` salta build).
  - `docker-build`: automático en `main`.
  - `deploy`: copia plantillas a `~/diploma-worker/` y ejecuta `deploy.sh` (revisar ruta destino en servidor antes del primer despliegue).
- **Recomendación**: validar que `deploy.sh` remoto vive en `diploma-worker/` y no en `diploma-backend/`.

### 6.5 diploma_frontend
- **Dockerfile** (`diploma_frontend/dockerfile`): multi-stage Node 22.16, elimina `husky` para producción, instala dependencias producción y arranca `npm run start`.
- **Pipeline** (`diploma_frontend/.gitlab-ci.yml`):
  - `build-sonar`: `sonar-scanner` solo en rama `deploy`, `allow_failure`.
  - `build`: actualmente con `npm install`/`npm run build` comentados; reinstaurar antes de producción.
  - `docker-build`: autenticación, copia `.env` desde `ENV_DEV`, `git checkout` opcional (`GIT_CUSTOM_COMMIT_OR_TAG`), publica imagen.
  - `deploy`: copia `.env`, `deploy.sh`, `docker-compose.yml` a `~/diploma-front/`.
  - `release`: `semantic-release` en `develop`.
- **Ports**: contenedor 8080; ajustar mapeo a 7171 si se requiere dominio dedicado.

### 6.6 firma-digital
- **Dockerfile** (`firma-digital/Dockerfile`): build multi-stage Debian + OpenJDK 15 que clona `jacobitus-servidor` (ADSIB), ejecuta `./gradlew servidor:bootJar` y copia `jacobitus-servidor-1.1.0.jar`.
- **Pipeline** (`firma-digital/.gitlab-ci.yml`):
  - `docker-build`: siempre ejecuta `docker build` y `docker push`.
  - `deploy`: copia `docker-compose.yml` al servidor (`~/firma-digital/`) y ejecuta `docker compose up -d`.
- **Requisitos**: acceso al repositorio ADSIB (SSL ignorado); mantener `docker-compose.yml` con certificados y puertos correctos.

### 6.7 firma-digital-wrapper
- **Dockerfile** (`firma-digital-wrapper/Dockerfile`): `python:3.11-slim`, instala dependencias del sistema y `requirements.txt`, crea `/app/logs`, ejecuta `uvicorn main:app`.
- **Pipeline** (`firma-digital-wrapper/.gitlab-ci.yml`):
  - `docker-build`: push al registro.
  - `deploy`: renderiza `deploy.sh` y `docker-compose.yml`, copia `.env` y ejecuta `deploy.sh` en `~/firma-digital-wrapper/`.
- **Integración**: expone API en 8080 interna, mapeada a 7171 hacia el frontend/backend.

---

## 8. Checklist a revisar

- [ ] Variables protegidas actualizadas (SSH, Registry, Sonar, `.env`).
- [ ] Pipelines recientes en estado **passed** (build, docker-build, deploy, release).
- [ ] Imágenes publicadas en el Container Registry con tag `latest` o versionado.
- [ ] Directorios remotos con configuraciones vigentes y permisos correctos.
- [ ] Servicios respondiendo en puertos configurados (3000/5000/3100/7171/8080).
- [ ] Documentar credenciales y endpoints en inventario interno.

---

## 9. Referencias

- `diploma_frontend/dockerfile`, `diploma_frontend/.gitlab-ci.yml`
- `diploma-backend/Dockerfile`, `diploma-backend/.gitlab-ci.yml`
- `documentos-pdf/Dockerfile`, `documentos-pdf/.gitlab-ci.yml`
- `firma-digital/Dockerfile`, `firma-digital/.gitlab-ci.yml`
- `firma-digital-wrapper/Dockerfile`, `firma-digital-wrapper/.gitlab-ci.yml`
- `servicio-diploma/Dockerfile`, `servicio-diploma/.gitlab-ci.yml`

