# 24. UML - Secuencia de Monitoreo Automático

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1, Spring Scheduling, Spring Data JPA, SSE  
**Tipo:** Diagrama UML de secuencia en Mermaid

## 1. Objetivo

Describir el ciclo automático de Health Checks, desde el disparo de Spring Scheduling hasta la notificación SSE al dashboard. El modelo distingue la verificación HTTP, la evaluación mediante `HealthCheckProcessor`, las transacciones independientes por aplicación y el evento único de cierre del ciclo.

## 2. Diagrama de secuencia

```mermaid
sequenceDiagram
    autonumber
    participant Scheduler as Spring Scheduling
    participant Scheduled as ScheduledMonitorService
    participant Apps as ApplicationService
    participant Engine as HealthCheckEngineService
    participant Target as Aplicación HTTP
    participant Results as ExecutionResultService
    participant Processor as HealthCheckProcessor
    participant Tx as TransactionTemplate
    participant Executions as ExecutionService
    participant Events as ApplicationEventPublisher
    participant Notify as DashboardNotificationService
    participant Browser as Navegador SSE

    Scheduler->>Scheduled: monitorApplications() cada 300000 ms
    Scheduled->>Apps: findActiveApplications()
    Apps-->>Scheduled: List<Application>
    loop Por cada aplicación activa
        alt Procesamiento sin RuntimeException
            Scheduled->>Engine: execute(url, 5)
            Engine->>Target: GET HTTP
            alt Respuesta HTTP
                Target-->>Engine: Código HTTP
            else Timeout o error de conexión
                Note over Engine: Crear resultado técnico FAIL
            end
            Engine-->>Scheduled: HealthCheckResultDTO
            Scheduled->>Results: calculateDynamicThreshold(application.id)
            Results-->>Scheduled: Umbral dinámico
            Note over Scheduled: Si no es válido, usar umbral fijo
            Note over Scheduled: Adaptar resultado a IisHealthCheckDTO
            Scheduled->>Processor: calculateFinalStatus(dto, fijo, dinámico)
            Processor-->>Scheduled: ExecutionStatus
            Note over Scheduled: Crear Execution y preparar transacción individual
            Scheduled->>Tx: execute(callback)
            Tx->>Executions: save(Execution)
            Executions-->>Tx: Execution guardada
            Tx->>Results: save(ExecutionResult)
            Tx-->>Scheduled: Fin de transacción
            Note over Scheduled: Incrementar contador de exitosas
        else RuntimeException en la aplicación
            Note over Scheduled: Registrar error e incrementar fallidas
            Note over Scheduled: Continuar con la siguiente aplicación
        end
    end
    Scheduled->>Events: publishEvent(monitoring-cycle-completed)
    Events->>Notify: onMonitoringCycleCompleted(event)
    Notify->>Browser: SSE monitoring-cycle-completed (timestamp)
    Note over Browser: El cliente puede refrescar la información del dashboard
```

> Es una representación de las llamadas funcionales. El envío SSE ocurre a los clientes conectados, y no implica que el scheduler consulte directamente el navegador. El flujo de error indica excepciones `RuntimeException` capturadas por el ciclo; un resultado HTTP `FAIL` normalmente se procesa y persiste como resultado técnico, sin ser por sí mismo una excepción del ciclo.

## 3. Participantes

| Participante | Responsabilidad |
| --- | --- |
| Spring Scheduling | Disparar el método programado. |
| `ScheduledMonitorService` | Coordinar aplicaciones, verificaciones, evaluación, transacciones, conteos y evento final. |
| `ApplicationService` | Consultar aplicaciones activas. |
| `HealthCheckEngineService` | Ejecutar HTTP GET y devolver `HealthCheckResultDTO`. |
| `ExecutionResultService` | Calcular umbral dinámico y guardar el resultado técnico. |
| `HealthCheckProcessor` | Contrato para evaluar el estado de negocio. |
| `ExecutionService` | Guardar la ejecución consolidada. |
| `TransactionTemplate` | Delimitar la transacción de persistencia de cada aplicación. |
| `ApplicationEventPublisher` | Publicar el evento de ciclo completado. |
| `DashboardNotificationService` | Escuchar el evento y enviar notificaciones SSE. |
| Navegador | Mantener la suscripción SSE y reaccionar ante nuevas notificaciones. |

## 4. Ejecución paso a paso

### 4.1. Inicio programado

`ScheduledMonitorService.monitorApplications()` está anotado con `@Scheduled(fixedRate = 300000)`, equivalente a un intervalo configurado de cinco minutos entre inicios programados, sujeto al funcionamiento del scheduler. La habilitación de Scheduling se configura mediante `@EnableScheduling` y la propiedad `dashboard.scheduling.enabled`.

### 4.2. Selección de aplicaciones

El servicio llama a `applicationService.findActiveApplications()` y recorre la lista devuelta. Las aplicaciones activas pueden incorporarse a ciclos posteriores sin modificar el código. Se mantienen contadores de aplicaciones procesadas correctamente y aplicaciones cuyo procesamiento lanzó una excepción.

### 4.3. Verificación HTTP

Para cada aplicación, `monitorApplication(application)` registra inicio y fin y llama a `healthCheckEngineService.execute(application.getUrl(), 5)`. El timeout configurado para este flujo es de **5 segundos**, diferente de los 10 segundos del monitoreo manual.

El motor Java clasifica HTTP 200 como `OK`; otros códigos HTTP o fallas controladas producen `FAIL`, con código HTTP, tiempo y eventual mensaje de error.

### 4.4. Evaluación del estado

Se recupera el umbral fijo con `application.getUmbralRespuestaMs()` y se calcula el dinámico a partir del historial con `executionResultService.calculateDynamicThreshold(application.getId())`. Si el valor dinámico no es finito o no es positivo, se reemplaza por el umbral fijo.

El resultado técnico se adapta a `ResultDTO` e `IisHealthCheckDTO`. Luego se llama a `processor.calculateFinalStatus(...)`. El contrato corresponde a `HealthCheckProcessor`, con la implementación concreta `DefaultHealthCheckProcessor`.

La prioridad de negocio es:

1. `ERROR`: resultado técnico `FAIL`.
2. `WARNING`: tiempo mayor que el umbral fijo, sin `FAIL`.
3. `DEGRADED`: tiempo mayor que el dinámico, sin estados de mayor prioridad.
4. `OK`: sin fallas ni superaciones de umbrales.

### 4.5. Persistencia por aplicación

El servicio construye una entidad `Execution` con UUID, componente tomado de `application.getTipo()`, fechas, duración, estado de negocio y contadores técnicos. Utiliza `TransactionTemplate(transactionManager)` para guardar dentro de una transacción individual:

1. `executionService.save(execution)`.
2. `executionResultService.save(executionResult)` con referencia a la ejecución persistida y a la aplicación.

Esto mantiene juntos los registros de una misma verificación. No equivale a una única transacción que abarque todas las aplicaciones del ciclo.

### 4.6. Manejo de errores

Cada llamada a `monitorApplication` está dentro de un `try/catch (RuntimeException)` en el bucle. Si una aplicación falla durante su procesamiento, el servicio registra el error, incrementa `failedExecutions` y continúa con las siguientes.

Un Health Check con estado técnico `FAIL` puede guardarse correctamente y contar como **procesamiento exitoso del ciclo**. El contador `failedExecutions` registra errores de procesamiento, no necesariamente aplicaciones que respondieron con fallo HTTP.

### 4.7. Publicación del evento y SSE

Al terminar el recorrido, el servicio registra los contadores y publica un único `PayloadApplicationEvent` cuyo contenido es `monitoring-cycle-completed`.

`DashboardNotificationService` escucha eventos mediante `@EventListener`, comprueba que el payload coincida con la constante y notifica a sus clientes `SseEmitter` conectados. Envía un evento SSE llamado `monitoring-cycle-completed` con un timestamp. Si un cliente desconectado provoca un error, lo elimina de la colección de emisores.

El navegador se suscribe mediante `GET /dashboard/events`, implementado en `DashboardSseController`. La recepción del evento permite al cliente actualizar la información presentada, sin que el evento contenga por sí mismo todas las métricas.

## 5. Diferencias con el monitoreo manual

| Aspecto | Manual | Automático |
| --- | --- | --- |
| Inicio | Solicitud web `POST /applications/{id}/monitor` | `@Scheduled(fixedRate = 300000)` |
| Coordinación | `ManualMonitoringService` | `ScheduledMonitorService` |
| Aplicaciones | Una seleccionada | Lista de activas |
| Timeout HTTP | 10 segundos | 5 segundos |
| Procesamiento | `HealthCheckProcessor` | `HealthCheckProcessor` |
| Persistencia | Método `@Transactional` | `TransactionTemplate` por aplicación |
| Actualización de interfaz | Redirección al detalle | Evento Spring y SSE al finalizar el ciclo |

## 6. Consideraciones técnicas

- `HealthCheckEngineService` obtiene resultados HTTP; `HealthCheckProcessor` evalúa su significado de negocio. Son responsabilidades distintas.
- La clasificación técnica `OK`/`FAIL` se conserva en `ExecutionResult`; la clasificación `OK`/`WARNING`/`DEGRADED`/`ERROR` se guarda en `Execution`.
- La publicación del evento ocurre después del bucle, incluso si algunas aplicaciones produjeron excepciones capturadas.
- No se debe confundir el evento de finalización con un evento por cada aplicación.
- El servicio no ejecuta scripts PowerShell para realizar el monitoreo HTTP autónomo.

## 7. Archivos Java involucrados

- `src/main/java/com/dashboard/config/SchedulingConfig.java`
- `src/main/java/com/dashboard/service/ScheduledMonitorService.java`
- `src/main/java/com/dashboard/service/HealthCheckEngineService.java`
- `src/main/java/com/dashboard/service/ApplicationService.java`
- `src/main/java/com/dashboard/service/ExecutionService.java`
- `src/main/java/com/dashboard/service/ExecutionResultService.java`
- `src/main/java/com/dashboard/bridge/HealthCheckProcessor.java`
- `src/main/java/com/dashboard/bridge/DefaultHealthCheckProcessor.java`
- `src/main/java/com/dashboard/service/DashboardNotificationService.java`
- `src/main/java/com/dashboard/controller/web/DashboardSseController.java`

## 8. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [02 - Componentes del sistema](02_Componentes.md)
- [20 - Casos de uso](20_UML_CasosUso.md)
- [22 - Bridge](22_UML_Bridge.md)
- [23 - Secuencia manual](23_UML_SecuenciaManual.md)
- [25 - Secuencia externa](25_UML_SecuenciaExterna.md)
- [26 - Actividad de evaluación](26_UML_ActividadEvaluacion.md)

## 9. Conclusión

El monitoreo automático combina Spring Scheduling, motor HTTP Java, procesamiento desacoplado por `HealthCheckProcessor`, persistencia transaccional individual y notificación SSE por ciclo. La arquitectura permite seguir monitoreando otras aplicaciones si una verificación produce una excepción y evita publicar actualizaciones parciales antes de completar el recorrido del ciclo.
