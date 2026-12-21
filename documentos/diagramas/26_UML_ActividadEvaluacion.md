# 26. UML - Actividad de Evaluación de Health Checks

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1  
**Tipo de diagrama:** Actividad UML representada con Mermaid `flowchart`

## 1. Objetivo

Explicar cómo un resultado técnico de monitoreo se transforma en un estado de negocio mediante `HealthCheckProcessor` y su implementación `DefaultHealthCheckProcessor`. El diagrama documenta las validaciones, la evaluación de los umbrales fijo y dinámico, y la prioridad de estados aplicada en el código Java. Es una vista del algoritmo de evaluación, no de la recepción HTTP ni de la persistencia.

## 2. Diagrama de actividad

```mermaid
flowchart TD
    START([Inicio: calculateFinalStatus]) --> INPUT{DTO y lista de resultados válidos y no vacíos?}
    INPUT -- No --> EX([Lanzar IllegalArgumentException])
    INPUT -- Sí --> TH{Umbral fijo positivo y dinámico positivo y finito?}
    TH -- No --> EX
    TH -- Sí --> INIT[Inicializar warningDetected=false y degradedDetected=false]
    INIT --> NEXT{Quedan resultados por recorrer?}
    NEXT -- Sí --> VALID{Resultado, estado y tiempo válidos?}
    VALID -- No --> EX
    VALID -- Sí --> FAIL{Estado FAIL?}
    FAIL -- Sí --> ERROR([Devolver ERROR])
    FAIL -- No --> KNOWN{Estado OK?}
    KNOWN -- No --> EX
    KNOWN -- Sí --> FIX{Tiempo mayor que umbral fijo?}
    FIX -- Sí --> SETWARN[Marcar warningDetected=true]
    FIX -- No --> DYN{Tiempo mayor que umbral dinámico?}
    SETWARN --> DYN
    DYN -- Sí --> SETDEG[Marcar degradedDetected=true]
    DYN -- No --> NEXT
    SETDEG --> NEXT
    NEXT -- No --> HASWARN{warningDetected?}
    HASWARN -- Sí --> WARNING([Devolver WARNING])
    HASWARN -- No --> HASDEG{degradedDetected?}
    HASDEG -- Sí --> DEGRADED([Devolver DEGRADED])
    HASDEG -- No --> OK([Devolver OK])
```

El diagrama reproduce el orden del método Java: validaciones iniciales, recorrido de `ResultDTO`, retorno inmediato ante `FAIL`, acumulación de banderas y selección del estado final.

## 3. Componentes involucrados

| Componente | Responsabilidad |
| --- | --- |
| `HealthCheckProcessor` | Define el contrato `calculateFinalStatus(IisHealthCheckDTO, Integer, Double)`. |
| `DefaultHealthCheckProcessor` | Implementa las validaciones y la clasificación final. |
| `IisHealthCheckDTO` | Transporta la lista de resultados técnicos que se evalúa. |
| `ResultDTO` | Aporta el estado técnico y el tiempo de respuesta de cada verificación. |
| `ExecutionStatus` | Representa los estados de negocio `OK`, `WARNING`, `DEGRADED` y `ERROR`. |

## 4. Validaciones iniciales

El procesador comprueba que:

1. El DTO exista y su lista de resultados no sea nula ni vacía.
2. El umbral fijo (`threshold`) no sea nulo y sea mayor que cero.
3. El umbral dinámico (`dynamicThreshold`) no sea nulo, sea finito y sea mayor que cero.
4. Cada resultado sea distinto de `null`, tenga estado y tiempo de respuesta definidos, y el tiempo no sea negativo.
5. Cada estado técnico sea `OK` o `FAIL`, sin importar mayúsculas o minúsculas.

Ante datos inválidos se lanza `IllegalArgumentException`. **Una excepción de validación no equivale a devolver `ExecutionStatus.ERROR`.**

## 5. Evaluación de resultados y prioridades

La implementación inicializa dos indicadores booleanos: `warningDetected` y `degradedDetected`.

Por cada resultado:

- Si su estado es `FAIL`, retorna inmediatamente `ERROR`.
- Si es `OK` y el tiempo supera el umbral fijo, marca `warningDetected`.
- Si es `OK` y el tiempo supera el umbral dinámico, marca `degradedDetected`.
- Continúa con los siguientes resultados, salvo que encuentre un `FAIL` o datos inválidos.

Al terminar el recorrido, selecciona el estado final con la siguiente prioridad:

| Prioridad | Estado de negocio | Condición |
| --- | --- | --- |
| 1 | `ERROR` | Al menos un resultado técnico `FAIL`. |
| 2 | `WARNING` | Sin `FAIL`, algún tiempo supera el umbral fijo. |
| 3 | `DEGRADED` | Sin `FAIL` ni `WARNING`, algún tiempo supera el umbral dinámico. |
| 4 | `OK` | Todos los resultados son `OK` y ninguno supera los umbrales. |

**Importante:** las comparaciones usan `>` y no `>=`. Un tiempo exactamente igual al umbral no lo supera.

## 6. Ejemplos de evaluación

Con un umbral fijo de **1000 ms** y uno dinámico de **700 ms**, estos ejemplos ilustran el algoritmo:

| Estado técnico | Tiempo de respuesta | Estado de negocio |
| --- | ---: | --- |
| `OK` | 450 ms | `OK` |
| `OK` | 700 ms | `OK` |
| `OK` | 850 ms | `DEGRADED` |
| `OK` | 1200 ms | `WARNING` |
| `FAIL` | 100 ms | `ERROR` |

Cuando el DTO contiene varios resultados, las condiciones se combinan respetando la prioridad global. Por ejemplo, si uno supera el umbral fijo y otro supera el dinámico, el estado será `WARNING`, salvo que exista algún `FAIL`, en cuyo caso será `ERROR`.

## 7. Relación con los tres mecanismos de monitoreo

| Flujo | Obtención de resultados | Evaluación |
| --- | --- | --- |
| Manual | `ManualMonitoringService` usa `HealthCheckEngineService` y adapta el DTO. | Invoca `HealthCheckProcessor`. |
| Automático | `ScheduledMonitorService` usa el motor HTTP Java y adapta el DTO. | Invoca `HealthCheckProcessor`. |
| Externo | `HealthCheckService` recibe un `IisHealthCheckDTO` desde la API REST. | Invoca `HealthCheckProcessor`. |

Los tres mecanismos reutilizan la misma interfaz de evaluación. El cálculo del umbral dinámico y su valor de respaldo se realizan en los servicios coordinadores **antes** de llamar al procesador; `DefaultHealthCheckProcessor` recibe ambos umbrales como argumentos.

## 8. Alcance y consideraciones

- El diagrama representa el algoritmo implementado en `DefaultHealthCheckProcessor`, no un proceso de persistencia.
- `ERROR` expresa una falla técnica reportada como `FAIL`; una excepción por entrada inválida es una situación diferente.
- `WARNING` tiene prioridad sobre `DEGRADED` incluso si ambas condiciones se detectan durante el recorrido.
- El retorno inmediato por `FAIL` implica que no necesariamente se validan los resultados posteriores a ese elemento.
- El procesador no realiza solicitudes HTTP, no calcula el historial ni guarda entidades JPA.
- La evaluación corresponde a la separación por interfaz documentada en el UML de Bridge; no implica que exista una implementación completa de todas las jerarquías del patrón GoF.

## 9. Archivos Java involucrados

- `src/main/java/com/dashboard/bridge/HealthCheckProcessor.java`
- `src/main/java/com/dashboard/bridge/DefaultHealthCheckProcessor.java`
- `src/main/java/com/dashboard/dto/IisHealthCheckDTO.java`
- `src/main/java/com/dashboard/dto/ResultDTO.java`
- `src/main/java/com/dashboard/model/ExecutionStatus.java`
- `src/main/java/com/dashboard/service/ManualMonitoringService.java`
- `src/main/java/com/dashboard/service/ScheduledMonitorService.java`
- `src/main/java/com/dashboard/service/HealthCheckService.java`

## 10. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [11 - Modelo de dominio](11_ModeloDominio.md)
- [20 - Casos de uso](20_UML_CasosUso.md)
- [22 - UML Bridge](22_UML_Bridge.md)
- [23 - Secuencia manual](23_UML_SecuenciaManual.md)
- [24 - Secuencia automática](24_UML_SecuenciaAutomatica.md)
- [25 - Secuencia externa](25_UML_SecuenciaExterna.md)

## 11. Conclusión

La evaluación transforma resultados técnicos `OK`/`FAIL` en estados de negocio mediante validaciones, umbrales y prioridades explícitas. Su encapsulamiento en `DefaultHealthCheckProcessor` permite que los flujos manual, automático y externo utilicen el mismo contrato sin duplicar las reglas de clasificación.
