# 22. UML - Bridge y desacoplamiento del procesamiento de Health Checks

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Lenguaje y framework:** Java 21 / Spring Boot 4.1.1  
**Tema central:** patrón Bridge, contrato `HealthCheckProcessor` y alcance de su implementación.

## 1. Objetivo

Explicar y defender la separación entre el servicio que coordina el procesamiento de una ejecución y el componente que calcula su estado final. Se muestra el patrón Bridge clásico como referencia y, por separado, la estructura realmente implementada en el proyecto. El propósito es justificar las decisiones de diseño sin atribuir al código jerarquías o funcionalidades inexistentes.

## 2. Problema de diseño

El Dashboard recibe resultados técnicos de Health Checks y necesita transformarlos en un estado de negocio (`OK`, `DEGRADED`, `WARNING` o `ERROR`). Si el servicio encargado de recibir y guardar ejecuciones implementara directamente todas las reglas de evaluación, quedaría más acoplado a ellas.

La solución existente introduce `HealthCheckProcessor` como contrato de evaluación. `HealthCheckService` depende de ese contrato, mientras que `DefaultHealthCheckProcessor` contiene las reglas concretas. Esto separa coordinación y evaluación, y permite sustituir la implementación mediante inyección de dependencias.

## 3. UML de la implementación real

```mermaid
classDiagram
    direction TB
    class HealthCheckProcessor {
        <<interface>>
        +calculateFinalStatus(dto: IisHealthCheckDTO, threshold: Integer, dynamicThreshold: Double) ExecutionStatus
    }
    class DefaultHealthCheckProcessor {
        <<Component>>
        +calculateFinalStatus(dto: IisHealthCheckDTO, threshold: Integer, dynamicThreshold: Double) ExecutionStatus
    }
    class HealthCheckService {
        <<Service>>
        -processor: HealthCheckProcessor
        -executionService: ExecutionService
        -executionResultService: ExecutionResultService
        -applicationService: ApplicationService
        +process(dto: IisHealthCheckDTO) void
    }
    class IisHealthCheckDTO {
        <<DTO>>
    }
    class ExecutionStatus {
        <<enumeration>>
        OK
        DEGRADED
        WARNING
        ERROR
    }
    DefaultHealthCheckProcessor ..|> HealthCheckProcessor : implementa
    HealthCheckService --> HealthCheckProcessor : inyecta y delega
    HealthCheckService ..> IisHealthCheckDTO : recibe
    HealthCheckProcessor ..> IisHealthCheckDTO : evalua
    HealthCheckProcessor ..> ExecutionStatus : devuelve
```

**Correspondencia con el código:**

- `HealthCheckProcessor` es una interfaz en `com.dashboard.bridge` y declara `calculateFinalStatus(IisHealthCheckDTO, Integer, Double): ExecutionStatus`.
- `DefaultHealthCheckProcessor` implementa el contrato, tiene `@Component` y contiene las validaciones y reglas de prioridad.
- `HealthCheckService` declara `private final HealthCheckProcessor processor` y usa `@RequiredArgsConstructor`, lo que permite a Spring inyectar la implementación por constructor.
- El servicio invoca `processor.calculateFinalStatus(...)` antes de construir y persistir `Execution` y sus `ExecutionResult`.

## 4. Bridge clásico como referencia teórica

```mermaid
classDiagram
    direction TB
    class Abstraction {
        <<abstract>>
        -implementor: Implementor
        +operation()
    }
    class RefinedAbstraction {
        +operation()
    }
    class Implementor {
        <<interface>>
        +operationImpl()
    }
    class ConcreteImplementorA {
        +operationImpl()
    }
    class ConcreteImplementorB {
        +operationImpl()
    }
    Abstraction <|-- RefinedAbstraction
    Abstraction o--> Implementor : delega
    Implementor <|.. ConcreteImplementorA
    Implementor <|.. ConcreteImplementorB
```

Este segundo diagrama es **teórico**, no representa clases existentes en el proyecto. El Bridge GoF busca separar una jerarquía de abstracciones de otra jerarquía de implementaciones para que ambas puedan variar independientemente.

| Elemento del patrón | Correspondencia actual | Estado |
| --- | --- | --- |
| Contrato de implementación (`Implementor`) | `HealthCheckProcessor` | Implementado |
| Implementación concreta (`ConcreteImplementor`) | `DefaultHealthCheckProcessor` | Implementada |
| Objeto que delega al contrato | `HealthCheckService` | Implementado como consumidor; no demuestra una jerarquía `Abstraction` de Bridge |
| Jerarquía de abstracciones refinadas | No identificada en las clases aportadas | No demostrada |
| Varias implementaciones intercambiables | Solo se mostró `DefaultHealthCheckProcessor` | Posibilidad de extensión, no funcionalidad demostrada |

**Conclusión técnica:** el código aplica desacoplamiento por interfaz, composición/inyección y delegación, principios compatibles con Bridge. No corresponde afirmar que implementa el Bridge GoF completo con dos jerarquías independientes. Esta precisión fortalece la defensa porque distingue intención arquitectónica de implementación efectiva.

## 5. Secuencia real del procesamiento externo

```mermaid
sequenceDiagram
    autonumber
    participant Cliente as Origen del DTO
    participant Servicio as HealthCheckService
    participant Apps as ApplicationService
    participant Historico as ExecutionResultService
    participant Procesador as HealthCheckProcessor
    participant Ejecuciones as ExecutionService

    Cliente->>Servicio: process(dto)
    opt Hay resultados en el DTO
        Servicio->>Apps: findByExternalId(primer resultado)
        Apps-->>Servicio: Application o null
        opt Aplicacion encontrada con umbral configurado
            Servicio->>Historico: calculateDynamicThreshold(application.id)
            Historico-->>Servicio: Umbral dinamico
            Note over Servicio: Si el dinamico no es positivo, usar el fijo
        end
    end
    Note over Servicio: Umbral fijo por defecto 1000 ms
    Servicio->>Procesador: calculateFinalStatus(dto, fijo, dinamico)
    Note over Procesador: Spring inyecta DefaultHealthCheckProcessor
    Procesador-->>Servicio: ExecutionStatus
    Servicio->>Ejecuciones: save(Execution)
    Ejecuciones-->>Servicio: Execution guardada
    loop Por cada ResultDTO
        Servicio->>Apps: findByExternalId(result.id)
        Apps-->>Servicio: Application o null
        Servicio->>Historico: save(ExecutionResult)
    end
    Servicio-->>Cliente: Fin de process(dto)
```

El diagrama representa el método `HealthCheckService.process(IisHealthCheckDTO)` y el camino normal de procesamiento. La llamada a `HealthCheckProcessor` se resuelve en tiempo de ejecución mediante `DefaultHealthCheckProcessor`, inyectado por Spring; **no existe una llamada adicional de la interfaz hacia la clase concreta**. Si la validación o la persistencia falla, la ejecución no llega al retorno normal.

## 6. Reglas reales de `DefaultHealthCheckProcessor`

### 6.1. Validaciones

Antes de evaluar, el procesador exige:

- DTO no nulo, lista de resultados existente y no vacía.
- Umbral fijo no nulo y mayor que cero.
- Umbral dinámico no nulo, finito y mayor que cero.
- Cada resultado no nulo, con estado no nulo y tiempo de respuesta no nulo y no negativo.
- Estado técnico reconocido: `OK` o `FAIL`, sin distinción de mayúsculas/minúsculas.

Las entradas inválidas provocan `IllegalArgumentException`. **No son transformadas automáticamente en `ExecutionStatus.ERROR`** por este método.

### 6.2. Prioridad de evaluación

```mermaid
flowchart TD
    IN([Inicio: DTO y umbrales]) --> VALID{Parametros y resultados validos?}
    VALID -- No --> EX["Lanzar IllegalArgumentException"]
    VALID -- Si --> LOOP["Recorrer ResultDTO"]
    LOOP --> FAIL{Hay resultado FAIL?}
    FAIL -- Si --> ERR([ERROR])
    FAIL -- No --> FIX{Algun tiempo supera umbral fijo?}
    FIX -- Si --> WARN([WARNING])
    FIX -- No --> DYN{Algun tiempo supera umbral dinamico?}
    DYN -- Si --> DEG([DEGRADED])
    DYN -- No --> OK([OK])
```

El flujo resume la prioridad global; el código recorre resultados, retorna `ERROR` al encontrar un `FAIL` y acumula banderas de `WARNING` y `DEGRADED` para resolverlas al final.

| Prioridad | Estado | Regla |
| --- | --- | --- |
| 1 | `ERROR` | Algún resultado técnico tiene estado `FAIL`. |
| 2 | `WARNING` | Sin `FAIL`, algún tiempo de respuesta es estrictamente mayor que el umbral fijo. |
| 3 | `DEGRADED` | Sin `FAIL` ni `WARNING`, algún tiempo supera estrictamente el umbral dinámico. |
| 4 | `OK` | Resultados `OK` sin superación de umbrales. |

Las comparaciones utilizan `>` y no `>=`. Si un resultado `FAIL` aparece antes que otro resultado inválido, el retorno temprano puede impedir validar los elementos posteriores. Es una característica del orden real del código, no una regla general de validación exhaustiva.

### 6.3. Ejemplos para explicar en el examen

Suponiendo umbral fijo de **1000 ms** y dinámico de **700 ms**, con entradas válidas:

| Resultado técnico | Tiempo | Estado final |
| --- | ---: | --- |
| `OK` | 450 ms | `OK` |
| `OK` | 850 ms | `DEGRADED` |
| `OK` | 1200 ms | `WARNING` |
| `FAIL` | 100 ms | `ERROR` |

Con varios resultados, se aplica la prioridad global: `ERROR > WARNING > DEGRADED > OK`.

## 7. Relación con el motor HTTP Java

`HealthCheckEngineService` es otro servicio con una responsabilidad distinta:

- Construye y envía solicitudes GET con `java.net.http.HttpClient`.
- Mide la duración de la solicitud y devuelve `HealthCheckResultDTO`.
- Clasifica `HTTP 200` como `OK` y otros códigos HTTP como `FAIL`.
- Ante timeout, conexión rechazada, host desconocido, URL inválida u otras excepciones, genera un resultado `FAIL` con mensaje de error.

**No inyecta ni llama a `HealthCheckProcessor` en el código compartido.** Además, su retorno es `HealthCheckResultDTO`, mientras que el procesador recibe `IisHealthCheckDTO`. No se debe dibujar una llamada directa entre ambos ni afirmar que todo monitoreo manual/automático pasa por Bridge sin revisar los servicios que los coordinan.

## 8. Ventajas y límites de la solución

**Ventajas implementadas**

- `HealthCheckService` depende de un contrato y no de `DefaultHealthCheckProcessor`.
- Las reglas de clasificación están concentradas en una clase concreta.
- Spring resuelve la dependencia mediante inyección por constructor.
- La implementación puede reemplazarse o simularse en pruebas del consumidor, respetando el contrato.

**Límites comprobables**

- Hay una sola implementación concreta mostrada.
- No se observa una jerarquía independiente de abstracciones refinadas.
- No hay evidencia en estos cuatro archivos de selección dinámica de procesadores por tecnología.
- El motor HTTP Java no está conectado directamente al contrato del procesador en el código aportado.

## 9. Bridge frente a Strategy

Ambos patrones pueden usar interfaces, composición y delegación. La diferencia está en su intención:

- **Bridge:** desacopla dos dimensiones de diseño para que sus jerarquías evolucionen independientemente.
- **Strategy:** encapsula algoritmos alternativos detrás de un contrato intercambiable.

Con una única interfaz de evaluación y una implementación concreta, la estructura actual puede parecerse a la base de Strategy o a una aplicación del principio de inversión de dependencias. **No alcanza para demostrar por sí sola un Bridge GoF completo.** En la defensa conviene explicar qué parte del diseño se logró y cuál sería una evolución futura.

## 10. Guía para la defensa oral

**¿Dónde está el desacoplamiento?**  
En `HealthCheckService`, que declara `private final HealthCheckProcessor processor` e invoca el contrato sin crear directamente `DefaultHealthCheckProcessor`.

**¿Qué clase implementa la evaluación?**  
`DefaultHealthCheckProcessor`, anotada con `@Component`, implementa `calculateFinalStatus` y devuelve `ExecutionStatus`.

**¿Qué ventaja aporta?**  
Separar coordinación y persistencia de la regla concreta de evaluación; facilita reemplazos y pruebas sin cambiar el tipo de dependencia del servicio.

**¿Es un Bridge GoF completo?**  
No está demostrado como tal. Se implementó la separación mediante interfaz y delegación, pero no las dos jerarquías independientes del patrón clásico.

**¿Por qué no llamar simplemente Strategy a esto?**  
Porque el nombre del patrón depende de la intención y la estructura completa, no solo de una interfaz. El diseño actual ofrece una estrategia de evaluación sustituible y principios compatibles con Bridge, pero no prueba ambas jerarquías.

**¿Cómo se obtiene `WARNING`?**  
Cuando, sin un `FAIL`, algún tiempo supera el umbral fijo. `WARNING` tiene prioridad sobre `DEGRADED`.

**¿Qué ocurre si el DTO está vacío o el umbral es inválido?**  
Se lanza `IllegalArgumentException`; no se devuelve automáticamente `ERROR`.

**¿El motor HTTP usa directamente Bridge?**  
No en el código mostrado. `HealthCheckEngineService` genera `HealthCheckResultDTO` y no depende de `HealthCheckProcessor`.

### Explicación breve sugerida

> Separé la coordinación del monitoreo de la lógica que determina el estado final. `HealthCheckService` depende de `HealthCheckProcessor`, y `DefaultHealthCheckProcessor` implementa la evaluación con reglas de umbrales y prioridades. Spring inyecta la implementación. Es un desacoplamiento real inspirado en Bridge, aunque la implementación actual no contiene las dos jerarquías independientes del patrón GoF completo. Prefiero mostrar exactamente lo que hace el código y explicar cómo podría extenderse.

## 11. Archivos Java involucrados

- `src/main/java/com/dashboard/bridge/HealthCheckProcessor.java`
- `src/main/java/com/dashboard/bridge/DefaultHealthCheckProcessor.java`
- `src/main/java/com/dashboard/service/HealthCheckService.java`
- `src/main/java/com/dashboard/service/HealthCheckEngineService.java`

## 12. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [02 - Componentes del sistema](02_Componentes.md)
- [20 - Casos de uso](20_UML_CasosUso.md)
- [21 - Clases de dominio](21_UML_ClasesDominio.md)
- [23 - Secuencia manual](23_UML_SecuenciaManual.md)
- [24 - Secuencia automática](24_UML_SecuenciaAutomatica.md)
- [25 - Secuencia externa](25_UML_SecuenciaExterna.md)
- [26 - Actividad de evaluación](26_UML_ActividadEvaluacion.md)

## 13. Conclusión

La implementación presentada cumple una separación concreta de responsabilidades mediante `HealthCheckProcessor`, `DefaultHealthCheckProcessor` y la inyección del contrato en `HealthCheckService`. La documentación distingue este resultado verificable de la arquitectura Bridge completa. Esa distinción permite defender el proyecto con precisión técnica, explicar el valor del desacoplamiento y reconocer sus posibilidades de extensión sin atribuirle funcionalidades no implementadas.
