# 02 · Modelo de Dominio

## Información académica

> [!info]
> - **Proyecto:** Dashboard de Monitoreo de Aplicaciones
> - **Materia:** Programación Avanzada (Java + Spring Boot)
> - **Carrera:** Tecnicatura Superior en Análisis de Sistemas
> - **Institución:** Escuela Da Vinci
> - **Profesor:** Lautaro Chiappero
> - **Alumno:** Facundo Soster
> - **Año:** 2026
> - **Tecnologías:** Java 21, Spring Boot 4.1.1, JPA/Hibernate
> - **Versión:** 0.1.0-SNAPSHOT

## 1. Introducción

Este documento describe el modelo de dominio del proyecto Dashboard de Monitoreo de Aplicaciones.

El dominio representa los conceptos principales involucrados en la administración de aplicaciones, ejecución de monitoreos, almacenamiento de resultados y evaluación de su estado de salud.

El modelo constituye la base para las entidades JPA, la persistencia relacional, la lógica de negocio, los casos de uso y los diagramas UML.

Durante la evolución del proyecto se incorporó un motor HTTP autónomo desarrollado en Java, monitoreo manual y automático, métricas históricas, umbrales dinámicos y actualización del dashboard mediante SSE.

Estas capacidades utilizan las entidades del dominio existente, sin requerir entidades independientes para cada modalidad de monitoreo.

## 2. Visión general del dominio

El núcleo funcional está formado por tres entidades:

1. **Application:** representa una aplicación o servicio monitoreado.
2. **Execution:** registra una ejecución de monitoreo.
3. **ExecutionResult:** almacena el resultado individual de una verificación.

Existen dos entidades complementarias:

4. **Script:** representa scripts registrados y administrados por el sistema.
5. **User:** representa usuarios autenticados y sus permisos.

Las cinco entidades se encuentran representadas en el código mediante clases JPA.

Las tres entidades principales permiten registrar aplicaciones, asociarles ejecuciones y conservar los resultados necesarios para calcular métricas históricas.

Los indicadores y el Health Score son valores derivados de la información persistida. No se consideran entidades independientes del dominio.

## 3. Entidades principales

### 3.1. Application

Representa una aplicación o servicio registrado para su monitoreo.

**Responsabilidad**

Mantener su identificación y configuración, incluyendo la URL, criticidad, umbral de respuesta y estado de activación.

**Atributos principales documentados**

| Atributo | Tipo | Descripción |
|---|---|---|
| id | Long | Identificador interno |
| externalId | String | Identificador externo |
| nombre | String | Nombre de la aplicación |
| url | String | Dirección utilizada para monitoreo |
| descripcion | String | Descripción funcional |
| tipo | String | Tipo de aplicación |
| criticality | String | Nivel de criticidad |
| umbralRespuestaMs | Integer | Umbral fijo de respuesta |
| activo | Boolean | Indica si participa del monitoreo |

Los nombres y tipos de esta tabla provienen del modelo documental. La definición exacta de columnas, restricciones y mapeos debe verificarse en Application.java y el diccionario de datos.

**Relaciones**

- Una aplicación puede registrar múltiples ejecuciones.
- Una aplicación puede acumular múltiples resultados históricos.
- Sus datos y resultados permiten calcular indicadores de salud.

**Operaciones de negocio**

- Alta y modificación.
- Activación y desactivación.
- Configuración de parámetros de monitoreo.
- Ejecución manual.
- Participación en el monitoreo automático.
- Consulta de resultados e historial.

Las aplicaciones desactivadas no deben participar en los ciclos automáticos de monitoreo.

### 3.2. Execution

Representa una ejecución de monitoreo registrada por el sistema.

Puede originarse mediante monitoreo manual, automático o procesamiento de resultados externos.

**Responsabilidad**

Registrar la información general de una ejecución, su período de realización, estado y cantidades de resultados.

**Atributos principales documentados**

| Atributo | Tipo | Descripción |
|---|---|---|
| id | Long | Identificador interno |
| executionId | String | Identificador de ejecución |
| component | String | Componente monitoreado |
| startTime | LocalDateTime | Inicio |
| endTime | LocalDateTime | Finalización |
| durationMs | Integer | Duración |
| status | ExecutionStatus | Estado final |
| total | Integer | Cantidad de verificaciones |
| okCount | Integer | Resultados satisfactorios |
| failCount | Integer | Resultados fallidos |

**Relaciones**

- Se vincula con la aplicación monitoreada según el modelo de persistencia.
- Puede contener múltiples ExecutionResult.
- Puede conservar una referencia a Script en los flujos que utilizan esa entidad.

La asociación con Script no implica que el motor HTTP Java dependa de PowerShell.

**Ordenamiento cronológico**

El historial utiliza Execution.endTime como referencia para el ordenamiento cronológico de las ejecuciones.

Esto permite consultar los registros según su finalización y no solamente según el momento de inicio.

### 3.3. ExecutionResult

Representa el resultado individual de una verificación de monitoreo.

**Responsabilidad**

Conservar la información técnica obtenida durante una comprobación y aportar datos para las reglas de negocio y los indicadores históricos.

**Atributos principales documentados**

| Atributo | Tipo | Descripción |
|---|---|---|
| id | Long | Identificador interno |
| externalId | String | Identificador externo |
| applicationName | String | Nombre informado |
| status | String | Estado del resultado |
| httpStatus | Integer | Código de respuesta HTTP |
| responseTimeMs | Integer | Tiempo de respuesta |
| error | String | Información del error |

**Relaciones**

- Pertenece a una ejecución.
- Puede estar asociado a una aplicación monitoreada.

La información registrada permite identificar respuestas satisfactorias, errores y degradaciones de rendimiento.

También constituye una fuente para el cálculo de promedios, dispersión y umbrales dinámicos.

## 4. Entidades complementarias

### 4.1. Script

Representa scripts registrados dentro del sistema.

Esta entidad forma parte del modelo histórico del proyecto, originado en la integración de monitoreo externo.

**Atributos documentados**

- id
- nombre
- descripcion
- version
- contenido

**Componentes existentes**

- Script.java
- ScriptRepository.java
- ScriptService.java
- ScriptController.java

La existencia de estos componentes permite mantener la administración de scripts separada del motor HTTP autónomo.

El alcance funcional concreto de su CRUD debe distinguirse de la simple existencia de entidad, repositorio, servicio y controlador.

**Decisión arquitectónica**

El motor HTTP Java no requiere un Script para ejecutar sus verificaciones.

La entidad se conserva para las funcionalidades de administración e integración externa existentes.

### 4.2. User

Representa a los usuarios autenticados.

**Atributos principales**

| Atributo | Tipo | Descripción |
|---|---|---|
| id | Long | Identificador interno |
| username | String | Nombre de usuario |
| password | String | Contraseña codificada |
| role | Role | Rol de autorización |

**Roles**

- ADMIN
- USER

Las contraseñas se almacenan mediante BCrypt.

La entidad participa en la autenticación y autorización implementadas con Spring Security.

**Responsabilidades**

USER puede consultar la información permitida del dashboard, aplicaciones y ejecuciones.

ADMIN dispone de las operaciones administrativas habilitadas por la configuración de seguridad.

La autorización se aplica mediante Spring Security y no depende exclusivamente de ocultar controles en la interfaz.

## 5. Enumeraciones del dominio

### 5.1. ExecutionStatus

Representa los estados utilizados para clasificar el resultado de una ejecución.

| Estado | Significado |
|---|---|
| OK | Verificación satisfactoria dentro de los valores esperados |
| WARNING | Respuesta que supera el umbral fijo configurado |
| DEGRADED | Respuesta degradada respecto del comportamiento histórico |
| ERROR | Fallo de verificación o resultado no satisfactorio |

Los estados permiten diferenciar disponibilidad y rendimiento.

Una aplicación puede responder correctamente desde el punto de vista HTTP y, sin embargo, presentar una degradación por su tiempo de respuesta.

### 5.2. Role

Define los perfiles de autorización:

- ADMIN
- USER

Estos valores son utilizados por la configuración de seguridad para restringir operaciones.

## 6. Relaciones del modelo

### 6.1. Application y Execution

**Relación funcional:** una aplicación puede acumular múltiples ejecuciones.

Cada ejecución permite registrar una observación de su estado en un momento determinado.

### 6.2. Execution y ExecutionResult

**Relación:** uno a muchos.

Una ejecución puede contener varios resultados individuales.

Cada resultado queda asociado a la ejecución que lo originó.

### 6.3. Application y ExecutionResult

**Relación funcional:** una aplicación puede acumular múltiples resultados históricos.

Estos resultados permiten analizar su comportamiento y calcular indicadores.

### 6.4. Script y Execution

La documentación original contempla una asociación opcional entre scripts y ejecuciones.

Esta asociación corresponde a los flujos compatibles con scripts externos y no constituye una dependencia obligatoria del monitoreo HTTP Java.

### 6.5. User

User participa en el subsistema de autenticación y autorización.

No es necesario vincular cada ejecución con un usuario para que el scheduler automático funcione.

**Nota de consistencia:** las cardinalidades y claves foráneas exactas deben mantenerse alineadas con las anotaciones JPA y el DER definitivo. Las relaciones funcionales descriptas aquí no sustituyen la verificación del mapeo físico.

## 7. Regla de negocio principal

La operación de negocio principal consiste en evaluar los resultados de una verificación y determinar su estado de salud.

La lógica contempla:

1. El resultado de la comprobación.
2. El código o condición de error.
3. El tiempo de respuesta.
4. El umbral fijo de la aplicación.
5. El umbral dinámico obtenido del historial.

**Criterio general de evaluación**

1. Un fallo de la verificación se clasifica como ERROR.
2. Una respuesta que supera el umbral fijo puede clasificarse como WARNING.
3. Una respuesta que supera el comportamiento histórico esperado puede clasificarse como DEGRADED.
4. Una respuesta satisfactoria dentro de los límites esperados se clasifica como OK.

Este orden representa el criterio funcional documentado. La precedencia exacta de las condiciones debe mantenerse consistente con la implementación de DefaultHealthCheckProcessor.

La lógica de evaluación se encuentra separada de los controladores y es utilizada por los servicios de negocio.

## 8. Métricas del dominio

Las métricas se calculan a partir de las ejecuciones y resultados almacenados.

### 8.1. Tiempo promedio

Representa la media de los tiempos de respuesta considerados en el histórico.

### 8.2. Tiempo mínimo y máximo

Permiten identificar los extremos de rendimiento registrados.

### 8.3. Desvío estándar

Mide la dispersión de los tiempos respecto de su promedio.

### 8.4. Umbral dinámico

La regla documentada utiliza:

```text
Umbral dinámico = Promedio + (2 × Desvío estándar)
```

Este indicador permite detectar tiempos de respuesta anómalos respecto del comportamiento histórico.

### 8.5. Health Score

Indicador numérico entre 0 y 100 utilizado para representar la salud de una aplicación.

Se utiliza en las vistas analíticas y rankings.

No constituye una entidad JPA independiente.

### 8.6. Servicios analíticos

Los cálculos se encuentran distribuidos entre componentes de negocio como:

- ApplicationHealthService
- DashboardHealthService
- ExecutionResultService

Estos servicios utilizan información persistida y construyen indicadores para las vistas y DTO correspondientes.

## 9. DTOs principales

Los DTO permiten transportar información entre servicios, controladores, APIs y vistas sin utilizar necesariamente las entidades persistentes como estructuras de presentación.

**DTOs existentes en el proyecto**

- ApplicationDTO
- ApplicationHealthDTO
- ApplicationImportDTO
- DashboardHealthDTO
- ExecutionDTO
- ExecutionResultDTO
- HealthCheckResultDTO
- IisHealthCheckDTO
- ResultDTO
- ScriptDTO
- SummaryDTO
- UserDTO

Los DTO no representan nuevas entidades persistentes.

Sus responsabilidades incluyen:

- Transportar datos de aplicaciones.
- Recibir información externa de monitoreo.
- Representar ejecuciones y resultados.
- Construir indicadores para el dashboard.
- Transportar datos de administración.

## 10. Participación del patrón Bridge

El proyecto incorpora una separación de procesamiento mediante:

**Interfaz**

`HealthCheckProcessor`

**Implementación**

`DefaultHealthCheckProcessor`

Estos componentes permiten que los consumidores utilicen un contrato de procesamiento en lugar de depender directamente de una clase concreta.

La implementación participa en la evaluación de resultados y reglas de negocio.

El proyecto incorpora elementos del patrón GoF Bridge, pero no debe confundirse esta separación con una jerarquía completa de abstracciones e implementadores independientes.

La ampliación hacia múltiples procesadores o tecnologías específicas constituye una posibilidad futura.

**Diferencia importante**

- HealthCheckEngineService realiza comprobaciones HTTP.
- ManualMonitoringService coordina el monitoreo solicitado por el usuario.
- ScheduledMonitorService coordina las ejecuciones automáticas.
- HealthCheckProcessor y DefaultHealthCheckProcessor participan en el procesamiento de resultados.

La ejecución HTTP y la evaluación del resultado son responsabilidades diferentes.

## 11. Evolución del dominio

### 11.1. Funcionalidades incorporadas durante el examen final

Se implementaron y validaron:

- Motor HTTP autónomo en Java.
- Monitoreo manual.
- Monitoreo automático mediante scheduler.
- Persistencia histórica.
- Cálculo de indicadores.
- Actualización del dashboard mediante SSE.
- Seguridad con roles ADMIN y USER.
- Persistencia H2 File en Windows.

Estas capacidades ya no se consideran funcionalidades futuras.

### 11.2. Posibles evoluciones

Quedan fuera del alcance actual:

- Nuevos tipos de motores de monitoreo.
- Ejecución distribuida.
- Integraciones corporativas adicionales.
- Autenticación LDAP.
- Notificaciones SMTP.
- Ampliación de las abstracciones del patrón Bridge.
- Nuevos mecanismos de análisis histórico.

La entidad Script podrá revisarse en una futura evolución, sin modificarla durante el cierre académico.

## 12. Conclusiones

El modelo de dominio del Dashboard de Monitoreo de Aplicaciones se organiza alrededor de Application, Execution y ExecutionResult.

Estas entidades permiten registrar aplicaciones, almacenar ejecuciones y conservar los resultados necesarios para analizar disponibilidad y rendimiento.

Script y User complementan el modelo mediante funcionalidades de administración, integración y seguridad.

La incorporación del motor HTTP Java y del scheduler no reemplazó el núcleo del dominio, sino que amplió las formas de generar ejecuciones y resultados.

Las métricas históricas, el Health Score y los umbrales dinámicos se calculan a partir de los datos registrados, manteniendo separadas las entidades persistentes de la lógica analítica.

El modelo es utilizado tanto en Ubuntu con PostgreSQL como en la distribución Windows con H2 File.

La estructura actual permite demostrar persistencia, relaciones entre entidades, reglas de negocio, procesamiento y seguridad durante el examen final.

## 13. Archivos relacionados

- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Organización de capas y servicios.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Persistencia y configuración de bases de datos.
- [[Proyecto Spring Boot/docs/04_DER]] - Relaciones y cardinalidades del modelo.
- [[05_CasosUsos]] - Operaciones de los actores.
- [[Proyecto Spring Boot/docs/07_UML]] - Representación de clases y relaciones.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Servicios, reglas y algoritmos.
- [[Proyecto Laravel/docs/10_DiccionarioDatos]] - Atributos, tipos y restricciones.
- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.

