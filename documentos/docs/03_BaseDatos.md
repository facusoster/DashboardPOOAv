# 03 · Base de Datos

> [!info]
> **Proyecto:** Dashboard de Monitoreo de Aplicaciones  
> **Materia:** Programación Avanzada (Java + Spring Boot)  
> **Carrera:** Tecnicatura Superior en Análisis de Sistemas  
> **Institución:** Escuela Da Vinci  
> **Profesor:** Lautaro Chiappero  
> **Alumno:** Facundo Soster  
> **Año:** 2026  
> **Tecnologías:** Java 21, Spring Boot 4.1.1, Spring Data JPA, Hibernate, PostgreSQL y H2 File  
> **Versión:** 0.1.0-SNAPSHOT

## Introducción

Este documento describe la estrategia de persistencia y el modelo relacional del Dashboard de Monitoreo de Aplicaciones.

La aplicación utiliza Spring Data JPA y Hibernate para almacenar aplicaciones monitoreadas, ejecuciones, resultados históricos, scripts y usuarios.

El modelo se organiza alrededor de cinco entidades persistentes:

- Application
- Execution
- ExecutionResult
- Script
- User

Las tres primeras constituyen el núcleo del monitoreo. Script y User cumplen funciones complementarias de administración e infraestructura funcional.

Durante la preparación del examen final se consolidó una estrategia de persistencia con dos entornos: PostgreSQL para desarrollo en Ubuntu y H2 File para la distribución autónoma Windows.

La persistencia H2 fue validada funcionalmente en Windows 11 el 20/12/2026, incluyendo la recuperación de información después de cerrar y reiniciar la aplicación.

## 1. Estrategia de persistencia

### 1.1. Tecnologías utilizadas

- Spring Data JPA: acceso a datos mediante repositorios.
- Hibernate: implementación ORM y mapeo de entidades.
- PostgreSQL: base relacional del entorno de desarrollo.
- H2 File: base relacional persistente de la distribución Windows.

Los servicios acceden a los datos mediante repositorios, evitando depender directamente del motor de base de datos.

### 1.2. Separación de entornos

| Componente | Desarrollo | Distribución Windows |
|---|---|---|
| Sistema operativo | Ubuntu Server | Windows 11 x64 |
| Perfil Spring | dev | windows |
| Motor de base de datos | PostgreSQL | H2 |
| Almacenamiento | Base de datos del entorno de desarrollo | Archivo local |
| Acceso | Spring Data JPA / Hibernate | Spring Data JPA / Hibernate |
| Persistencia | Relacional | Relacional en archivo |

La selección del motor se realiza mediante perfiles de Spring Boot, sin mantener dos implementaciones independientes de los repositorios.

### 1.3. Archivos de configuración

Ubicación:

`app/dashboard/src/main/resources/`

Archivos existentes:

- `application.properties`: configuración general.
- `application-dev.properties`: configuración PostgreSQL.
- `application-test.properties`: configuración utilizada durante las pruebas.
- `application-windows.properties`: configuración H2 File.

La distribución Windows activa explícitamente el perfil `windows` mediante el launcher BAT.

### 1.4. Configuración H2 File

Configuración documentada para Windows:

```properties
spring.datasource.url=jdbc:h2:file:./data/dashboarddb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
```

La propiedad `jdbc:h2:file:` permite almacenar los datos en un archivo físico, a diferencia de una base H2 en memoria.

La configuración `ddl-auto=update` permite a Hibernate actualizar el esquema según las entidades mapeadas. No sustituye un mecanismo formal de migraciones para producción.

## 2. Entidades persistentes

Las entidades se encuentran en:

`app/dashboard/src/main/java/com/dashboard/model/`

Los nombres de columnas y restricciones siguientes se conservan como modelo documental de referencia. Su correspondencia física exacta debe verificarse con las anotaciones JPA y el esquema generado.

### 2.1. Application

Representa una aplicación o servicio registrado para su monitoreo.

**Tabla documentada:** `applications`

| Campo | Tipo de referencia | Descripción |
|---|---|---|
| id | BIGINT | Identificador interno |
| external_id | VARCHAR | Identificador externo |
| nombre | VARCHAR | Nombre de la aplicación |
| url | VARCHAR | Dirección monitoreada |
| descripcion | VARCHAR | Descripción funcional |
| tipo | VARCHAR | Tipo de aplicación |
| criticality | VARCHAR | Nivel de criticidad |
| umbral_respuesta_ms | INTEGER | Umbral fijo de respuesta |
| activo | BOOLEAN | Estado de activación |

**Reglas funcionales:**

- Identificar cada aplicación.
- Registrar su URL y configuración.
- Permitir activación y desactivación.
- Conservar su historial de monitoreo.
- Utilizar criticidad y umbral en las evaluaciones.

El carácter obligatorio o único de cada columna deberá coincidir con el mapeo JPA y las validaciones de aplicación.

### 2.2. Execution

Representa una ejecución de monitoreo, manual, automática o registrada mediante una integración externa.

**Tabla documentada:** `executions`

| Campo | Tipo de referencia | Descripción |
|---|---|---|
| id | BIGINT | Identificador interno |
| execution_id | VARCHAR | Identificador de ejecución |
| component | VARCHAR | Componente monitoreado |
| start_time | TIMESTAMP | Inicio de la ejecución |
| end_time | TIMESTAMP | Finalización |
| duration_ms | INTEGER | Duración total |
| status | VARCHAR | Estado de ejecución |
| total | INTEGER | Total de verificaciones |
| ok_count | INTEGER | Resultados satisfactorios |
| fail_count | INTEGER | Resultados fallidos |
| application_id | BIGINT | Referencia documental a Application |
| script_id | BIGINT | Referencia documental opcional a Script |

**Responsabilidades:**

- Registrar la ejecución de un monitoreo.
- Conservar tiempos de inicio y finalización.
- Mantener estado y resultados consolidados.
- Permitir la consulta del historial.

El ordenamiento cronológico definitivo utiliza `Execution.endTime`.

Las columnas de asociación deben verificarse contra las relaciones JPA reales antes de considerarlas claves foráneas físicas confirmadas.

### 2.3. ExecutionResult

Representa el resultado individual de una verificación dentro de una ejecución.

**Tabla documentada:** `execution_results`

| Campo | Tipo de referencia | Descripción |
|---|---|---|
| id | BIGINT | Identificador interno |
| external_id | VARCHAR | Identificador externo |
| application_name | VARCHAR | Nombre informado |
| status | VARCHAR | Estado del resultado |
| http_status | INTEGER | Código HTTP |
| response_time_ms | INTEGER | Tiempo de respuesta |
| error | VARCHAR | Información de error |
| execution_id | BIGINT | Referencia a Execution |
| application_id | BIGINT | Referencia documental a Application |

**Responsabilidades:**

- Conservar resultados individuales.
- Registrar tiempos de respuesta.
- Almacenar información de errores.
- Proporcionar datos para métricas históricas.

Los resultados persistidos permiten calcular indicadores sin depender únicamente del último monitoreo.

### 2.4. Script

Representa scripts registrados en el sistema.

**Tabla documentada:** `scripts`

| Campo | Tipo de referencia | Descripción |
|---|---|---|
| id | BIGINT | Identificador |
| nombre | VARCHAR | Nombre |
| descripcion | VARCHAR | Descripción |
| version | VARCHAR | Versión |
| contenido | TEXT / CLOB | Contenido del script |

El proyecto contiene `Script.java`, `ScriptRepository.java`, `ScriptService.java` y `ScriptController.java`.

La entidad se conserva porque forma parte del modelo implementado. Sin embargo, el motor HTTP autónomo Java no depende de scripts PowerShell para realizar sus verificaciones.

La presencia de esta entidad no implica que toda la funcionalidad administrativa de scripts esté terminada.

### 2.5. User

Representa los usuarios autenticados.

**Tabla documentada:** `users`

| Campo | Tipo de referencia | Descripción |
|---|---|---|
| id | BIGINT | Identificador |
| username | VARCHAR | Nombre de usuario |
| password | VARCHAR | Contraseña codificada |
| role | VARCHAR | Rol de seguridad |

Roles utilizados:

- ADMIN
- USER

Las contraseñas se almacenan mediante BCrypt.

La inicialización de usuarios de demostración se realiza mediante `DataInitializer.java`, que comprueba la existencia de usuarios antes de insertarlos.

## 3. Relaciones del modelo relacional

### 3.1. Application y Execution

Relación conceptual: una aplicación puede registrar múltiples ejecuciones.

Esta asociación permite consultar el historial de monitoreo de una aplicación.

### 3.2. Execution y ExecutionResult

Relación conceptual: una ejecución puede contener múltiples resultados individuales.

Es una de las relaciones principales para la persistencia del monitoreo.

### 3.3. Application y ExecutionResult

Los resultados históricos se utilizan para evaluar el comportamiento de una aplicación.

Debe verificarse si la asociación se materializa mediante una clave foránea directa o mediante la ejecución asociada.

### 3.4. Script y Execution

El modelo anterior documentaba una asociación opcional entre scripts y ejecuciones.

Su cardinalidad y existencia como relación física deben confirmarse con las anotaciones JPA definitivas.

### 3.5. User

La entidad User participa en autenticación y autorización.

No debe asumirse una relación de propiedad con Application o Execution sin una asociación explícita en el modelo implementado.

## 4. Repositorios de persistencia

Los repositorios se encuentran en:

`app/dashboard/src/main/java/com/dashboard/repository/`

| Repositorio | Responsabilidad |
|---|---|
| ApplicationRepository | Acceso a aplicaciones |
| ExecutionRepository | Acceso a ejecuciones |
| ExecutionResultRepository | Acceso a resultados |
| ScriptRepository | Acceso a scripts |
| UserRepository | Acceso a usuarios |

Spring Data JPA proporciona operaciones de acceso y permite implementar consultas específicas.

Los servicios de negocio utilizan estos repositorios para coordinar persistencia, consultas históricas y operaciones administrativas.

## 5. Información histórica utilizada por el negocio

La base de datos almacena tanto información operativa como resultados necesarios para el análisis.

Los datos permiten calcular:

- Tiempo promedio de respuesta.
- Tiempo mínimo y máximo.
- Desvío estándar.
- Umbral dinámico.
- Health Score.
- Estado de salud de aplicaciones.
- Indicadores y rankings.

Las métricas se calculan mediante servicios de aplicación. No se consideran tablas independientes por el solo hecho de aparecer en el dashboard.

La persistencia histórica permite analizar el comportamiento de una aplicación a lo largo de diferentes ejecuciones.

## 6. Soporte para la regla de negocio

La evaluación de estados utiliza resultados de monitoreo y, cuando corresponde, información histórica.

La fórmula documentada para el umbral dinámico es:

```text
Umbral dinámico = Promedio + (Desvío estándar × 2)
```

Los estados contemplados son:

- OK
- WARNING
- DEGRADED
- ERROR

La base almacena los datos necesarios para estas evaluaciones, mientras que la lógica de procesamiento corresponde a los servicios y componentes del dominio.

La persistencia no implementa por sí misma el patrón Bridge ni determina las reglas de negocio.

## 7. Integridad y restricciones

### 7.1. Integridad referencial

El modelo debe conservar la consistencia entre ejecuciones y resultados.

Las referencias físicas, nulabilidad, unicidad y reglas de eliminación deben verificarse con las entidades JPA y el esquema generado.

No se asume eliminación en cascada ni restricciones SQL adicionales sin evidencia del código.

### 7.2. Restricciones funcionales

- Las aplicaciones deben mantener una identificación válida.
- Las ejecuciones deben registrar información suficiente para su seguimiento.
- Los resultados deben conservar su contexto de ejecución.
- Los estados deben corresponder a los valores admitidos por el sistema.
- Los roles deben corresponder a ADMIN o USER.
- Las credenciales deben almacenarse codificadas.

### 7.3. Seguridad de los datos

La configuración de desarrollo puede contener parámetros sensibles y no debe distribuirse como parte del paquete Windows.

El script `build-windows.sh` elimina `application-dev.properties` del JAR destinado a Windows y verifica la configuración H2.

Estas comprobaciones no constituyen una auditoría integral de seguridad.

## 8. Perfil de entrega final y validación

### 8.1. Distribución Windows

La distribución incluye:

- JAR ejecutable de Spring Boot.
- Java 21 para Windows x64.
- Launcher `iniciar-dashboard.bat`.
- Perfil `windows`.
- Base H2 File generada localmente.

No requiere instalar PostgreSQL, Maven ni Java por separado.

### 8.2. Ubicación de la base

El launcher establece la carpeta de distribución como directorio de trabajo y crea `data` cuando es necesario.

La URL:

```text
jdbc:h2:file:./data/dashboarddb
```

permite que H2 almacene la base en esa carpeta.

Archivo principal:

```text
Dashboard-Monitoreo/data/dashboarddb.mv.db
```

La carpeta de datos se genera durante la ejecución; no forma parte de la distribución limpia.

### 8.3. Pruebas realizadas

El 20/12/2026 se ejecutó el paquete definitivo en Windows 11.

Los logs confirmaron:

```text
The following 1 profile is active: "windows"
Database JDBC URL [jdbc:h2:file:./data/dashboarddb]
Database driver: H2 JDBC Driver
Database version: 2.4.240
```

Se comprobó:

1. Inicio de Spring Boot.
2. Conexión a H2 File.
3. Autenticación ADMIN y USER.
4. Creación y modificación de aplicaciones.
5. Ejecución de monitoreos manuales y automáticos.
6. Consulta de resultados.
7. Cierre y reinicio de la aplicación.
8. Conservación de los datos registrados.

La persistencia fue confirmada después de reiniciar mediante el launcher BAT.

### 8.4. Pruebas automatizadas

La compilación definitiva se realizó sobre el commit `6660a08`.

Resultado:

```text
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Las pruebas utilizan también el perfil `test`, separado del entorno Windows de demostración.

### 8.5. Conservación y respaldo

Para conservar los datos de Windows no debe eliminarse la carpeta `data`.

Para realizar una copia de seguridad manual:

1. Detener la aplicación.
2. Confirmar que el proceso Java terminó.
3. Copiar los archivos de la base H2.
4. Conservar la copia en una ubicación independiente.

No se implementó un sistema automático de respaldos o migraciones de base de datos para producción.

## 9. Conclusiones

La persistencia del Dashboard se implementa mediante Spring Data JPA y Hibernate, utilizando PostgreSQL para desarrollo y H2 File para la distribución Windows.

Application, Execution y ExecutionResult conforman el núcleo de almacenamiento del monitoreo. Script y User complementan el modelo con funcionalidades administrativas y de seguridad.

El historial persistido permite calcular métricas, evaluar estados y consultar resultados de ejecuciones anteriores.

La distribución Windows fue validada funcionalmente, incluida la conservación de datos después de cerrar y reiniciar la aplicación.

El diseño mantiene separadas las responsabilidades de persistencia y lógica de negocio, y permite utilizar el mismo proyecto Java con diferentes motores relacionales.

## 10. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura por capas y servicios.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y conceptos del dominio.
- [[Proyecto Spring Boot/docs/04_DER]] - Relaciones, cardinalidades y esquema relacional.
- [[Proyecto Spring Boot/docs/07_UML]] - Modelo de clases y asociaciones.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Implementación técnica y reglas de negocio.
- [[Proyecto Laravel/docs/09_ManualInstalacion]] - Instalación y ejecución.
- [[Proyecto Laravel/docs/10_DiccionarioDatos]] - Definición detallada de columnas y restricciones.
- [[Proyecto Laravel/docs/setup-local-dev]] - Configuración del entorno Ubuntu.
