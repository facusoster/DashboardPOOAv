# 20. UML - Casos de Uso

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1  
**Tipo de diagrama:** Casos de uso, representados mediante Mermaid `flowchart`

## 1. Objetivo

Describir las funcionalidades del Dashboard de Monitoreo de Aplicaciones desde la perspectiva de quienes interactúan con él. El diagrama identifica los permisos de consulta y administración, además de los dos mecanismos de integración operativa: monitoreo programado y recepción de resultados externos. No representa clases, controladores, repositorios ni llamadas internas.

## 2. Diagrama de casos de uso

```mermaid
flowchart LR
    ADMIN["Administrador (ADMIN)"]
    USER["Usuario (USER)"]
    EXT["Sistema externo / PowerShell"]

    subgraph SISTEMA["Dashboard de Monitoreo de Aplicaciones"]
        LOGIN(["Iniciar sesión"])
        DASH(["Consultar dashboard y estados"])
        APPS(["Consultar aplicaciones"])
        MET(["Consultar métricas y rankings"])
        HIST(["Consultar historial de ejecuciones"])
        GEST(["Gestionar aplicaciones"])
        CONF(["Configurar URL, criticidad y umbrales"])
        ACT(["Activar o desactivar monitoreo"])
        MAN(["Ejecutar Health Check manual"])
        AUTO(["Ejecutar monitoreo programado"])
        ING(["Recibir resultados JSON externos"])
    end

    ADMIN --> LOGIN
    ADMIN --> DASH
    ADMIN --> APPS
    ADMIN --> MET
    ADMIN --> HIST
    ADMIN --> GEST
    ADMIN --> CONF
    ADMIN --> ACT
    ADMIN --> MAN

    USER --> LOGIN
    USER --> DASH
    USER --> APPS
    USER --> MET
    USER --> HIST

    EXT --> ING
    GEST -. "incluye configuración" .-> CONF
    GEST -. "incluye activación" .-> ACT
```

> **Convención:** Mermaid `flowchart` permite una representación legible de casos de uso, aunque no reproduce toda la notación gráfica UML formal. El monitoreo programado aparece dentro del sistema porque Spring Scheduling es un mecanismo interno y no un actor externo. La recepción JSON externa no presupone acceso público: su autorización depende de la configuración de seguridad.

## 3. Actores

### 3.1. Administrador (ADMIN)

Usuario autenticado con permisos para administrar las aplicaciones monitoreadas. Puede consultar el dashboard, las métricas y el historial, registrar y modificar aplicaciones, configurar sus parámetros, activar o desactivar su monitoreo y solicitar verificaciones manuales autorizadas.

### 3.2. Usuario (USER)

Usuario autenticado con permisos de consulta. Puede visualizar el dashboard, las aplicaciones registradas, sus estados de salud, indicadores, rankings e historial. No se le atribuyen operaciones administrativas.

### 3.3. Sistema externo

Representa una herramienta capaz de enviar resultados de monitoreo en formato JSON a la API REST. El escenario documentado incluye scripts PowerShell para aplicaciones IIS. Este actor no sustituye al motor HTTP autónomo desarrollado en Java.

## 4. Casos de uso

| Caso de uso | Actor o disparador | Resultado esperado |
| --- | --- | --- |
| Iniciar sesión | ADMIN / USER | Acceso a las funciones permitidas por el rol. |
| Consultar dashboard y estados | ADMIN / USER | Visualización del estado general de las aplicaciones. |
| Consultar aplicaciones | ADMIN / USER | Lista y detalles de aplicaciones registradas. |
| Consultar métricas y rankings | ADMIN / USER | Indicadores de disponibilidad y rendimiento. |
| Consultar historial | ADMIN / USER | Consulta de ejecuciones y resultados históricos. |
| Gestionar aplicaciones | ADMIN | Registro y modificación de aplicaciones monitoreadas. |
| Configurar monitoreo | ADMIN | Definición de URL, criticidad y umbrales. |
| Activar/desactivar monitoreo | ADMIN | Cambio de participación en ciclos automáticos. |
| Ejecutar Health Check manual | ADMIN | Verificación HTTP solicitada desde la interfaz y registro de resultados. |
| Ejecutar monitoreo programado | Spring Scheduling (interno) | Verificaciones periódicas de aplicaciones activas. |
| Recibir resultados externos | Sistema externo | Recepción y procesamiento de resultados JSON por API REST. |

## 5. Descripción de los casos principales

### 5.1. Autenticación y consulta

El usuario accede mediante el inicio de sesión de Spring Security. Según su rol, puede consultar aplicaciones, estados `OK`, `WARNING`, `DEGRADED` y `ERROR`, tiempos de respuesta, Health Score, promedios, desvío estándar, rankings e historial. La interfaz puede actualizar la información mediante Server-Sent Events (SSE).

### 5.2. Administración de aplicaciones

El administrador registra o modifica aplicaciones y configura URL de monitoreo, criticidad, umbrales y condición activa/inactiva. Las aplicaciones activas pueden incorporarse al siguiente ciclo del scheduler sin cambios en el código fuente.

### 5.3. Ejecución manual

Un administrador autorizado solicita un Health Check. El backend ejecuta la verificación HTTP mediante el motor Java, evalúa los resultados según las reglas de negocio y registra la ejecución. El detalle técnico se desarrolla en `23_UML_SecuenciaManual.md`.

### 5.4. Monitoreo automático

Spring Scheduling dispara los ciclos programados sin intervención de un usuario. El sistema consulta aplicaciones activas, ejecuta verificaciones, procesa y persiste resultados. Tras el ciclo, puede notificar a los navegadores mediante SSE. Se desarrolla en `24_UML_SecuenciaAutomatica.md`.

### 5.5. Recepción de resultados externos

Una herramienta externa envía resultados JSON mediante la API REST. La aplicación procesa los datos según el flujo de integración conservado de la etapa original con PowerShell. Se desarrolla en `25_UML_SecuenciaExterna.md`.

## 6. Alcance y exclusiones

- Se documentan funcionalidades actuales del Dashboard, no casos de uso del proyecto Laravel original.
- No se incluye registro público de usuarios ni CRUD de scripts.
- La entidad `Script` puede permanecer en el modelo de persistencia sin convertirse en un caso de uso administrativo.
- La ejecución automática se representa como comportamiento del sistema, no como una acción iniciada por un actor humano.
- No se representan validaciones, consultas SQL, controladores, métodos Java ni decisiones internas de evaluación; esos detalles pertenecen a los demás diagramas.
- Los permisos específicos de cada endpoint y la disponibilidad exacta de operaciones de usuario deben contrastarse con la configuración y el código vigentes antes de cerrar la entrega.

## 7. Relación con otros diagramas

| Diagrama | Qué amplía |
| --- | --- |
| `21_UML_ClasesDominio.md` | Estructura de las clases y asociaciones Java. |
| `22_UML_Bridge.md` | Separación implementada del procesamiento de resultados. |
| `23_UML_SecuenciaManual.md` | Interacciones de una verificación manual. |
| `24_UML_SecuenciaAutomatica.md` | Ciclo del scheduler y actualización SSE. |
| `25_UML_SecuenciaExterna.md` | Recepción de JSON por API REST. |
| `26_UML_ActividadEvaluacion.md` | Decisiones de evaluación técnica y de negocio. |

## 8. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [02 - Componentes del sistema](02_Componentes.md)
- [10 - Diagrama Entidad-Relación](10_DER.md)
- [11 - Modelo de dominio](11_ModeloDominio.md)


## 9. Consideraciones finales

Este diagrama resume el alcance funcional del Dashboard desde sus actores y operaciones. Distingue la consulta y administración humanas del monitoreo automático y de la integración externa. Los diagramas de secuencia y actividad profundizan en el funcionamiento interno sin ampliar artificialmente el alcance del sistema.
