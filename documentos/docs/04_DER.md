# 04 · Diagrama Entidad-Relación (DER)

> [!info]
> **Proyecto:** Dashboard de Monitoreo de Aplicaciones  
> **Materia:** Programación Avanzada (Java + Spring Boot)  
> **Carrera:** Tecnicatura Superior en Análisis de Sistemas  
> **Institución:** Escuela Da Vinci  
> **Profesor:** Lautaro Chiappero  
> **Alumno:** Facundo Soster  
> **Año:** 2026  
> **Tecnologías:** Java 21, Spring Boot 4.1.1, Spring Data JPA, Hibernate  
> **Versión:** 0.1.0-SNAPSHOT  
> **Actualización:** 20/12/2026

## Introducción

Este documento describe el modelo entidad-relación del Dashboard de Monitoreo de Aplicaciones, tomando como referencia las entidades JPA implementadas en el paquete `com.dashboard.model`.

El DER representa la estructura persistente del sistema, sus claves primarias, claves foráneas y relaciones. Sirve como referencia para los repositorios, las operaciones de negocio, la integridad de datos y el diccionario de datos.

El proyecto utiliza PostgreSQL en desarrollo y H2 File en la distribución Windows. Ambos entornos comparten el modelo de entidades Java.

## 1. Entidades del modelo

El modelo contiene cinco entidades persistentes.

**Entidades principales:**

- `Application`: aplicaciones monitoreadas.
- `Execution`: ejecuciones de monitoreo.
- `ExecutionResult`: resultados individuales de las verificaciones.

**Entidades complementarias:**

- `Script`: scripts registrados en el sistema.
- `User`: usuarios utilizados para autenticación y autorización.

Las tres entidades principales constituyen el núcleo del dominio y permiten registrar información histórica de monitoreo.

## 2. Entidad Application

**Tabla:** `applications`  
**Clase:** `Application.java`

Representa una aplicación o servicio monitoreado. Almacena su identificación y los parámetros necesarios para ejecutar y evaluar verificaciones de disponibilidad y rendimiento.

| Campo Java | Tipo Java | Columna SQL esperada | Restricciones |
|---|---|---|---|
| id | Long | id | PK, IDENTITY |
| externalId | String | external_id | NOT NULL, UNIQUE |
| nombre | String | nombre | NOT NULL |
| url | String | url | NOT NULL |
| descripcion | String | descripcion | Opcional |
| tipo | String | tipo | NOT NULL |
| criticality | String | criticality | NOT NULL |
| umbralRespuestaMs | Integer | umbral_respuesta_ms | NOT NULL |
| activo | Boolean | activo | NOT NULL |

**Validaciones de aplicación:**

- `nombre`, `url`, `tipo` y `criticality` no pueden estar en blanco.
- `umbralRespuestaMs` debe ser mayor o igual a 1.
- `activo` es obligatorio.
- `externalId` identifica de manera única a la aplicación.

**Relaciones:**

- Una aplicación puede tener múltiples ejecuciones.
- Una aplicación puede tener múltiples resultados históricos.

Estas relaciones se declaran mediante `@OneToMany(mappedBy = "application")`.

## 3. Entidad Execution

**Tabla:** `executions`  
**Clase:** `Execution.java`

Representa una ejecución de monitoreo y registra su identificación, tiempos, estado consolidado y cantidad de verificaciones.

| Campo Java | Tipo Java | Columna SQL esperada | Restricciones |
|---|---|---|---|
| id | Long | id | PK, IDENTITY |
| executionId | String | execution_id | NOT NULL |
| component | String | component | NOT NULL |
| startTime | LocalDateTime | start_time | NOT NULL |
| endTime | LocalDateTime | end_time | NOT NULL |
| durationMs | Integer | duration_ms | NOT NULL |
| status | ExecutionStatus | status | NOT NULL, EnumType.STRING |
| total | Integer | total | NOT NULL |
| okCount | Integer | ok_count | NOT NULL |
| failCount | Integer | fail_count | NOT NULL |
| application | Application | application_id | FK, nullable |
| script | Script | script_id | FK, nullable |

**Estados de ejecución:**

- OK
- DEGRADED
- WARNING
- ERROR

**Relaciones:**

- `@ManyToOne` con `Application`, mediante `application_id`.
- `@ManyToOne` con `Script`, mediante `script_id`.
- `@OneToMany` con `ExecutionResult`.

Las relaciones con `Application` y `Script` no declaran `nullable = false` en sus `@JoinColumn`. Por lo tanto, el mapeo permite referencias nulas.

La colección `results` utiliza:

```java
@OneToMany(
    mappedBy = "execution",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
```

Esto permite propagar operaciones de persistencia a los resultados asociados y eliminar resultados huérfanos al retirarlos de la asociación gestionada.

El historial utiliza `Execution.endTime` como referencia para el ordenamiento cronológico.

## 4. Entidad ExecutionResult

**Tabla:** `execution_results`  
**Clase:** `ExecutionResult.java`

Representa el resultado individual de una verificación. Almacena el estado informado, el código HTTP, el tiempo de respuesta y los posibles errores.

| Campo Java | Tipo Java | Columna SQL esperada | Restricciones |
|---|---|---|---|
| id | Long | id | PK, IDENTITY |
| externalId | String | external_id | NOT NULL |
| applicationName | String | application_name | NOT NULL |
| status | String | status | NOT NULL |
| httpStatus | Integer | http_status | Opcional |
| responseTimeMs | Integer | response_time_ms | NOT NULL |
| error | String | error | Opcional |
| execution | Execution | execution_id | FK, NOT NULL |
| application | Application | application_id | FK, NOT NULL |

**Relaciones:**

- Cada resultado pertenece obligatoriamente a una ejecución.
- Cada resultado pertenece obligatoriamente a una aplicación.
- Una ejecución puede contener múltiples resultados.
- Una aplicación puede acumular múltiples resultados históricos.

Las asociaciones obligatorias están definidas mediante:

```java
@ManyToOne
@JoinColumn(name = "execution_id", nullable = false)
private Execution execution;

@ManyToOne
@JoinColumn(name = "application_id", nullable = false)
private Application application;
```

El campo `status` de `ExecutionResult` es `String`, mientras que `Execution.status` utiliza la enumeración `ExecutionStatus`. Ambos representan conceptos diferentes: el estado individual recibido y el estado consolidado de la ejecución.

## 5. Entidad Script

**Tabla:** `scripts`  
**Clase:** `Script.java`

Representa scripts registrados en el sistema. Su presencia en el modelo permite conservar la relación con ejecuciones asociadas a scripts, aunque el motor HTTP Java autónomo no depende de esta entidad.

| Campo Java | Tipo Java | Columna SQL esperada | Restricciones |
|---|---|---|---|
| id | Long | id | PK, IDENTITY |
| nombre | String | nombre | Opcional |
| descripcion | String | descripcion | Opcional |
| version | String | version | Opcional |
| contenido | String | contenido | @Lob |

El campo `contenido` utiliza `@Lob`, por lo que su representación física puede variar según el dialecto de la base de datos.

**Relación:**

Un script puede estar asociado a múltiples ejecuciones mediante `@OneToMany(mappedBy = "script")`.

La FK se encuentra en la tabla `executions`.

## 6. Entidad User

**Tabla:** `users`  
**Clase:** `User.java`

Representa los usuarios autenticados mediante Spring Security.

| Campo Java | Tipo Java | Columna SQL esperada | Restricciones |
|---|---|---|---|
| id | Long | id | PK, IDENTITY |
| username | String | username | NOT NULL, UNIQUE |
| password | String | password | NOT NULL |
| role | Role | role | NOT NULL, EnumType.STRING |

**Validaciones:**

- `username`: obligatorio, entre 3 y 50 caracteres.
- `password`: obligatoria, mínimo 6 caracteres antes de su codificación.
- `role`: obligatorio.

**Roles:**

- ADMIN
- USER

Las contraseñas se almacenan codificadas mediante BCrypt.

`User` no posee relaciones JPA con las demás entidades del modelo actual. Su función corresponde a autenticación y autorización.

## 7. Relaciones del modelo

| Entidad origen | Entidad destino | Cardinalidad | FK | Obligatoriedad |
|---|---|---|---|---|
| Application | Execution | 1:N | executions.application_id | Opcional desde Execution |
| Execution | ExecutionResult | 1:N | execution_results.execution_id | Obligatoria |
| Application | ExecutionResult | 1:N | execution_results.application_id | Obligatoria |
| Script | Execution | 1:N | executions.script_id | Opcional desde Execution |

**Application → Execution**

Una aplicación puede tener cero o muchas ejecuciones. Una ejecución puede estar asociada a cero o una aplicación.

**Execution → ExecutionResult**

Una ejecución puede tener cero o muchos resultados. Cada resultado debe pertenecer a una ejecución.

**Application → ExecutionResult**

Una aplicación puede tener cero o muchos resultados. Cada resultado debe pertenecer a una aplicación.

**Script → Execution**

Un script puede estar asociado a cero o muchas ejecuciones. Una ejecución puede no estar vinculada a ningún script.

**User**

Es una entidad independiente sin claves foráneas hacia otras entidades.

## 8. DER físico derivado de JPA

El siguiente diagrama Mermaid representa las tablas, atributos y asociaciones declaradas en las cinco entidades Java.

Los nombres de columnas no declarados expresamente con `@Column(name = ...)` se muestran según la estrategia habitual de nombres físicos de Spring Boot/Hibernate. Deben contrastarse con el esquema generado si se necesita certificar el DDL exacto.

```mermaid
erDiagram
    APPLICATION ||--o{ EXECUTION : "puede tener"
    EXECUTION ||--o{ EXECUTION_RESULT : "contiene"
    APPLICATION ||--o{ EXECUTION_RESULT : "acumula"
    SCRIPT ||--o{ EXECUTION : "puede asociarse"

    APPLICATION {
        BIGINT id PK
        VARCHAR external_id UK
        VARCHAR nombre
        VARCHAR url
        VARCHAR descripcion
        VARCHAR tipo
        VARCHAR criticality
        INTEGER umbral_respuesta_ms
        BOOLEAN activo
    }

    EXECUTION {
        BIGINT id PK
        VARCHAR execution_id
        VARCHAR component
        TIMESTAMP start_time
        TIMESTAMP end_time
        INTEGER duration_ms
        VARCHAR status
        INTEGER total
        INTEGER ok_count
        INTEGER fail_count
        BIGINT application_id FK
        BIGINT script_id FK
    }

    EXECUTION_RESULT {
        BIGINT id PK
        VARCHAR external_id
        VARCHAR application_name
        VARCHAR status
        INTEGER http_status
        INTEGER response_time_ms
        VARCHAR error
        BIGINT execution_id FK
        BIGINT application_id FK
    }

    SCRIPT {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR descripcion
        VARCHAR version
        TEXT contenido
    }

    USER {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password
        VARCHAR role
    }
```

**Nota sobre la opcionalidad:** la notación Mermaid anterior expresa las relaciones 1:N desde las entidades principales, pero no distingue por sí sola todas las referencias nulas del lado N. La tabla de relaciones de la sección 7 establece la obligatoriedad efectiva según `@JoinColumn`.

**Nota sobre los tipos:** `VARCHAR`, `INTEGER`, `BIGINT`, `TIMESTAMP` y `TEXT` son representaciones documentales. El DDL exacto depende de Hibernate y del dialecto PostgreSQL o H2.

## 9. Restricciones de integridad

### 9.1. Claves primarias

Todas las entidades utilizan:

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

La generación de identificadores se delega a la base de datos mediante la estrategia IDENTITY.

### 9.2. Unicidad

Se declaran restricciones de unicidad para:

- `applications.external_id`
- `users.username`

No se declara unicidad para `executions.execution_id` en la entidad Java.

### 9.3. Integridad referencial

Las relaciones obligatorias son:

- `execution_results.execution_id` hacia `executions.id`.
- `execution_results.application_id` hacia `applications.id`.

Las relaciones opcionales son:

- `executions.application_id` hacia `applications.id`.
- `executions.script_id` hacia `scripts.id`.

### 9.4. Integridad de negocio

- Los estados consolidados se representan mediante `ExecutionStatus`.
- Los roles se representan mediante `Role`.
- El umbral de respuesta de una aplicación debe ser mayor a cero.
- Las aplicaciones deben disponer de nombre, URL, tipo y criticidad.
- Los usuarios deben tener nombre, contraseña y rol.

Las validaciones Jakarta Bean Validation y las restricciones SQL no son equivalentes. Algunas reglas se aplican en la capa de aplicación y otras mediante el esquema relacional.

### 9.5. Cascadas

`Execution.results` declara `CascadeType.ALL` y `orphanRemoval = true`.

Las colecciones de `Application` y `Script` no declaran cascadas equivalentes.

No debe asumirse eliminación automática de ejecuciones al borrar una aplicación o un script.

## 10. Soporte para la operación de negocio

El modelo permite registrar las ejecuciones y los resultados utilizados para evaluar la salud de las aplicaciones.

Los datos históricos permiten calcular:

- Tiempo promedio de respuesta.
- Tiempo mínimo y máximo.
- Desvío estándar.
- Umbral dinámico.
- Health Score.
- Estado consolidado de salud.

La regla documentada de umbral dinámico utiliza:

```text
Umbral dinámico = Promedio + (2 × Desvío estándar)
```

Los indicadores se calculan mediante servicios de negocio y no requieren tablas independientes para cada métrica.

El motor HTTP Java y el scheduler generan verificaciones que alimentan el modelo de persistencia.

La información almacenada también permite consultar historial, ordenar ejecuciones y presentar métricas en el dashboard.

## 11. Conclusiones

El DER definitivo está basado en las cinco entidades JPA reales del proyecto.

`Application`, `Execution` y `ExecutionResult` constituyen el núcleo del monitoreo y del almacenamiento histórico. `Script` conserva la posibilidad de asociar ejecuciones externas, mientras que `User` gestiona la información de autenticación y autorización.

Las cuatro relaciones JPA fueron identificadas y se distinguieron las asociaciones obligatorias de las opcionales.

El mismo modelo se utiliza con PostgreSQL durante el desarrollo en Ubuntu y con H2 File en la distribución Windows.

La persistencia H2 fue validada funcionalmente mediante cierre y reinicio de la aplicación, conservando la información registrada.

Este documento describe el modelo físico derivado de las anotaciones JPA. La confirmación de tipos SQL y nombres generados puede realizarse consultando el esquema de la base de datos.

## 12. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura general y servicios.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y conceptos del dominio.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Estrategia de persistencia y configuración.
- [[05_CasosUsos]] - Operaciones de negocio.
- [[Proyecto Spring Boot/docs/07_UML]] - Diagrama de clases y relaciones.
- [[Proyecto Laravel/docs/10_DiccionarioDatos]] - Definición detallada de campos, tipos y restricciones.
