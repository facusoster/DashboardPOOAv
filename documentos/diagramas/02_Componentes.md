# 02. Componentes del Sistema

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Stack:** Java 21, Spring Boot 4.1.1, Thymeleaf, Spring Data JPA  
**Tipo:** Diagrama lógico de componentes

## 1. Objetivo

Presentar los módulos funcionales y técnicos del Dashboard de Monitoreo de Aplicaciones y las interacciones entre ellos. A diferencia de `01_ArquitecturaCapas.md`, este documento destaca las responsabilidades de los subsistemas de presentación, seguridad, administración, monitoreo, evaluación, persistencia e integración externa.

## 2. Diagrama de componentes

```mermaid
flowchart LR
    U["Usuario / navegador"]
    A["Aplicaciones HTTP monitoreadas"]
    PS["Scripts PowerShell / resultados JSON"]

    subgraph FE["Presentación"]
      UI["Thymeleaf + HTML/CSS/JavaScript"]
      LIVE["Cliente SSE"]
    end
    subgraph BE["Aplicación Spring Boot"]
      SEC["Spring Security"]
      WEB["Controladores web"]
      REST["API REST de resultados externos"]
      ADM["Servicios de administración"]
      MON["Servicios de monitoreo"]
      SCHED["Spring Scheduling"]
      ENG["HealthCheckEngineService / HttpClient"]
      EVAL["Reglas de negocio / HealthCheckProcessor"]
      MET["Métricas, rankings e historial"]
      EVENT["Eventos y publicación SSE"]
    end
    subgraph DATA["Persistencia"]
      JPA["Spring Data JPA / Hibernate"]
      DB[("PostgreSQL dev / H2 File windows")]
    end

    U <--> UI
    U --> LIVE
    UI --> SEC
    SEC --> WEB
    PS --> REST
    REST --> EVAL
    WEB --> ADM
    WEB --> MON
    WEB --> MET
    SCHED --> MON
    MON --> ENG
    ENG --> A
    MON --> EVAL
    EVAL --> JPA
    ADM --> JPA
    MET --> JPA
    JPA --> DB
    MON --> EVENT
    EVENT --> LIVE
```

> **Lectura:** es una vista lógica de alto nivel, no un mapa exacto de llamadas entre clases. Los controles de seguridad de los endpoints REST dependen de la configuración real de Spring Security. El flujo SSE representa la actualización del dashboard tras los ciclos automáticos.

## 3. Componentes y responsabilidades

| Bloque | Componente | Responsabilidad |
| --- | --- | --- |
| Presentación | Thymeleaf, HTML, CSS y JavaScript | Mostrar vistas, formularios, estados, indicadores e historial. |
| Presentación | Cliente SSE | Recibir avisos para actualizar el dashboard sin recarga manual. |
| Seguridad | Spring Security | Autenticar usuarios, gestionar sesiones, CSRF y permisos ADMIN/USER. |
| Acceso web | Controllers | Recibir solicitudes, coordinar servicios y devolver vistas. |
| Integración | API REST | Recibir resultados JSON de fuentes externas, incluido el escenario IIS/PowerShell. |
| Administración | Servicios de aplicaciones | Registrar y modificar aplicaciones, URL, criticidad, umbrales y activación. |
| Monitoreo | Servicios de monitoreo | Coordinar verificaciones manuales y automáticas. |
| Monitoreo | Spring Scheduling | Iniciar ciclos periódicos para aplicaciones activas. |
| Monitoreo | HealthCheckEngineService | Ejecutar verificaciones HTTP con `java.net.http.HttpClient`. |
| Evaluación | Reglas de negocio y HealthCheckProcessor | Procesar resultados y determinar estados e indicadores según umbrales. |
| Consulta | Métricas, rankings e historial | Preparar información agregada e histórica para la interfaz. |
| Eventos | Publicación SSE | Notificar la finalización de ciclos automáticos a clientes conectados. |
| Datos | Spring Data JPA / Hibernate | Gestionar entidades y acceso a la base de datos. |
| Datos | PostgreSQL / H2 File | Conservar aplicaciones, ejecuciones, resultados y usuarios según el entorno. |

## 4. Interacciones principales

### 4.1. Administración

El usuario autorizado utiliza las vistas web para registrar o modificar aplicaciones. Los controladores delegan en servicios, que validan y persisten los cambios mediante JPA. Las aplicaciones activas quedan disponibles para los siguientes ciclos de monitoreo.

### 4.2. Monitoreo manual

Una acción desde la interfaz inicia la coordinación del Health Check. El motor Java realiza la solicitud HTTP, los servicios procesan el resultado y se registra la ejecución con sus datos técnicos y estado de negocio.

### 4.3. Monitoreo automático

Spring Scheduling dispara los ciclos programados. Se verifican las aplicaciones activas, se procesan y almacenan los resultados y, al terminar el ciclo, se comunica un evento para actualizar la interfaz mediante SSE.

### 4.4. Integración externa

La API REST permite recibir resultados JSON de herramientas externas, como scripts PowerShell usados para IIS. Este canal complementa al motor HTTP Java y no es una dependencia del monitoreo principal.

### 4.5. Consulta de indicadores

El backend consulta las ejecuciones y resultados persistidos para presentar estados OK, WARNING, DEGRADED y ERROR, tiempos de respuesta, promedios, desvíos, Health Score, rankings e historial.

## 5. Persistencia y modelo de dominio

Las entidades persistentes documentadas son `Application`, `Execution`, `ExecutionResult`, `User` y `Script`. `Script` se conserva por compatibilidad con el diseño anterior, pero su CRUD no integra el alcance final. En Ubuntu se utiliza PostgreSQL (perfil `dev`); en la distribución Windows, H2 File (perfil `windows`).

## 6. Alcance del diagrama

- Se documentan los componentes identificados en la descripción vigente del proyecto, sin incorporar Blade, Vite, Eloquent ni otros elementos exclusivos de Laravel.
- `HealthCheckProcessor` y `DefaultHealthCheckProcessor` representan la separación existente del procesamiento. No se afirma que el patrón Bridge esté implementado para todas las tecnologías posibles.
- El esquema no reemplaza el DER ni los UML de clases, secuencia o actividad.
- La relación exacta entre clases, métodos y eventos debe contrastarse con el código fuente antes de cerrar la versión definitiva.

## 7. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [21 - UML de clases de dominio](21_UML_ClasesDominio.md) (planificado)
- [22 - UML Bridge](22_UML_Bridge.md) (planificado)
- [23 - Secuencia manual](23_UML_SecuenciaManual.md) (planificado)
- [24 - Secuencia automática](24_UML_SecuenciaAutomatica.md) (planificado)
- [25 - Secuencia externa](25_UML_SecuenciaExterna.md) (planificado)

> **Nota de ruta:** el enlace a HOME supone la estructura `docs/HOME.md` y `diagramas/02_Componentes.md` como carpetas hermanas. Si HOME está en otra ubicación, ajustar solamente la ruta relativa del enlace.

## 8. Consideración final

La aplicación separa presentación, seguridad, administración, monitoreo, evaluación y persistencia. El motor HTTP en Java permite realizar verificaciones autónomas, mientras que la API REST conserva la integración con resultados externos. Esta vista complementa el diagrama de arquitectura por capas al mostrar los módulos y sus responsabilidades.
