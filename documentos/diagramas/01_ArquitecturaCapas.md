# Arquitectura por capas y Spring MVC

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1, Spring MVC, Spring Security, Thymeleaf, Spring Data JPA

## 1. Objetivo

Representar la arquitectura lógica de la aplicación y el recorrido de las solicitudes web, diferenciando la presentación, el control de acceso, la lógica de negocio y la persistencia. También se identifican los mecanismos de monitoreo y actualización del dashboard.

## 2. Diagrama

```mermaid
flowchart TB
    U["Usuario / Navegador"] --> SEC["Spring Security / filtros"]
    SEC --> CTRL["Spring MVC / Controllers"]
    CTRL --> VIEW["Thymeleaf / HTML"]
    VIEW --> U
    CTRL --> SVC["Services / lógica de negocio"]
    SVC --> REPO["Repositories / Spring Data JPA"]
    REPO --> ENT["Entidades JPA"]
    ENT --> DB[("PostgreSQL: Ubuntu / H2 File: Windows")]
    SVC --> ENGINE["HealthCheckEngineService / HttpClient"]
    ENGINE --> EXT["Aplicaciones HTTP monitoreadas"]
    SCHED["Spring Scheduling"] --> SVC
    API["Resultados externos / API REST"] --> SEC
    SVC --> PROC["HealthCheckProcessor / DefaultHealthCheckProcessor"]
    SVC --> SSE["Eventos SSE"]
    SSE --> U
```

> Diagrama lógico simplificado. Las flechas representan interacciones y dependencias conceptuales, no necesariamente llamadas directas entre clases. La recepción externa está sujeta a la configuración de seguridad correspondiente.

## 3. Componentes

| Componente | Responsabilidad |
| --- | --- |
| Navegador y Thymeleaf | Presentar formularios, vistas, indicadores e historial. |
| Spring Security | Gestionar autenticación, roles ADMIN/USER y restricciones de acceso. |
| Controllers | Atender solicitudes web y endpoints REST, delegando operaciones. |
| Services | Coordinar monitoreos, aplicar reglas de negocio y preparar datos. |
| HealthCheckEngineService | Ejecutar comprobaciones HTTP mediante `java.net.http.HttpClient`. |
| Spring Scheduling | Disparar ciclos automáticos de monitoreo. |
| HealthCheckProcessor | Abstraer parte del procesamiento de resultados mediante una interfaz. |
| Repositories y entidades JPA | Consultar y persistir aplicaciones, ejecuciones, resultados y usuarios. |
| PostgreSQL / H2 File | Almacenar datos según el perfil de ejecución. |
| SSE | Notificar actualizaciones del dashboard a navegadores conectados. |

## 4. Flujos principales

### 4.1. Solicitud web

1. El usuario accede a una URL desde el navegador.
2. Los filtros de Spring Security aplican las restricciones configuradas.
3. El controlador recibe la solicitud y, cuando corresponde, delega en servicios.
4. Los servicios consultan o modifican información mediante repositorios JPA.
5. El controlador devuelve la vista Thymeleaf correspondiente, que genera HTML para el navegador.

### 4.2. Monitoreo manual

1. El usuario autorizado solicita una verificación desde la interfaz.
2. El backend coordina la ejecución del Health Check HTTP.
3. El resultado técnico se evalúa mediante las reglas de negocio.
4. Se persisten la ejecución y sus resultados.
5. El dashboard permite consultar el estado y el historial.

### 4.3. Monitoreo automático

1. Spring Scheduling inicia un ciclo según su configuración.
2. El backend selecciona las aplicaciones activas y ejecuta verificaciones HTTP.
3. Se procesan y persisten los resultados.
4. Al finalizar el ciclo se publica un evento interno que permite actualizar el dashboard mediante SSE.

### 4.4. Integración externa

La API REST conserva la recepción de resultados externos, por ejemplo desde scripts PowerShell. Es un mecanismo complementario: el monitoreo HTTP principal se ejecuta autónomamente en Java.

## 5. Persistencia y entornos

- **Ubuntu, perfil `dev`:** PostgreSQL.
- **Windows, perfil `windows`:** H2 File, con persistencia local.
- Ambos entornos utilizan el mismo proyecto Java y la misma lógica de negocio.

## 6. Alcance y consideraciones

- El diagrama describe una arquitectura basada en Spring MVC y capas, no una reproducción literal de Laravel MVC.
- `HealthCheckProcessor` y `DefaultHealthCheckProcessor` reflejan la separación implementada del procesamiento; no se afirma que exista una abstracción Bridge completa para todas las tecnologías de monitoreo.
- La entidad `Script` se conserva en el dominio, pero su CRUD no forma parte del alcance final.
- Este diagrama no sustituye los diagramas de clases, secuencia, actividad ni el DER.
- Antes de cerrar la documentación, los nombres de métodos y las relaciones concretas deben contrastarse con el código fuente vigente.

## 7. Documentación relacionada

- HOME. descripción funcional, arquitectura y ejecución.
- `21_UML_ClasesDominio.md`: estructura del dominio (planificado).
- `22_UML_Bridge.md`: abstracción de procesamiento (planificado).
- `23_UML_SecuenciaManual.md` y `24_UML_SecuenciaAutomatica.md`: detalle de flujos (planificados).
- `25_UML_SecuenciaExterna.md`: integración REST (planificado).
