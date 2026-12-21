# 21. UML - Clases de Dominio

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnología:** Java 21, Spring Boot 4.1.1, JPA / Hibernate  
**Tipo:** Diagrama UML de clases, con atributos funcionales y asociaciones documentadas

## 1. Objetivo

Mostrar las clases persistentes que conforman el dominio del Dashboard, sus responsabilidades, los atributos relevantes y las asociaciones utilizadas por el sistema. Se distingue la estructura de las entidades de los servicios que ejecutan el monitoreo y procesan sus resultados.

## 2. Diagrama de clases

```mermaid
classDiagram
    direction LR

    class Application {
        +id
        +externalId
        +name
        +url
        +description
        +type
        +criticality
        +responseThreshold
        +active
    }

    class Execution {
        +id
        +component
        +startTime
        +endTime
        +duration
        +status
        +successCount
        +failureCount
    }

    class ExecutionResult {
        +id
        +externalId
        +applicationName
        +technicalStatus
        +httpStatus
        +responseTime
        +errorMessage
    }

    class User {
        +id
        +username
        +password
        +role
    }

    class Script {
        +id
        +name
        +description
        +version
        +content
    }

    class ExecutionStatus {
        <<enumeration>>
        OK
        WARNING
        DEGRADED
        ERROR
    }

    class Role {
        <<enumeration>>
        ADMIN
        USER
    }

    Application "1" --> "0..*" Execution : ejecuciones
    Execution "1" --> "0..*" ExecutionResult : resultados
    Application "1" --> "0..*" ExecutionResult : historial
    Script "0..1" --> "0..*" Execution : vinculo heredado
    Execution ..> ExecutionStatus : estado
    User ..> Role : rol
```

**Criterio de lectura:** los atributos se muestran con nombres funcionales orientativos, no como una transcripción de declaraciones Java. Los tipos exactos, la visibilidad y los nombres de miembros deben cotejarse con el código fuente. Las cardinalidades expresan las relaciones documentadas; la opcionalidad exacta del vínculo heredado `Script`–`Execution` debe verificarse en JPA.

## 3. Clases y responsabilidades

| Clase | Responsabilidad | Atributos relevantes |
| --- | --- | --- |
| `Application` | Representar una aplicación monitoreada y sus parámetros. | Identificador interno y externo, nombre, URL, tipo, criticidad, umbral, activo. |
| `Execution` | Registrar una ejecución y su evaluación final. | Identificador, componente, inicio, fin, duración, estado y conteos. |
| `ExecutionResult` | Conservar la evidencia técnica de una verificación. | Resultado técnico, HTTP, tiempo de respuesta y error. |
| `User` | Representar credenciales y rol de acceso. | Identificador, usuario, contraseña codificada y rol. |
| `Script` | Mantener la estructura heredada del monitoreo PowerShell. | Identificador, nombre, descripción, versión y contenido. |
| `ExecutionStatus` | Expresar estados de negocio. | `OK`, `WARNING`, `DEGRADED`, `ERROR`. |
| `Role` | Expresar roles de autorización. | `ADMIN`, `USER`. |

## 4. Asociaciones

- **Application 1:N Execution:** una aplicación acumula ejecuciones históricas.
- **Execution 1:N ExecutionResult:** una ejecución contiene resultados técnicos.
- **Application 1:N ExecutionResult:** una aplicación conserva resultados históricos.
- **Script 1:N Execution:** relación heredada, conservada sin convertir los scripts en una dependencia del motor HTTP Java.
- **User:** entidad independiente para autenticación; utiliza el concepto `Role`.

## 5. Métodos y operaciones

Este UML **no inventa firmas de métodos**. Los materiales disponibles permiten identificar las clases y sus responsabilidades, pero no verificar las declaraciones completas de los métodos de cada entidad.

Para la versión estrictamente fiel al código, se deben incorporar únicamente los métodos explícitos presentes en las clases `Application.java`, `Execution.java`, `ExecutionResult.java`, `User.java` y `Script.java`. Los accesores generados mediante Lombok, si corresponden, deben distinguirse de los métodos escritos explícitamente.

| Clase | Operaciones que interesa comprobar en el código |
| --- | --- |
| `Application` | Acceso y actualización de configuración; generación o asignación de `externalId`. |
| `Execution` | Gestión del estado, duración y resultados asociados. |
| `ExecutionResult` | Acceso a estado técnico, código HTTP y tiempo de respuesta. |
| `User` | Acceso a nombre de usuario, contraseña codificada y rol. |
| `Script` | Acceso a los datos conservados de la entidad heredada. |

Estas son **responsabilidades a contrastar**, no nombres de métodos Java declarados.

## 6. Relación con la implementación

Las entidades se persisten mediante Spring Data JPA y Hibernate. El proyecto mantiene PostgreSQL para el perfil `dev` y H2 File para el perfil `windows`. El motor HTTP (`HealthCheckEngineService`), los servicios de negocio, los controladores y los repositorios no se dibujan como clases del dominio: pertenecen a otras capas, explicadas en los diagramas de arquitectura, componentes y secuencia.

El procesamiento abstraído mediante `HealthCheckProcessor` y `DefaultHealthCheckProcessor` se documenta por separado en el UML de Bridge. El motor Java no requiere el CRUD de `Script`.

## 7. Diferencia con el DER y el modelo conceptual

- **`10_DER.md`:** representa entidades persistentes, claves y relaciones de datos.
- **`11_ModeloDominio.md`:** describe conceptos y reglas de negocio sin detalles técnicos.
- **`21_UML_ClasesDominio.md`:** presenta las clases Java identificadas, sus atributos relevantes y asociaciones. La incorporación de firmas reales requiere cotejo directo con el código.

## 8. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [10 - DER](10_DER.md)
- [11 - Modelo de dominio](11_ModeloDominio.md)
- [20 - Casos de uso](20_UML_CasosUso.md)
- [22 - UML Bridge](22_UML_Bridge.md)
- [23 - Secuencia manual](23_UML_SecuenciaManual.md)
- [24 - Secuencia automática](24_UML_SecuenciaAutomatica.md)

## 9. Consideraciones finales

El núcleo del dominio está compuesto por `Application`, `Execution` y `ExecutionResult`. `User` resuelve el acceso y `Script` permanece como entidad heredada. Este documento evita presentar nombres de métodos, tipos y restricciones no comprobados como si fueran parte exacta del código fuente.
