# 25. UML - Secuencia de Integración Externa

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1, Spring MVC, Spring Security, Spring Data JPA  
**Tipo:** UML de secuencia con Mermaid

## 1. Objetivo

Representar cómo el Dashboard recibe, evalúa y persiste resultados de monitoreo generados fuera de Java, especialmente por scripts PowerShell para IIS. Este flujo conserva la integración original del segundo parcial y complementa al motor HTTP autónomo utilizado en el monitoreo manual y automático.

## 2. Diagrama de secuencia

```mermaid
sequenceDiagram
    autonumber
    actor Origen as Cliente externo / PowerShell
    participant Security as Spring Security
    participant Controller as IisHealthCheckController
    participant Service as HealthCheckService
    participant Apps as ApplicationService
    participant Results as ExecutionResultService
    participant Processor as HealthCheckProcessor
    participant Exec as ExecutionService

    Origen->>Security: POST /healthchecks/iis con JSON
    alt Acceso autorizado y solicitud aceptada
        Security->>Controller: receive(IisHealthCheckDTO)
        Controller->>Service: process(dto)
        opt Lista de resultados no vacía
            Service->>Apps: findByExternalId(primer result.id)
            Apps-->>Service: Application o null
            opt Aplicación encontrada y con umbral fijo
                Service->>Results: calculateDynamicThreshold(application.id)
                Results-->>Service: Umbral dinámico
                Note over Service: Si dinámico <= 0, utilizar fijo
            end
        end
        Note over Service: Por defecto fijo=1000 ms y dinámico=fijo
        Service->>Processor: calculateFinalStatus(dto, fijo, dinámico)
        alt Datos válidos
            Processor-->>Service: ExecutionStatus
            Note over Service: Construir Execution desde DTO y estado final
            Service->>Exec: save(Execution)
            Exec-->>Service: Execution persistida
            loop Por cada ResultDTO
                Service->>Apps: findByExternalId(result.id)
                Apps-->>Service: Application o null
                Note over Service: Construir ExecutionResult
                Service->>Results: save(ExecutionResult)
            end
            Service-->>Controller: Fin de process(dto)
            Controller-->>Origen: HTTP 200 sin cuerpo
        else DTO o umbrales inválidos
            Note over Processor,Service: IllegalArgumentException
            Note over Origen,Controller: No se devuelve el 200 de éxito
        end
    else Sin autenticación o rol requerido
        Security-->>Origen: Solicitud rechazada o redirigida según configuración
    end
```

> Este diagrama muestra el recorrido funcional del código. No atribuye un código HTTP específico a todas las excepciones, porque no se verificó un manejador global que las transforme. Tampoco presupone que los clientes externos puedan acceder sin autenticación.

## 3. Participantes y responsabilidades

| Participante | Responsabilidad |
| --- | --- |
| Cliente externo / PowerShell | Ejecutar comprobaciones externas y enviar un JSON compatible. |
| Spring Security | Aplicar autenticación, rol y protección de solicitudes. |
| `IisHealthCheckController` | Recibir el POST, delegar en el servicio y responder HTTP 200 cuando termina correctamente. |
| `HealthCheckService` | Determinar umbrales, coordinar evaluación y persistir los registros. |
| `ApplicationService` | Buscar aplicaciones por `externalId`. |
| `ExecutionResultService` | Calcular umbral dinámico y guardar resultados técnicos. |
| `HealthCheckProcessor` | Definir el contrato de evaluación de negocio. |
| `DefaultHealthCheckProcessor` | Implementar validaciones y prioridades de estados. |
| `ExecutionService` | Guardar la ejecución consolidada. |

## 4. Punto de entrada REST

El controlador está anotado con `@RestController` y `@RequestMapping("/healthchecks/iis")`. Su método `receive(@RequestBody IisHealthCheckDTO dto)` atiende solicitudes POST, invoca `service.process(dto)` y devuelve `ResponseEntity.ok().build()` si la operación termina normalmente.

La ruta es:

```http
POST /healthchecks/iis
Content-Type: application/json
```

El endpoint recibe datos de una ejecución externa. **No ejecuta PowerShell ni realiza por sí mismo una comprobación HTTP de la aplicación monitoreada.**

## 5. Seguridad de la integración

La configuración `SecurityConfig` protege `/healthchecks/iis` y sus subrutas mediante `hasRole("ADMIN")`. Por lo tanto, no es una API pública anónima. Además, Spring Security configura protección CSRF para las solicitudes según la cadena de filtros vigente.

Un script externo necesita cumplir el mecanismo de autenticación y los requisitos de seguridad aplicables. No debe afirmarse que basta con enviar un POST JSON sin sesión, credenciales o tratamiento de CSRF. La forma concreta de autenticación del cliente externo debe comprobarse en el entorno donde se lo ejecuta.

## 6. Procesamiento de los datos

### 6.1. DTO de entrada

`IisHealthCheckDTO` transporta información general de la aplicación y componente, identificador de ejecución, fechas y duración, resumen y lista de resultados técnicos. Los `ResultDTO` incluyen identificador externo, nombre, estado, código HTTP, tiempo de respuesta y error.

El contrato externo conserva la estructura utilizada por el procesamiento original basado en resultados de scripts.

### 6.2. Selección de umbrales

`HealthCheckService.process()` inicializa:

- Umbral fijo: **1000 ms**.
- Umbral dinámico: inicialmente igual al fijo.

Si existe al menos un resultado, busca la aplicación del primero por `externalId`. Cuando la encuentra y tiene `umbralRespuestaMs`, utiliza ese valor fijo y calcula el umbral dinámico con `executionResultService.calculateDynamicThreshold(application.getId())`. Si el dinámico es menor o igual a cero, vuelve al fijo.

El código utiliza la **primera aplicación encontrada para seleccionar los umbrales de evaluación del DTO completo**. Posteriormente busca cada aplicación individual al persistir los resultados. Esto es relevante si un JSON contiene resultados correspondientes a más de una aplicación.

### 6.3. Evaluación mediante Bridge

El servicio invoca:

```java
ExecutionStatus finalStatus = processor.calculateFinalStatus(
        dto,
        threshold,
        dynamicThreshold
);
```

`HealthCheckProcessor` es la interfaz inyectada; `DefaultHealthCheckProcessor` es la implementación concreta. Su prioridad es:

1. `ERROR`: existe un resultado `FAIL`.
2. `WARNING`: sin `FAIL`, algún tiempo supera el umbral fijo.
3. `DEGRADED`: sin estados de mayor prioridad, algún tiempo supera el dinámico.
4. `OK`: resultados válidos sin superación de umbrales.

Las entradas inválidas pueden generar `IllegalArgumentException`. Esta excepción no representa automáticamente una ejecución de negocio `ERROR`.

### 6.4. Persistencia de Execution

Una vez calculado el estado, `HealthCheckService` construye `Execution` mediante su builder, utilizando:

- `executionId`, `component`, inicio, fin y duración recibidos en el DTO.
- La aplicación identificada a partir del primer resultado, si existe.
- `status` calculado por el procesador.
- `total`, `okCount` y `failCount` provenientes del resumen recibido.

Se guarda mediante `executionService.save(execution)`.

### 6.5. Persistencia de ExecutionResult

Por cada `ResultDTO`, el servicio busca la aplicación por `externalId` y construye un `ExecutionResult` con nombre, estado técnico, código HTTP, tiempo de respuesta, error y referencias a `Execution` y `Application`. Después llama a `executionResultService.save(executionResult)`.

`process()` está anotado con `@Transactional`: las escrituras participan en la transacción de Spring, con las reglas de confirmación y reversión de su configuración efectiva.

## 7. Resultados y respuesta de la API

| Situación | Comportamiento respaldado por el código |
| --- | --- |
| Solicitud autorizada y procesada correctamente | El controlador devuelve HTTP 200 sin cuerpo. |
| Resultado técnico `FAIL` | El procesador devuelve estado de negocio `ERROR` si los datos son válidos. |
| Resultado técnico `OK` lento | Puede evaluarse como `WARNING` o `DEGRADED`. |
| DTO vacío o datos inválidos | El procesador puede lanzar `IllegalArgumentException`. |
| Cliente sin permisos | Spring Security impide el acceso según su configuración. |
| Error de persistencia | La ejecución no llega al retorno normal de HTTP 200. |

El HTTP 200 de la API indica que se completó el procesamiento, **no que todas las aplicaciones monitoreadas estén saludables**.

## 8. Comparación con los otros mecanismos

| Aspecto | Manual | Automático | Externo |
| --- | --- | --- | --- |
| Inicio | Usuario desde interfaz | Spring Scheduling | Cliente externo con JSON |
| Servicio coordinador | `ManualMonitoringService` | `ScheduledMonitorService` | `HealthCheckService` |
| Comprobación HTTP | Motor Java | Motor Java | Realizada fuera del backend |
| Evaluación | `HealthCheckProcessor` | `HealthCheckProcessor` | `HealthCheckProcessor` |
| Persistencia | `Execution` y `ExecutionResult` | `Execution` y `ExecutionResult` | `Execution` y `ExecutionResult` |
| Respuesta / actualización | Redirección web | Evento SSE por ciclo | HTTP 200 si se procesa correctamente |

Los tres flujos reutilizan el contrato de evaluación, aunque reciben los resultados por mecanismos diferentes.

## 9. Consideraciones para la defensa

- La integración externa se mantiene por compatibilidad con la evolución del proyecto, pero no es obligatoria para el monitoreo Java autónomo.
- La API REST recibe resultados, no ejecuta scripts.
- El procesamiento está desacoplado de la recepción HTTP gracias a `HealthCheckProcessor`.
- Los estados técnicos `OK`/`FAIL` no equivalen directamente a los estados de negocio `OK`/`WARNING`/`DEGRADED`/`ERROR`.
- El acceso a `/healthchecks/iis` exige rol ADMIN en la configuración revisada.
- No se documenta publicación SSE desde este método externo, ya que el código revisado no la realiza.

## 10. Archivos Java involucrados

- `src/main/java/com/dashboard/controller/api/IisHealthCheckController.java`
- `src/main/java/com/dashboard/security/SecurityConfig.java`
- `src/main/java/com/dashboard/service/HealthCheckService.java`
- `src/main/java/com/dashboard/service/ApplicationService.java`
- `src/main/java/com/dashboard/service/ExecutionService.java`
- `src/main/java/com/dashboard/service/ExecutionResultService.java`
- `src/main/java/com/dashboard/bridge/HealthCheckProcessor.java`
- `src/main/java/com/dashboard/bridge/DefaultHealthCheckProcessor.java`
- `src/main/java/com/dashboard/dto/IisHealthCheckDTO.java`
- `src/main/java/com/dashboard/dto/ResultDTO.java`

## 11. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [02 - Componentes](02_Componentes.md)
- [20 - Casos de uso](20_UML_CasosUso.md)
- [22 - Bridge](22_UML_Bridge.md)
- [23 - Secuencia manual](23_UML_SecuenciaManual.md)
- [24 - Secuencia automática](24_UML_SecuenciaAutomatica.md)
- [26 - Actividad de evaluación](26_UML_ActividadEvaluacion.md)

## 12. Conclusión

El flujo externo recibe resultados JSON por una API REST protegida, los evalúa mediante el contrato `HealthCheckProcessor` y registra tanto la ejecución consolidada como sus resultados técnicos. Este mecanismo conserva la integración desarrollada inicialmente con PowerShell, sin condicionar el funcionamiento del motor HTTP Java utilizado en el monitoreo manual y automático.
