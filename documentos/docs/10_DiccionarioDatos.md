  

# 10 · Diccionario de Datos

  

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada (Java + Spring Boot)  
**Carrera:** Tecnicatura Superior en Análisis de Sistemas  
**Institución:** Escuela Da Vinci  
**Profesor:** Lautaro Chiappero  
**Alumno:** Facundo Soster  
**Año:** 2026  
**Versión:** 0.1.0-SNAPSHOT  
**Actualización:** 20/12/2026  
**Persistencia:** Spring Data JPA / Hibernate  
**Motores:** PostgreSQL 16 y H2 File

## Introducción

El presente documento describe las entidades persistentes que conforman la base de datos del proyecto Dashboard de Monitoreo de Aplicaciones, detallando el propósito de cada tabla, sus atributos, restricciones y relaciones.

El objetivo del diccionario de datos es proporcionar una referencia técnica para comprender la estructura de persistencia, facilitar el mantenimiento del sistema y mantener consistencia entre el modelo de dominio, el DER y las entidades JPA implementadas.

El proyecto utiliza cinco entidades persistentes:

- `Application`
- `Execution`
- `ExecutionResult`
- `Script`
- `User`  

Las tres primeras constituyen el núcleo del monitoreo y almacenamiento histórico. Las entidades `Script` y `User` cumplen funciones complementarias.

La misma estructura de entidades se utiliza en dos entornos:

- PostgreSQL 16 para desarrollo en Ubuntu.
- H2 File para la distribución académica Windows.

Las tablas se administran mediante Hibernate, utilizando las configuraciones JPA definidas para cada perfil.
## 1. Convenciones
### 1.1. Abreviaturas

| Abreviatura | Significado                            |
| ----------- | -------------------------------------- |
| PK          | Primary Key, clave primaria            |
| FK          | Foreign Key, clave foránea             |
| NN          | Not Null, campo obligatorio            |
| UK          | Unique Key, valor único                |
| AI          | Identificador generado automáticamente |
| NULL        | Campo que admite valores nulos         |
| JPA         | Jakarta Persistence API                |
| ORM         | Object Relational Mapping              |
| LOB         | Large Object, dato de gran tamaño      |
### 1.2. Tipos de datos

Los tipos indicados corresponden a equivalencias relacionales habituales de los atributos Java.

| Tipo Java           | Tipo SQL de referencia         |
| ------------------- | ------------------------------ |
| `Long`              | BIGINT                         |
| `String`            | VARCHAR                        |
| `Integer`           | INTEGER                        |
| `Boolean`           | BOOLEAN                        |
| `LocalDateTime`     | TIMESTAMP                      |
| `EnumType.STRING`   | VARCHAR                        |
| `String` con `@Lob` | CLOB / TEXT, según el dialecto |
Los tipos físicos exactos pueden variar entre PostgreSQL y H2 según el dialecto de Hibernate.

### 1.3. Restricciones y validaciones

Se distinguen dos niveles:

**Restricciones de persistencia**

Definidas mediante anotaciones como:

- `@Id`
- `@GeneratedValue`
- `@Column(nullable = false)`
- `@Column(unique = true)`
- `@JoinColumn(nullable = false)`

**Validaciones de aplicación**

Definidas mediante Jakarta Validation:
  
- `@NotBlank`
- `@NotNull`
- `@Min`
- `@Size`
  
Las validaciones Java no implican necesariamente la existencia de restricciones SQL equivalentes.

El diccionario documenta ambas, identificando su origen.

## 2. Tabla: applications

### Descripción

Almacena la información de las aplicaciones y servicios registrados para monitoreo.

Incluye los datos de identificación, configuración de URL, criticidad, umbral de respuesta y estado de activación.

**Entidad Java:** `Application`  
**Tabla:** `applications`  
**Archivo:** `src/main/java/com/dashboard/model/Application.java`
### Campos

| Campo                 | Tipo SQL | Restricciones | Descripción                              |
| --------------------- | -------- | ------------- | ---------------------------------------- |
| `id`                  | BIGINT   | PK, AI        | Identificador interno                    |
| `external_id`         | VARCHAR  | NN, UK        | Identificador externo de la aplicación   |
| `nombre`              | VARCHAR  | NN            | Nombre de la aplicación                  |
| `url`                 | VARCHAR  | NN            | Dirección utilizada para monitoreo       |
| `descripcion`         | VARCHAR  | NULL          | Descripción funcional                    |
| `tipo`                | VARCHAR  | NN            | Tipo de aplicación o servicio            |
| `criticality`         | VARCHAR  | NN            | Nivel de criticidad                      |
| `umbral_respuesta_ms` | INTEGER  | NN            | Umbral fijo de respuesta en milisegundos |
| `activo`              | BOOLEAN  | NN            | Indica si la aplicación está habilitada  |
### Restricciones JPA

La entidad utiliza:

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

El identificador externo se declara como obligatorio y único:

```java
@Column(nullable = false, unique = true)
private String externalId;
```

Los campos `nombre`, `url`, `tipo`, `criticality`, `umbralRespuestaMs` y `activo` se declaran obligatorios mediante `@Column(nullable = false)`.
### Validaciones de aplicación

| Atributo            | Validación            |
| ------------------- | --------------------- |
| `nombre`            | `@NotBlank`           |
| `url`               | `@NotBlank`           |
| `tipo`              | `@NotBlank`           |
| `criticality`       | `@NotBlank`           |
| `umbralRespuestaMs` | `@NotNull`, `@Min(1)` |
| `activo`            | `@NotNull`            |

El umbral debe ser mayor o igual a 1 milisegundo según la validación Java.
### Relaciones

- 1:N con `executions`.
- 1:N con `execution_results`.

Una aplicación puede acumular múltiples ejecuciones y resultados históricos.

### Consideraciones

  

`external_id` permite identificar aplicaciones provenientes de importaciones JSON o integraciones externas.

  

El campo `activo` permite determinar si una aplicación participa del monitoreo automático.

  

El umbral fijo se utiliza en la evaluación de los resultados de monitoreo.

  

## 3. Tabla: executions

  

### Descripción

  

Registra cada ejecución de monitoreo realizada por el sistema.

  

Una ejecución puede originarse mediante monitoreo manual, automático o recepción de resultados externos.

  

Contiene información temporal, estado final y cantidades de verificaciones.

  

**Entidad Java:** `Execution`  

**Tabla:** `executions`  

**Archivo:** `src/main/java/com/dashboard/model/Execution.java`

  

### Campos

  

| Campo | Tipo SQL | Restricciones | Descripción |

|---|---|---|---|

| `id` | BIGINT | PK, AI | Identificador interno |

| `execution_id` | VARCHAR | NN | Identificador lógico de la ejecución |

| `component` | VARCHAR | NN | Componente monitoreado |

| `start_time` | TIMESTAMP | NN | Fecha y hora de inicio |

| `end_time` | TIMESTAMP | NN | Fecha y hora de finalización |

| `duration_ms` | INTEGER | NN | Duración registrada en milisegundos |

| `status` | VARCHAR | NN | Estado final calculado |

| `total` | INTEGER | NN | Cantidad total de verificaciones |

| `ok_count` | INTEGER | NN | Cantidad de resultados satisfactorios |

| `fail_count` | INTEGER | NN | Cantidad de resultados fallidos |

| `application_id` | BIGINT | FK, NULL | Aplicación asociada |

| `script_id` | BIGINT | FK, NULL | Script asociado, cuando corresponde |

  

### Restricciones JPA

  

La clave primaria utiliza:

  

```java

@Id

@GeneratedValue(strategy = GenerationType.IDENTITY)

private Long id;

```

  

Los campos principales utilizan `@Column(nullable = false)`.

  

El estado se almacena como cadena:

  

```java

@Enumerated(EnumType.STRING)

@Column(nullable = false)

private ExecutionStatus status;

```

  

### Relaciones JPA

  

Asociación opcional con `Application`:

  

```java

@ManyToOne

@JoinColumn(name = "application_id")

private Application application;

```

  

Asociación opcional con `Script`:

  

```java

@ManyToOne

@JoinColumn(name = "script_id")

private Script script;

```

  

Como estas asociaciones no declaran `nullable = false`, el mapeo permite valores nulos en las claves foráneas.

  

### Relación con resultados

  

```java

@OneToMany(

    mappedBy = "execution",

    cascade = CascadeType.ALL,

    orphanRemoval = true

)

private List<ExecutionResult> results;

```

  

Esto establece:

  

- Una ejecución puede contener múltiples resultados.

- Las operaciones de persistencia configuradas pueden propagarse a sus resultados.

- Los resultados retirados de la colección administrada pueden eliminarse mediante `orphanRemoval`.

  

### Consideraciones

  

`execution_id` es un identificador lógico distinto de la clave primaria `id`.

  

No existe una restricción `unique = true` declarada para `execution_id` en la entidad compartida.

  

El historial utiliza `end_time` como referencia para el ordenamiento cronológico.

  

El motor de monitoreo automático genera identificadores de ejecución mediante UUID.

  

## 4. Tabla: execution_results

  

### Descripción

  

Almacena el resultado individual de una verificación realizada durante una ejecución.

  

Conserva el estado técnico informado, el código HTTP, el tiempo de respuesta y los posibles errores.

  

Constituye la principal fuente de información histórica utilizada para calcular métricas de rendimiento y salud.

  

**Entidad Java:** `ExecutionResult`  

**Tabla:** `execution_results`  

**Archivo:** `src/main/java/com/dashboard/model/ExecutionResult.java`

  

### Campos

  

| Campo | Tipo SQL | Restricciones | Descripción |

|---|---|---|---|

| `id` | BIGINT | PK, AI | Identificador interno |

| `external_id` | VARCHAR | NN | Identificador externo informado |

| `application_name` | VARCHAR | NN | Nombre de la aplicación al registrar el resultado |

| `status` | VARCHAR | NN | Estado técnico recibido |

| `http_status` | INTEGER | NULL | Código de respuesta HTTP |

| `response_time_ms` | INTEGER | NN | Tiempo de respuesta en milisegundos |

| `error` | VARCHAR | NULL | Descripción de error, si existe |

| `execution_id` | BIGINT | FK, NN | Ejecución asociada |

| `application_id` | BIGINT | FK, NN | Aplicación asociada |

  

### Restricciones JPA

  

Los campos `externalId`, `applicationName`, `status` y `responseTimeMs` son obligatorios mediante `@Column(nullable = false)`.

  

Los campos `httpStatus` y `error` admiten valores nulos según el mapeo.

  

### Relaciones JPA

  

Relación obligatoria con `Execution`:

  

```java

@ManyToOne

@JoinColumn(

    name = "execution_id",

    nullable = false

)

private Execution execution;

```

  

Relación obligatoria con `Application`:

  

```java

@ManyToOne

@JoinColumn(

    name = "application_id",

    nullable = false

)

private Application application;

```

  

Cada resultado debe estar asociado a una ejecución y una aplicación.

  

### Consideraciones

  

El campo `status` es un `String` que conserva el resultado técnico recibido.

  

No debe confundirse con `Execution.status`, que utiliza la enumeración `ExecutionStatus` para almacenar el estado final calculado.

  

`response_time_ms` alimenta los cálculos históricos:

  

- Promedio.

- Mínimo.

- Máximo.

- Desvío estándar.

- Umbral dinámico.

- Indicadores de salud.

  

El campo `application_name` conserva el nombre informado en el momento de registrar el resultado.

  

## 5. Tabla: scripts

  

### Descripción

  

Almacena información de scripts registrados en el sistema.

  

Esta entidad forma parte del modelo persistente y conserva una relación opcional con las ejecuciones.

  

El motor HTTP Java autónomo no requiere un script asociado para realizar verificaciones.

  

**Entidad Java:** `Script`  

**Tabla:** `scripts`  

**Archivo:** `src/main/java/com/dashboard/model/Script.java`

  

### Campos

  

| Campo | Tipo SQL | Restricciones | Descripción |

|---|---|---|---|

| `id` | BIGINT | PK, AI | Identificador interno |

| `nombre` | VARCHAR | NULL | Nombre del script |

| `descripcion` | VARCHAR | NULL | Descripción |

| `version` | VARCHAR | NULL | Versión del script |

| `contenido` | LOB | NULL | Contenido almacenado |

  

### Restricciones JPA

  

La clave primaria utiliza `GenerationType.IDENTITY`.

  

El contenido se declara mediante:

  

```java

@Lob

private String contenido;

```

  

No se declaran restricciones `nullable = false` para los demás campos.

  

### Relaciones

  

- 1:N con `executions`.

  

```java

@OneToMany(mappedBy = "script")

private List<Execution> executions;

```

  

Una ejecución puede tener un script asociado, pero esta asociación no es obligatoria.

  

### Consideraciones

  

La entidad se conserva por su presencia en el código y por la integración histórica con scripts externos.

  

No debe interpretarse que todo monitoreo depende de PowerShell.

  

La ejecución manual y automática utiliza el motor HTTP Java.

  

## 6. Tabla: users

  

### Descripción

  

Almacena los usuarios autenticados del Dashboard de Monitoreo.

  

La información permite gestionar la autenticación y aplicar restricciones de acceso según los roles definidos.

  

**Entidad Java:** `User`  

**Tabla:** `users`  

**Archivo:** `src/main/java/com/dashboard/model/User.java`

  

### Campos

  

| Campo | Tipo SQL | Restricciones | Descripción |

|---|---|---|---|

| `id` | BIGINT | PK, AI | Identificador interno |

| `username` | VARCHAR | NN, UK | Nombre de usuario |

| `password` | VARCHAR | NN | Contraseña codificada mediante BCrypt |

| `role` | VARCHAR | NN | Rol asignado |

  

### Restricciones JPA

  

```java

@Column(nullable = false, unique = true)

private String username;

```

  

```java

@Column(nullable = false)

private String password;

```

  

```java

@Enumerated(EnumType.STRING)

@Column(nullable = false)

private Role role;

```

  

### Validaciones de aplicación

  

| Atributo | Validación |

|---|---|

| `username` | `@NotBlank`, `@Size(min = 3, max = 50)` |

| `password` | `@NotBlank`, `@Size(min = 6)` |

| `role` | `@NotNull` |

  

Estas restricciones de longitud corresponden a validaciones Java y no deben confundirse automáticamente con los tamaños físicos de las columnas.

  

### Roles

  

| Rol | Finalidad |

|---|---|

| ADMIN | Administración y consulta |

| USER | Consulta de información |

  

### Inicialización

  

La clase `DataInitializer` crea los usuarios académicos iniciales cuando no existen.

  

Antes de insertar cada usuario, consulta el repositorio mediante `findByUsername`.

  

Las contraseñas se codifican utilizando `PasswordEncoder`, configurado con BCrypt.

  

La inicialización no reemplaza usuarios existentes.

  

### Relaciones

  

La entidad `User` no declara relaciones JPA directas con las demás entidades del dominio.

  

La autorización se administra mediante Spring Security.

  

## 7. Relaciones y claves foráneas

  

Las relaciones persistentes fueron verificadas mediante las anotaciones JPA de las entidades.

  

| Tabla origen | Clave foránea | Tabla destino | Nullable |

|---|---|---|---|

| `executions` | `application_id` | `applications` | Sí |

| `executions` | `script_id` | `scripts` | Sí |

| `execution_results` | `execution_id` | `executions` | No |

| `execution_results` | `application_id` | `applications` | No |

  

### 7.1. Application y Execution

  

Una aplicación puede registrar múltiples ejecuciones.

  

La asociación desde `Execution` es opcional.

  

### 7.2. Execution y ExecutionResult

  

Una ejecución puede contener múltiples resultados.

  

Cada resultado debe pertenecer a una ejecución.

  

La asociación incorpora cascada y eliminación de huérfanos desde `Execution`.

  

### 7.3. Application y ExecutionResult

  

Una aplicación puede acumular múltiples resultados históricos.

  

Cada resultado debe estar asociado a una aplicación.

  

### 7.4. Script y Execution

  

Un script puede asociarse a múltiples ejecuciones.

  

La asociación es opcional, permitiendo ejecutar monitoreos mediante el motor HTTP Java sin depender de scripts externos.

  

### 7.5. User

  

`User` permanece independiente del modelo de monitoreo.

  

No se implementan relaciones JPA directas con las ejecuciones o aplicaciones.

  

## 8. Enumeraciones y estados

  

### 8.1. ExecutionStatus

  

La enumeración representa el estado final de una ejecución.

  

| Valor | Interpretación |

|---|---|

| OK | Verificación satisfactoria |

| WARNING | Superación del umbral fijo |

| DEGRADED | Degradación respecto del histórico |

| ERROR | Fallo de verificación |

  

La lógica de evaluación utiliza resultados técnicos, umbrales y métricas históricas.

  

La precedencia documentada de las reglas es:

  

```text

ERROR > WARNING > DEGRADED > OK

```

  

El estado final se almacena en `executions.status`.

  

### 8.2. Role

  

La enumeración representa los perfiles de seguridad.

  

| Valor | Descripción |

|---|---|

| ADMIN | Usuario con permisos administrativos |

| USER | Usuario con permisos de consulta |

  

El valor se almacena en `users.role` mediante `EnumType.STRING`.

  

### 8.3. Estado técnico del resultado

  

`execution_results.status` almacena un valor `String`.

  

No utiliza directamente la enumeración `ExecutionStatus`.

  

Esta separación permite conservar el estado informado por una verificación y distinguirlo del estado final calculado por la lógica de negocio.

  

## 9. Restricciones e integridad

  

### 9.1. Integridad de entidades

  

Todas las entidades poseen una clave primaria `Long` con generación mediante `GenerationType.IDENTITY`.

  

### 9.2. Unicidad

  

Se encuentran declaradas las siguientes restricciones únicas:

  

- `applications.external_id`

- `users.username`

  

No se asumen otras restricciones únicas que no estén declaradas en las entidades revisadas.

  

### 9.3. Integridad referencial

  

Los resultados individuales requieren una ejecución y una aplicación asociadas.

  

Las ejecuciones pueden existir sin una asociación obligatoria con `Application` o `Script`, según el mapeo actual.

  

### 9.4. Validaciones de negocio

  

Se aplican validaciones sobre:

  

- Campos obligatorios de aplicaciones.

- URL y nombre.

- Criticidad.

- Umbral de respuesta positivo.

- Estado de activación.

- Nombre y contraseña de usuarios.

- Rol de seguridad.

  

### 9.5. Integridad transaccional

  

Durante el monitoreo automático, `ScheduledMonitorService` utiliza `TransactionTemplate`.

  

La persistencia de `Execution` y `ExecutionResult` se realiza dentro de una transacción individual por aplicación.

  

Esto permite aislar el registro de cada monitoreo.

  

En la integración externa IIS, `HealthCheckService.process()` utiliza `@Transactional`.

  

### 9.6. Consideraciones

  

Las validaciones de Jakarta Validation deben diferenciarse de las restricciones físicas.

  

Por ejemplo, `@Min(1)` no implica por sí mismo que exista una restricción SQL `CHECK`.

  

La estructura física definitiva puede comprobarse mediante el esquema generado por Hibernate en PostgreSQL o H2.

  

## 10. Diferencias entre PostgreSQL y H2

  

El proyecto utiliza el mismo modelo de entidades JPA con diferentes motores de base de datos.

  

| Característica | PostgreSQL | H2 File |

|---|---|---|

| Entorno | Desarrollo Ubuntu | Distribución Windows |

| Perfil | `dev` | `windows` |

| Motor | PostgreSQL 16 | H2 2.4.240 |

| Persistencia | Servidor relacional | Archivo local |

| ORM | Hibernate | Hibernate |

| Esquema | `ddl-auto=update` | `ddl-auto=update` |

| Dependencia externa | Servidor PostgreSQL | No requiere servidor externo |

  

### 10.1. PostgreSQL

  

Conexión de desarrollo:

  

```properties

spring.datasource.url=jdbc:postgresql://localhost:5432/dashboarddb

```

  

El motor se ejecuta mediante Docker Compose y utiliza un volumen persistente.

  

### 10.2. H2 File

  

Conexión Windows:

  

```properties

spring.datasource.url=jdbc:h2:file:./data/dashboarddb

```

  

Archivo principal:

  

```text

data/dashboarddb.mv.db

```

  

La persistencia fue comprobada después de cerrar y reiniciar la aplicación.

  

### 10.3. Perfil de pruebas

  

Existe un tercer perfil:

  

`test`

  

Utiliza H2 en memoria:

  

```properties

spring.datasource.url=jdbc:h2:mem:dashboard_test;DB_CLOSE_DELAY=-1

spring.jpa.hibernate.ddl-auto=create-drop

```

  

Este perfil se utiliza durante las pruebas automatizadas y no corresponde a la base persistente de Windows.

  

### 10.4. Compatibilidad

  

Hibernate permite reutilizar las entidades JPA con diferentes dialectos.

  

Sin embargo, no debe asumirse que los tipos físicos, las funciones SQL o los mecanismos internos de ambos motores son idénticos.

  

La aplicación fue validada funcionalmente con PostgreSQL en desarrollo y H2 File en la distribución académica.

  

## 11. Información histórica y métricas derivadas

  

Las tablas `executions` y `execution_results` conservan los datos necesarios para calcular indicadores de salud.

  

### Datos almacenados

  

- Fecha y hora de ejecución.

- Duración.

- Estado final.

- Cantidad de verificaciones.

- Resultados satisfactorios y fallidos.

- Código HTTP.

- Tiempo de respuesta.

- Errores registrados.

  

### Métricas derivadas

  

- Tiempo promedio.

- Tiempo mínimo.

- Tiempo máximo.

- Desvío estándar.

- Umbral dinámico.

- Health Score.

- Rankings e indicadores globales.

  

El umbral dinámico se documenta mediante:

  

```text

Umbral dinámico = Promedio + (2 × Desvío estándar)

```

  

Estas métricas se calculan a partir de los datos históricos.

  

No se incorporan como columnas independientes del modelo persistente actual.

  

Los servicios `ExecutionResultService`, `ApplicationHealthService` y `DashboardHealthService` participan en el procesamiento y presentación de esta información.

  

## 12. Resumen general

  

| Tabla | Propósito | Entidad JPA |

|---|---|---|

| `applications` | Aplicaciones monitoreadas | Application |

| `executions` | Ejecuciones de monitoreo | Execution |

| `execution_results` | Resultados individuales | ExecutionResult |

| `scripts` | Scripts registrados | Script |

| `users` | Usuarios y roles | User |

  

### Características principales

  

- Cinco entidades persistentes.

- Cuatro relaciones JPA entre entidades.

- Claves primarias generadas automáticamente.

- Restricciones de obligatoriedad y unicidad.

- Enumeraciones almacenadas como cadenas.

- Persistencia histórica de monitoreo.

- Compatibilidad mediante Hibernate con PostgreSQL y H2.

- Métricas calculadas sin incorporar tablas adicionales.

  

## 13. Consideraciones finales

  

El diccionario de datos documenta la estructura persistente del Dashboard de Monitoreo de Aplicaciones, utilizando como referencia las entidades JPA implementadas.

  

Las tablas `applications`, `executions` y `execution_results` constituyen el núcleo del almacenamiento histórico y permiten soportar las reglas de negocio y los indicadores de salud.

  

Las entidades `scripts` y `users` complementan el sistema mediante el registro de scripts y la gestión de autenticación.

  

La separación entre restricciones físicas, validaciones Java y reglas de negocio permite interpretar correctamente las responsabilidades de cada componente.

  

La utilización de Spring Data JPA e Hibernate facilita mantener un modelo común para PostgreSQL y H2 File.

  

Este documento debe mantenerse sincronizado con las entidades Java, el DER y la documentación de base de datos cuando se incorporen nuevos atributos, relaciones o restricciones.

  

## 14. Archivos relacionados

  

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.

- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y conceptos del dominio.

- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Estrategia de persistencia y configuración.

- [[Proyecto Spring Boot/docs/04_DER]] - Relaciones y cardinalidades.

- [[Proyecto Spring Boot/docs/07_UML]] - Documentación UML del proyecto.

- [[Proyecto Spring Boot/docs/08_ManualTecnico]] - Implementación JPA, servicios y reglas de negocio.

- [[Proyecto Spring Boot/docs/09_ManualInstalacion]] - Configuración PostgreSQL y H2 File.

- [[21_UML_ClasesDominio]] - Diagrama de clases del dominio.