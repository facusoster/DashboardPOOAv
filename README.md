# Dashboard de Monitoreo de Aplicaciones

Proyecto académico desarrollado para la materia **Programación Avanzada**, de la Tecnicatura Superior en Análisis de Sistemas de la Escuela Da Vinci.

## Autor

- **Alumno:** Facundo Soster
- **Profesor:** Lautaro Chiappero
- **Comisión:** ACN3AV

## Descripción

Dashboard web desarrollado con Java 21 y Spring Boot para centralizar el monitoreo de aplicaciones y servicios.

El sistema recibe resultados de health checks en formato JSON mediante una API REST, procesa la información aplicando reglas de negocio, determina el estado de las aplicaciones y registra las ejecuciones en PostgreSQL para su posterior consulta desde la interfaz web.

Actualmente, la integración de monitoreo implementada corresponde a aplicaciones IIS mediante scripts PowerShell.

## Funcionalidades

- Dashboard con indicadores generales.
- Administración de aplicaciones monitoreadas.
- Importación de aplicaciones.
- Recepción de resultados mediante API REST.
- Procesamiento de estados de salud.
- Evaluación mediante umbrales fijos y dinámicos.
- Persistencia de ejecuciones y resultados.
- Consulta del historial de ejecuciones.
- Filtros y paginación.
- Visualización de indicadores y rankings.

## Tecnologías

**Backend**
- Java 21
- Spring Boot 4.1.1
- Spring MVC
- Spring Data JPA
- Hibernate
- Lombok

**Frontend**
- Thymeleaf
- HTML
- CSS
- JavaScript

**Base de datos**
- PostgreSQL 16

**Agentes e infraestructura**
- PowerShell
- Docker
- Docker Compose
- Windows Task Scheduler

## Arquitectura

La aplicación está organizada en capas:

- **Controller:** recibe solicitudes web y peticiones REST.
- **Service:** implementa la lógica de negocio.
- **Repository:** gestiona el acceso a datos mediante Spring Data JPA.
- **Model:** representa las entidades del dominio.
- **DTO:** define las estructuras de intercambio de información.
- **Bridge:** contiene la interfaz `HealthCheckProcessor` y su implementación `DefaultHealthCheckProcessor`.

Flujo general:

```text
PowerShell
    |
    v
API REST
    |
    v
Controller
    |
    v
Service
    |
    v
HealthCheckProcessor
    |
    v
Repository
    |
    v
PostgreSQL
    |
    v
Dashboard Web
```

## Patrón de diseño Bridge

El proyecto incorpora elementos del patrón Bridge para separar el procesamiento de los resultados de monitoreo.

Actualmente se encuentran implementadas la interfaz `HealthCheckProcessor`, su implementación `DefaultHealthCheckProcessor` y la inyección de dependencias mediante la interfaz.

La abstracción de aplicaciones monitoreadas y su conexión completa con los procesadores constituyen una evolución prevista de la arquitectura.

El objetivo es permitir incorporar progresivamente tecnologías como IIS, Tomcat, Apache HTTP Server, Nginx y aplicaciones personalizadas, evitando acoplar las reglas de procesamiento a cada tecnología.

## API REST

Endpoint de recepción de monitoreo IIS:

```http
POST /healthchecks/iis
```

El backend recibe información de ejecución y resultados en formato JSON.

También dispone de un endpoint de estado:

```http
GET /status
```

## Estructura del proyecto

```text
DashboardPOOAv/
├── app/
│   └── dashboard/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/dashboard/
│       │   │   │   ├── bridge/
│       │   │   │   ├── controller/
│       │   │   │   ├── dto/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/
│       │   │   │   ├── security/
│       │   │   │   └── service/
│       │   │   └── resources/
│       │   │       ├── static/
│       │   │       └── templates/
│       │   └── test/
│       ├── Dockerfile
│       ├── mvnw
│       └── pom.xml
├── docker-compose.yml
└── README.md
```

## Requisitos

- JDK 21.
- Docker Engine.
- Docker Compose.
- Git.

## Configuración

Spring Boot utiliza dos archivos de configuración:

- `application.properties`: contiene la configuración general y define el perfil activo.
- `application-dev.properties`: contiene los parámetros específicos del entorno de desarrollo, incluida la conexión a PostgreSQL y la configuración de JPA.

No se deben publicar contraseñas ni credenciales reales. Para ejecutar el proyecto, adaptar los parámetros de conexión al entorno local.

## Ejecución

Desde la raíz del repositorio, iniciar PostgreSQL:

```bash
docker compose up -d
```

Ingresar al proyecto:

```bash
cd app/dashboard
```

Ejecutar la aplicación:

```bash
./mvnw spring-boot:run
```

Por defecto, la aplicación queda disponible en:

```text
http://localhost:8080
```

## Pruebas

Ejecutar las pruebas automatizadas:

```bash
./mvnw clean test
```

## Archivos de entrega

Los scripts PowerShell y los archivos JSON utilizados para el monitoreo se entregan junto con el paquete complementario de la presentación.

El código fuente y sus recursos se encuentran disponibles en este repositorio.

## Repositorio

https://github.com/facusoster/DashboardPOOAv

Proyecto académico – Programación Avanzada – Escuela Da Vinci.