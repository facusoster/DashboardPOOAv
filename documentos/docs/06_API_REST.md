# 06 · API REST

> [!info]
> **Proyecto:** Dashboard de Monitoreo de Aplicaciones  
> **Materia:** Programación Avanzada (Java + Spring Boot)  
> **Carrera:** Tecnicatura Superior en Análisis de Sistemas  
> **Institución:** Escuela Da Vinci  
> **Profesor:** Lautaro Chiappero  
> **Alumno:** Facundo Soster  
> **Año:** 2026  
> **Versión:** 0.1.0-SNAPSHOT  
> **Actualización:** 20/12/2026

## Introducción

Este documento describe las interfaces HTTP implementadas en el Dashboard de Monitoreo de Aplicaciones, desarrollado con Java 21 y Spring Boot 4.1.1.

La aplicación dispone de una API para recibir resultados externos de monitoreo, un endpoint técnico de estado y un canal de eventos Server-Sent Events (SSE) utilizado para actualizar el dashboard.

La API de recepción externa fue desarrollada inicialmente para integrar resultados de Health Checks ejecutados mediante scripts PowerShell sobre aplicaciones IIS.

Durante la evolución del proyecto se incorporó un motor HTTP autónomo en Java, con ejecución manual y automática. Este motor funciona mediante servicios internos y no requiere consumir la API REST de IIS.

Las interfaces HTTP están protegidas mediante Spring Security, con autenticación por formulario, autorización basada en roles y protección CSRF.

## 1. Arquitectura de la API

### 1.1. Componentes principales

| Componente | Responsabilidad |
|---|---|
| `IisHealthCheckController` | Recibir resultados externos en JSON |
| `StatusController` | Informar el estado técnico del servicio |
| `DashboardSseController` | Establecer conexiones SSE |
| `HealthCheckService` | Procesar y persistir resultados externos |
| `HealthCheckProcessor` | Definir el contrato de procesamiento |
| `DefaultHealthCheckProcessor` | Implementar el cálculo del estado final |
| `DashboardNotificationService` | Administrar conexiones y notificaciones SSE |
| `SecurityConfig` | Definir autenticación y autorización |

### 1.2. Flujo de recepción externa

```text
Script PowerShell / Cliente externo
                |
                v
POST /healthchecks/iis
                |
                v
IisHealthCheckController
                |
                v
HealthCheckService
                |
                +--> ApplicationService
                |
                +--> ExecutionResultService
                |
                +--> HealthCheckProcessor
                |
                +--> ExecutionService
                |
                +--> Persistencia JPA
```

El controlador delega el procesamiento al servicio de negocio. No realiza directamente operaciones de persistencia ni cálculos de umbrales.

### 1.3. Tecnologías

- Spring Web MVC.
- Controladores REST mediante `@RestController`.
- Jackson para deserialización JSON.
- Spring Security.
- Spring Data JPA y Hibernate.
- Server-Sent Events mediante `SseEmitter`.

## 2. Endpoints implementados

| Método | Endpoint | Función | Acceso |
|---|---|---|---|
| POST | `/healthchecks/iis` | Recibir resultados de monitoreo externo | ADMIN |
| GET | `/status` | Consultar estado técnico | ADMIN |
| GET | `/dashboard/events` | Suscribirse a eventos SSE | ADMIN, USER |

Estos son los endpoints de integración y notificación documentados aquí. La aplicación también dispone de controladores web para vistas Thymeleaf, formularios y operaciones administrativas.

Las rutas web no deben interpretarse automáticamente como una API REST pública.

## 3. POST /healthchecks/iis

### 3.1. Objetivo

Recibir un conjunto de resultados de monitoreo externo, procesarlos mediante reglas de negocio y persistir una ejecución con sus resultados individuales.

**Controlador:** `IisHealthCheckController`  
**Servicio:** `HealthCheckService`  
**Método:** POST  
**Formato de entrada:** JSON  
**Rol requerido:** ADMIN

### 3.2. Implementación

```java
@RestController
@RequestMapping("/healthchecks/iis")
public class IisHealthCheckController {

    private final HealthCheckService service;

    public IisHealthCheckController(HealthCheckService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> receive(
            @RequestBody IisHealthCheckDTO dto) {

        service.process(dto);
        return ResponseEntity.ok().build();
    }
}
```

El controlador devuelve `200 OK` sin cuerpo cuando `service.process(dto)` termina correctamente.

### 3.3. Estructura principal del JSON

El cuerpo de la solicitud se deserializa mediante `IisHealthCheckDTO`.

| Campo | Tipo Java | Descripción |
|---|---|---|
| `Application` | String | Identificación general de la aplicación |
| `Component` | String | Componente monitoreado |
| `ExecutionId` | String | Identificador de la ejecución |
| `Execution` | ExecutionDTO | Información temporal |
| `Summary` | SummaryDTO | Resumen de resultados |
| `Results` | List<ResultDTO> | Resultados individuales |

Los nombres se presentan con la capitalización declarada en los DTO Java.

### 3.4. Objeto Execution

| Campo | Tipo | Descripción |
|---|---|---|
| `StartTime` | String | Fecha y hora inicial |
| `EndTime` | String | Fecha y hora final |
| `DurationMs` | Integer | Duración en milisegundos |

El servicio convierte las fechas mediante `LocalDateTime.parse()`, reemplazando previamente los espacios por la letra `T`.

Por lo tanto, las fechas deben ser compatibles con el formato esperado por `LocalDateTime`.

### 3.5. Objeto Summary

| Campo | Tipo | Descripción |
|---|---|---|
| `Status` | String | Estado informado por el emisor |
| `Total` | Integer | Cantidad total |
| `OK` | Integer | Resultados satisfactorios |
| `FAIL` | Integer | Resultados fallidos |

El servicio utiliza `Total`, `OK` y `FAIL` para construir la entidad `Execution`.

El estado final persistido se calcula mediante `HealthCheckProcessor`, no se copia directamente de `Summary.Status`.

### 3.6. Objeto Result

| Campo | Tipo | Descripción |
|---|---|---|
| `Id` | String | Identificador externo |
| `Timestamp` | String | Fecha y hora del resultado |
| `Name` | String | Nombre de la aplicación |
| `Description` | String | Descripción |
| `Url` | String | URL original |
| `FinalUrl` | String | URL final |
| `RedirectCount` | Integer | Cantidad de redirecciones |
| `Criticality` | String | Criticidad informada |
| `Status` | String | Estado individual |
| `HttpStatus` | Integer | Código HTTP |
| `ExpectedStatus` | List<Integer> | Códigos HTTP esperados |
| `TimeoutSeconds` | Integer | Tiempo límite |
| `ResponseTimeMs` | Integer | Tiempo de respuesta |
| `Error` | String | Descripción del error |

No todos los campos del DTO se persisten directamente.

`HealthCheckService` utiliza principalmente `Id`, `Name`, `Status`, `HttpStatus`, `ResponseTimeMs` y `Error` para construir `ExecutionResult`.

### 3.7. Ejemplo de solicitud JSON

El siguiente ejemplo es ilustrativo y respeta la estructura de los DTO. No representa una captura de una ejecución real.

```json
{
  "Application": "Aplicacion Demo",
  "Component": "IIS",
  "ExecutionId": "demo-001",
  "Execution": {
    "StartTime": "2026-12-20T19:00:00",
    "EndTime": "2026-12-20T19:00:01",
    "DurationMs": 1000
  },
  "Summary": {
    "Status": "OK",
    "Total": 1,
    "OK": 1,
    "FAIL": 0
  },
  "Results": [
    {
      "Id": "app-demo-001",
      "Timestamp": "2026-12-20T19:00:00",
      "Name": "Aplicacion Demo",
      "Description": "Servicio de prueba",
      "Url": "https://example.com",
      "FinalUrl": "https://example.com",
      "RedirectCount": 0,
      "Criticality": "MEDIA",
      "Status": "OK",
      "HttpStatus": 200,
      "ExpectedStatus": [200],
      "TimeoutSeconds": 10,
      "ResponseTimeMs": 150,
      "Error": null
    }
  ]
}
```

Para procesar este ejemplo correctamente, el identificador `app-demo-001` debe corresponder a una aplicación existente en la base de datos.

Los valores de ejemplo no constituyen una especificación exhaustiva de los valores admitidos para criticidad o estado.

### 3.8. Procesamiento de negocio

`HealthCheckService.process()` utiliza `@Transactional`.

Secuencia principal:

1. Recibe `IisHealthCheckDTO`.
2. Consulta el primer resultado, si existe.
3. Busca la aplicación por `externalId`.
4. Establece un umbral fijo inicial de 1000 ms.
5. Si encuentra la aplicación y su umbral, utiliza el valor configurado.
6. Calcula el umbral dinámico mediante `ExecutionResultService`.
7. Si el umbral dinámico no es positivo, utiliza el fijo.
8. Invoca `HealthCheckProcessor.calculateFinalStatus()`.
9. Construye y guarda una entidad `Execution`.
10. Recorre los resultados recibidos.
11. Busca la aplicación correspondiente a cada resultado.
12. Construye y guarda las entidades `ExecutionResult`.

La operación utiliza una transacción para coordinar la persistencia.

### 3.9. Asociación con aplicaciones existentes

El servicio utiliza:

```java
applicationService.findByExternalId(result.getId())
```

La entidad `ExecutionResult` requiere una referencia a `Application` no nula según su mapeo JPA.

Por ello, el cliente debe utilizar identificadores externos correspondientes a aplicaciones registradas.

El servicio mostrado no crea automáticamente una aplicación cuando recibe un identificador desconocido.

Tampoco implementa en ese método una respuesta específica para dicho caso.

### 3.10. Respuesta exitosa

```http
HTTP/1.1 200 OK
```

La respuesta no contiene cuerpo.

El controlador no devuelve el identificador persistido ni el estado final calculado.

## 4. GET /status

### 4.1. Objetivo

Permitir consultar una respuesta técnica sencilla del servicio.

**Controlador:** `StatusController`  
**Método:** GET  
**Rol requerido:** ADMIN

### 4.2. Implementación

```java
@RestController
public class StatusController {

    @GetMapping("/status")
    public String status() {
        return "API OK - Dashboard Running";
    }
}
```

### 4.3. Respuesta

```text
API OK - Dashboard Running
```

El método devuelve una cadena de texto.

Este endpoint confirma que el controlador responde, pero no ejecuta verificaciones específicas de PostgreSQL, H2, servicios externos o disponibilidad de aplicaciones.

No debe interpretarse como un diagnóstico integral de todos los componentes.

## 5. GET /dashboard/events

### 5.1. Objetivo

Permitir que los navegadores reciban notificaciones de actualización del dashboard mediante Server-Sent Events.

**Controlador:** `DashboardSseController`  
**Servicio:** `DashboardNotificationService`  
**Método:** GET  
**Formato:** `text/event-stream`  
**Roles:** ADMIN y USER

### 5.2. Implementación del endpoint

```java
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardSseController {

    private final DashboardNotificationService notificationService;

    @GetMapping(
            value = "/events",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter subscribe() {
        return notificationService.subscribe();
    }
}
```

El endpoint devuelve un `SseEmitter` y mantiene abierta la conexión para enviar eventos.

### 5.3. Administración de conexiones

El servicio utiliza:

```java
private final List<SseEmitter> emitters =
        new CopyOnWriteArrayList<>();
```

Esta colección permite administrar múltiples conexiones concurrentes.

Las conexiones se eliminan cuando:

- Finalizan normalmente.
- Superan el tiempo máximo.
- Se produce un error de conexión.
- Falla el envío de una notificación.

### 5.4. Tiempo máximo de conexión

```java
private static final long SSE_TIMEOUT = 1800000L;
```

El tiempo configurado equivale a 30 minutos.

El cliente puede reconectarse cuando la conexión se interrumpe o expira.

### 5.5. Evento inicial

Al establecer la suscripción, el servidor envía:

```text
event: connected
data: Dashboard SSE conectado
retry: 5000
```

El valor `retry` indica al cliente SSE un intervalo de reconexión de 5000 milisegundos.

### 5.6. Evento de finalización del monitoreo

El servicio escucha eventos de Spring mediante `@EventListener`.

Solamente procesa el evento cuyo contenido coincide con:

```java
ScheduledMonitorService.CYCLE_COMPLETED_EVENT
```

Cuando finaliza un ciclo automático, el servicio notifica a los navegadores conectados.

Evento emitido:

```text
event: monitoring-cycle-completed
data: 2026-12-20T19:05:00
```

La fecha y hora del ejemplo son ilustrativas. El valor real se genera mediante `LocalDateTime.now().toString()`.

### 5.7. Flujo de actualización

```text
ScheduledMonitorService
          |
          v
Finalización del ciclo
          |
          v
Evento de Spring
          |
          v
DashboardNotificationService
          |
          v
SseEmitter
          |
          v
Navegadores conectados
          |
          v
Actualización del dashboard
```

El canal SSE comunica que existe información actualizada.

No transmite automáticamente todas las métricas del dashboard dentro del evento.

La actualización visual depende de la lógica JavaScript implementada en el navegador.

### 5.8. Comportamiento sin clientes conectados

Si no existen navegadores suscriptos, el ciclo automático igualmente finaliza.

La ausencia de conexiones SSE no impide el procesamiento ni la persistencia del monitoreo.

## 6. Autenticación y autorización

### 6.1. Mecanismo utilizado

La aplicación utiliza Spring Security con autenticación por formulario.

Página de login:

```text
/login
```

Después de una autenticación satisfactoria se redirige al dashboard principal:

```text
/
```

Los usuarios se identifican mediante los roles:

- ADMIN.
- USER.

### 6.2. Permisos de los endpoints

| Endpoint | ADMIN | USER | Anónimo |
|---|---|---|---|
| POST /healthchecks/iis | Permitido con CSRF válido | Denegado | No autorizado |
| GET /status | Permitido | Denegado | No autorizado |
| GET /dashboard/events | Permitido | Permitido | No autorizado |

El resultado HTTP exacto para solicitudes rechazadas puede variar según el estado de autenticación y las reglas de Spring Security.

### 6.3. Protección CSRF

La configuración no desactiva CSRF.

Por lo tanto, las solicitudes POST requieren cumplir la protección CSRF de Spring Security.

Esto afecta especialmente a los clientes externos que intenten enviar resultados a `POST /healthchecks/iis`.

Una sesión ADMIN por sí sola no garantiza que el POST sea aceptado si falta un token CSRF válido.

### 6.4. Integración externa y restricciones

La API de IIS utiliza el mismo mecanismo de seguridad basado en sesión que el resto de la aplicación.

No se implementó en los controladores compartidos un mecanismo independiente de autenticación mediante API Key, JWT o credenciales de servicio.

Para utilizar esta integración desde Postman o PowerShell se debe contemplar la autenticación y el token CSRF correspondiente.

No se recomienda desactivar CSRF globalmente solamente para facilitar pruebas.

## 7. Validación y manejo de errores

### 7.1. Deserialización

Spring MVC recibe el JSON mediante:

```java
@RequestBody IisHealthCheckDTO dto
```

El DTO mostrado no incorpora anotaciones de validación Bean Validation sobre sus campos.

Tampoco se utiliza `@Valid` en el parámetro del controlador.

Por ello, no debe afirmarse que todos los campos son validados automáticamente antes de ejecutar el servicio.

### 7.2. Errores posibles

| Situación | Comportamiento relevante |
|---|---|
| JSON mal formado | Spring puede rechazar la deserialización |
| Usuario no autenticado | Se aplica la seguridad de acceso |
| Usuario sin rol ADMIN | Acceso denegado |
| POST sin CSRF válido | Solicitud rechazada por protección CSRF |
| Fecha incompatible | Puede fallar la conversión a LocalDateTime |
| Aplicación inexistente | Puede producir un error al persistir el resultado |
| Error de base de datos | La transacción puede revertirse |

El controlador no define respuestas personalizadas para cada uno de estos casos.

No se documenta un contrato uniforme de errores JSON porque no está implementado en el código compartido.

### 7.3. Transacciones

`HealthCheckService.process()` está anotado con `@Transactional`.

Esto permite coordinar el registro de `Execution` y `ExecutionResult` dentro de una operación transaccional.

Ante excepciones que provoquen rollback, la operación no debe considerarse completada.

### 7.4. Códigos HTTP

| Código | Interpretación |
|---|---|
| 200 | Procesamiento exitoso del POST o respuesta satisfactoria del GET |
| 400 | Posible rechazo de solicitudes mal formadas |
| 403 | Acceso denegado o rechazo CSRF |
| 500 | Posible error interno no controlado |

Los códigos 400, 403 y 500 se describen como comportamientos posibles de la infraestructura y configuración, no como respuestas personalizadas implementadas por `IisHealthCheckController`.

## 8. Ejemplos de consumo

### 8.1. Consultar estado desde navegador

Un usuario ADMIN autenticado puede acceder a:

```text
http://localhost:8080/status
```

Respuesta esperada:

```text
API OK - Dashboard Running
```

### 8.2. Consultar estado mediante curl

Ejemplo de estructura:

```bash
curl -i http://localhost:8080/status
```

Si no existe una sesión autenticada, Spring Security aplicará su mecanismo de acceso.

El comando no equivale a una prueba autenticada del endpoint.

### 8.3. Enviar resultados desde Postman

Configuración general:

- Método: POST.
- URL: `http://localhost:8080/healthchecks/iis`.
- Body: raw JSON.
- Content-Type: `application/json`.
- Autenticación: sesión válida de ADMIN.
- CSRF: token válido asociado a la sesión.

El cuerpo puede seguir la estructura documentada en la sección 3.7.

No se documenta un procedimiento automático de obtención de sesión y CSRF porque no se verificó un flujo específico para Postman.

### 8.4. Suscripción SSE

Un navegador autenticado puede establecer una conexión mediante JavaScript:

```javascript
const source = new EventSource("/dashboard/events");

source.addEventListener("connected", event => {
    console.log(event.data);
});

source.addEventListener("monitoring-cycle-completed", event => {
    console.log(event.data);
});
```

Este fragmento es un ejemplo de consumo del contrato SSE, no una reproducción del archivo JavaScript real del proyecto.

## 9. Relación con el monitoreo interno

El monitoreo autónomo utiliza componentes distintos de la API de recepción externa.

| Componente | Función |
|---|---|
| `HealthCheckEngineService` | Ejecutar verificaciones HTTP |
| `ManualMonitoringService` | Coordinar monitoreo manual |
| `ScheduledMonitorService` | Coordinar monitoreo automático |
| `HealthCheckService` | Procesar resultados externos IIS |
| `HealthCheckProcessor` | Definir el procesamiento de resultados externos |
| `DashboardNotificationService` | Publicar notificaciones SSE |

El motor HTTP Java no necesita enviar un POST a `/healthchecks/iis` para ejecutar monitoreos manuales o automáticos.

Los mecanismos comparten el dominio y la persistencia, pero tienen responsabilidades diferenciadas.

## 10. Alcance y limitaciones

### Implementado

- Recepción de resultados externos mediante JSON.
- Procesamiento de resultados mediante servicios.
- Persistencia de ejecuciones y resultados.
- Endpoint técnico de estado.
- Canal SSE para notificaciones.
- Autenticación y autorización mediante Spring Security.
- Protección CSRF.
- Monitoreo Java autónomo mediante servicios internos.

### No implementado como parte de esta API

- API pública versionada.
- Autenticación mediante API Key.
- Autenticación JWT.
- Documentación OpenAPI/Swagger generada automáticamente.
- Contrato uniforme de errores JSON.
- Endpoints REST públicos para administrar todas las entidades.
- API de monitoreo distribuido.
- Notificaciones push externas o SMTP.

Estas posibilidades no forman parte del alcance actual del examen final.

## 11. Conclusiones

La API HTTP del Dashboard de Monitoreo permite integrar resultados externos, consultar el estado técnico de la aplicación y comunicar eventos de actualización a los navegadores.

La recepción externa utiliza DTO, controladores REST, servicios transaccionales y persistencia JPA.

El canal SSE permite notificar la finalización de ciclos automáticos sin realizar consultas periódicas desde el navegador.

Spring Security protege los endpoints mediante autenticación, autorización por roles y CSRF.

La arquitectura distingue claramente la integración externa del monitoreo autónomo Java, evitando que ambos mecanismos queden acoplados innecesariamente.

## 12. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Controladores, servicios y flujos.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y DTO.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Persistencia y resultados históricos.
- [[05_CasosUsos]] - Integración externa y actualización del dashboard.
- [[Proyecto Spring Boot/docs/07_UML]] - Diagramas de clases y secuencia.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Procesamiento, servicios y reglas de negocio.
- [[Proyecto Laravel/docs/09_ManualInstalacion]] - Ejecución en Ubuntu y Windows.
