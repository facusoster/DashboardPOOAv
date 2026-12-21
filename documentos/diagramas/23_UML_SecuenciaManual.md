# 23. UML - Secuencia de Monitoreo Manual

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1, Spring MVC, Spring Data JPA  
**Tipo de diagrama:** UML de secuencia (Mermaid)

## 1. Objetivo

Representar el recorrido real de un Health Check iniciado manualmente desde la interfaz web, desde la solicitud del usuario hasta la persistencia de la ejecución y del resultado técnico. El diagrama permite identificar la separación entre controlador, coordinación del monitoreo, motor HTTP, evaluación de negocio mediante `HealthCheckProcessor` y servicios de persistencia.

## 2. Diagrama UML de secuencia

```mermaid
sequenceDiagram

    autonumber

    actor Usuario

    participant Web as Navegador

    participant Controller as ApplicationController

    participant Manual as ManualMonitoringService

    participant Apps as ApplicationService

    participant Engine as HealthCheckEngineService

    participant Target as Aplicacion HTTP

    participant Results as ExecutionResultService

    participant Processor as HealthCheckProcessor

    participant Execution as ExecutionService

    Usuario->>Web: Solicitar monitoreo manual

    Web->>Controller: POST /applications/id/monitor

    Controller->>Manual: execute(applicationId)

    Manual->>Apps: findById(applicationId)

    Apps-->>Manual: Application

    Note over Manual: Registrar startTime

    Manual->>Engine: execute(application.url, 10)

    Engine->>Target: GET URL configurada

    alt Respuesta HTTP recibida

        Target-->>Engine: Codigo HTTP

        Note over Engine: HTTP 200 es OK, otros codigos son FAIL

    else Timeout o error de conexion

        Note over Engine: Construir resultado FAIL con mensaje

    end

    Engine-->>Manual: HealthCheckResultDTO

    Note over Manual: Registrar endTime y obtener umbral fijo

    Manual->>Results: calculateDynamicThreshold(applicationId)

    Results-->>Manual: dynamicThreshold

    opt Umbral dinamico no finito o no positivo

        Note over Manual: Utilizar umbral fijo como alternativa

    end

    Note over Manual: Adaptar resultado a ResultDTO e IisHealthCheckDTO

    Manual->>Processor: calculateFinalStatus(dto, fijo, dinamico)

    Processor-->>Manual: ExecutionStatus

    Note over Manual: Construir Execution con componente MANUAL

    Manual->>Execution: save(execution)

    Execution-->>Manual: Execution persistida

    Note over Manual: Asociar ExecutionResult con Execution y Application

    Manual->>Results: save(executionResult)

    Manual-->>Controller: HealthCheckResultDTO

    Controller-->>Web: Redireccionar al detalle de la aplicacion

    Web-->>Usuario: Mostrar detalle actualizado
```

> El diagrama representa el camino normal de ejecución y las alternativas de respuesta HTTP manejadas por el motor. No presupone que un error de persistencia o una excepción de validación produzca una redirección exitosa. Las llamadas a la base de datos se realizan indirectamente a través de los servicios y repositorios JPA.

## 3. Participantes y responsabilidades

| Participante | Responsabilidad |
| --- | --- |
| Usuario y navegador | Iniciar la acción manual y consultar el resultado. |
| `ApplicationController` | Recibir el POST, invocar el servicio y redirigir al detalle de la aplicación. |
| `ManualMonitoringService` | Coordinar la operación, los umbrales, la evaluación y la persistencia. |
| `ApplicationService` | Recuperar la aplicación registrada por su identificador. |
| `HealthCheckEngineService` | Ejecutar el GET HTTP y generar `HealthCheckResultDTO`. |
| Aplicación HTTP | Responder a la comprobación de disponibilidad. |
| `ExecutionResultService` | Calcular el umbral dinámico y persistir el resultado individual. |
| `HealthCheckProcessor` | Definir el contrato de evaluación del estado de negocio. |
| `DefaultHealthCheckProcessor` | Implementar las reglas de evaluación utilizadas por la interfaz inyectada. |
| `ExecutionService` | Persistir la entidad `Execution`. |

## 4. Recorrido detallado

### 4.1. Solicitud desde la interfaz

El usuario acciona la verificación manual de una aplicación. `ApplicationController` recibe `POST /applications/{id}/monitor` y llama a `manualMonitoringService.execute(id)`. Al finalizar correctamente, agrega el resultado al modelo y redirige a `/applications/{id}` con `lastStatus`, `lastHttpStatus` y `lastResponseTime` como parámetros.

### 4.2. Recuperación y ejecución HTTP

`ManualMonitoringService.execute(Long applicationId)` consulta la aplicación con `applicationService.findById(applicationId)` y registra las horas de inicio y finalización alrededor de la llamada HTTP. El motor se invoca con `application.getUrl()` y un timeout configurado en el servicio manual de **10 segundos**.

`HealthCheckEngineService` utiliza `java.net.http.HttpClient` para ejecutar una petición GET. Devuelve `OK` únicamente si recibe HTTP 200; para otros códigos o excepciones controladas devuelve `FAIL` con los datos técnicos correspondientes.

### 4.3. Umbrales y adaptación de DTO

El umbral fijo se obtiene mediante `application.getUmbralRespuestaMs()`. El dinámico se calcula con `executionResultService.calculateDynamicThreshold(applicationId)`; si no es finito o no es positivo, se utiliza el fijo como alternativa.

El servicio transforma el `HealthCheckResultDTO` en un `ResultDTO`, copiando estado y tiempo de respuesta. Después crea un `IisHealthCheckDTO` con una lista que contiene ese resultado, para utilizar el contrato de evaluación compartido.

### 4.4. Evaluación mediante Bridge

El servicio manual declara una dependencia de tipo `HealthCheckProcessor` e invoca:

```java
ExecutionStatus executionStatus = processor.calculateFinalStatus(
        monitoringDTO,
        threshold,
        dynamicThreshold
);
```

La implementación `DefaultHealthCheckProcessor` valida los datos y aplica la prioridad de negocio:

`ERROR > WARNING > DEGRADED > OK`

- `ERROR`: resultado técnico `FAIL`.
- `WARNING`: tiempo mayor que el umbral fijo, si no hay `FAIL`.
- `DEGRADED`: tiempo mayor que el dinámico, si no hay `FAIL` ni `WARNING`.
- `OK`: resultado válido que no supera los umbrales.

El motor HTTP y el procesador tienen responsabilidades diferentes. El primero obtiene evidencia técnica; el segundo interpreta esa evidencia según las reglas de negocio.

### 4.5. Persistencia

Se construye una entidad `Execution` con:

- `executionId` generado mediante UUID.
- `component = "MANUAL"`.
- Referencia a `Application`.
- Fechas de inicio y finalización.
- `durationMs` tomado del tiempo de respuesta HTTP.
- Estado de negocio calculado por el procesador.
- `total = 1` y conteos `okCount`/`failCount` según el estado técnico.

Después se llama a `executionService.save(execution)`.

Se construye `ExecutionResult` con identificador externo, nombre de aplicación, estado técnico `OK`/`FAIL`, código HTTP, tiempo de respuesta, error y referencias a `Execution` y `Application`. Se persiste mediante `executionResultService.save(executionResult)`.

El método está anotado con `@Transactional`, por lo que las operaciones de persistencia participan de la transacción gestionada por Spring según la configuración efectiva.

## 5. Diferencia entre los estados

| Registro | Estado | Significado |
| --- | --- | --- |
| `HealthCheckResultDTO` | `OK` / `FAIL` | Resultado técnico de la petición HTTP. |
| `ExecutionResult.status` | `OK` / `FAIL` | Evidencia técnica almacenada. |
| `Execution.status` | `OK` / `WARNING` / `DEGRADED` / `ERROR` | Evaluación consolidada de negocio. |

Una petición HTTP 200 puede producir `WARNING` o `DEGRADED` si su tiempo de respuesta supera el umbral correspondiente.

## 6. Errores y consideraciones

- El motor captura errores de conexión, timeouts, URL inválida y otras excepciones para construir un resultado técnico `FAIL`.
- El procesador puede lanzar `IllegalArgumentException` ante DTO o umbrales inválidos. Esto no equivale a guardar automáticamente una ejecución `ERROR`.
- No se documenta un evento SSE como parte de este método manual porque no aparece publicado en el flujo `ManualMonitoringService.execute()` revisado.
- El timeout manual es de 10 segundos. No debe confundirse con el timeout del scheduler.
- La redirección final muestra los parámetros del resultado técnico, mientras que el estado de negocio queda persistido en `Execution`.

## 7. Archivos Java involucrados

- `src/main/java/com/dashboard/controller/web/ApplicationController.java`
- `src/main/java/com/dashboard/service/ManualMonitoringService.java`
- `src/main/java/com/dashboard/service/ApplicationService.java`
- `src/main/java/com/dashboard/service/HealthCheckEngineService.java`
- `src/main/java/com/dashboard/service/ExecutionService.java`
- `src/main/java/com/dashboard/service/ExecutionResultService.java`
- `src/main/java/com/dashboard/bridge/HealthCheckProcessor.java`
- `src/main/java/com/dashboard/bridge/DefaultHealthCheckProcessor.java`

## 8. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [02 - Componentes](02_Componentes.md)
- [20 - Casos de uso](20_UML_CasosUso.md)
- [21 - Clases de dominio](21_UML_ClasesDominio.md)
- [22 - Bridge](22_UML_Bridge.md)
- [24 - Secuencia automática](24_UML_SecuenciaAutomatica.md)
- [25 - Secuencia externa](25_UML_SecuenciaExterna.md)
- [26 - Actividad de evaluación](26_UML_ActividadEvaluacion.md)

## 9. Conclusión

El monitoreo manual recorre las capas web, servicios, motor HTTP, evaluación de negocio y persistencia sin depender de PowerShell. La intervención real de `HealthCheckProcessor` demuestra que la separación documentada en el UML de Bridge también se utiliza en la ejecución manual. El registro separado de `Execution` y `ExecutionResult` conserva tanto el estado de negocio como la evidencia técnica de cada comprobación.
