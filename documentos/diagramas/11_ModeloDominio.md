# 11. Modelo de Dominio

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Enfoque:** modelo conceptual del dominio de monitoreo

## 1. Objetivo

Representar los conceptos principales del Dashboard de Monitoreo de Aplicaciones y sus relaciones funcionales, independientemente de las tablas de la base de datos, de los controladores y de los detalles internos de Spring Boot. El dominio se centra en administrar aplicaciones, ejecutar verificaciones, interpretar sus resultados y consultar el historial de salud.

## 2. Diagrama conceptual

```mermaid
classDiagram
    direction LR
    class Application {
        nombre
        URL de monitoreo
        criticidad
        umbral de respuesta
        activa
    }
    class Execution {
        inicio y finalizacion
        duracion
        estado de negocio
    }
    class ExecutionResult {
        resultado tecnico
        codigo HTTP
        tiempo de respuesta
        error eventual
    }
    class User {
        nombre de usuario
        rol
    }
    class Script {
        nombre
        version
        contenido
    }

    Application "1" --> "0..*" Execution : acumula
    Execution "1" --> "0..*" ExecutionResult : registra
    Application "1" --> "0..*" ExecutionResult : historial
    Script "0..1" --> "0..*" Execution : asociacion heredada
```

> Este diagrama muestra **conceptos del dominio**, no firmas de clases Java ni nombres de columnas. `User` se representa de forma independiente porque su función es controlar el acceso al sistema. La asociación de `Script` es heredada y no interviene obligatoriamente en el monitoreo HTTP Java. La opcionalidad exacta de esa relación debe cotejarse con el mapeo JPA si se necesita un diagrama de implementación.

## 3. Descripción de los conceptos

### 3.1. Application

Representa una aplicación o servicio web registrado para su monitoreo. Contiene su identidad, URL de verificación, descripción, tipo, criticidad, umbral fijo y condición activa o inactiva. El identificador externo permite interoperar con resultados recibidos en JSON.

Una aplicación activa puede incorporarse a los siguientes ciclos automáticos sin cambios en el código. También puede ser seleccionada para una verificación manual.

### 3.2. Execution

Representa una ejecución de monitoreo. Registra el período de ejecución y un estado de negocio consolidado, que permite interpretar la condición de salud de la aplicación monitoreada. Los estados contemplados son `OK`, `WARNING`, `DEGRADED` y `ERROR`.

### 3.3. ExecutionResult

Representa una observación técnica individual generada durante una verificación. Conserva el resultado técnico (`OK` o `FAIL`), el código HTTP, el tiempo de respuesta y, cuando corresponde, un mensaje de error.

Una respuesta técnicamente correcta no implica necesariamente un estado de negocio `OK`: puede existir degradación por superar un umbral de tiempo de respuesta.

### 3.4. User

Representa a quien accede al dashboard. Se distinguen los roles `ADMIN` y `USER`, que determinan los permisos de administración y consulta. El usuario es un concepto de acceso, no una dependencia necesaria para que el scheduler ejecute sus verificaciones.

### 3.5. Script

Concepto conservado de la etapa inicial, cuando los resultados provenían principalmente de scripts PowerShell. Se mantiene en el modelo y conserva su relación histórica con las ejecuciones, pero no tiene CRUD dentro del alcance final ni constituye una dependencia del motor HTTP Java.

## 4. Relaciones del dominio

| Relación | Significado |
| --- | --- |
| Application → Execution | Una aplicación puede tener muchas ejecuciones a lo largo del tiempo. |
| Execution → ExecutionResult | Una ejecución agrupa resultados técnicos individuales. |
| Application → ExecutionResult | Los resultados permiten construir el historial técnico de cada aplicación. |
| Script → Execution | Asociación heredada del diseño original; no obligatoria para el flujo principal actual. |
| User | Concepto independiente para autenticación y autorización. |

## 5. Reglas de negocio representadas

1. El monitoreo principal se realiza desde Java mediante un motor HTTP autónomo.
2. Una aplicación puede verificarse manualmente o en ciclos automáticos mediante Spring Scheduling.
3. Las aplicaciones activas son consideradas por los ciclos programados.
4. Cada verificación produce información técnica que puede persistirse y consultarse históricamente.
5. Los resultados técnicos se interpretan mediante reglas de negocio y umbrales fijos o dinámicos.
6. El estado técnico `OK`/`FAIL` y el estado de negocio `OK`/`WARNING`/`DEGRADED`/`ERROR` representan niveles distintos de evaluación.
7. Los resultados históricos permiten obtener tiempos promedio, desvío estándar, Health Score y rankings.
8. La integración REST con resultados externos se conserva como mecanismo complementario, sin sustituir al motor HTTP Java.
9. Los permisos de administración y consulta se diferencian por los roles de usuario.

## 6. Diferencias respecto de otros diagramas

| Documento | Propósito |
| --- | --- |
| `10_DER.md` | Estructura lógica persistente, claves y cardinalidades de datos. |
| `11_ModeloDominio.md` | Conceptos funcionales del monitoreo y relaciones de negocio. |
| `21_UML_ClasesDominio.md` | Clases Java, atributos, métodos y asociaciones de implementación, una vez contrastadas con el código. |

Por eso este modelo no incorpora claves foráneas, repositorios, DTO, controladores ni métodos específicos de Java.

## 7. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [02 - Componentes del sistema](02_Componentes.md)
- [10 - Diagrama Entidad–Relación](10_DER.md)
- [21 - UML de clases de dominio](21_UML_ClasesDominio.md) (planificado)

## 8. Consideraciones finales

El dominio del Dashboard gira alrededor de `Application`, `Execution` y `ExecutionResult`: la configuración de qué se monitorea, el registro de cada ejecución y la evidencia técnica obtenida. `User` administra el acceso y `Script` permanece como concepto heredado. El modelo conceptual permite comprender el negocio sin confundirlo con el DER ni con la estructura concreta de las clases Java.
