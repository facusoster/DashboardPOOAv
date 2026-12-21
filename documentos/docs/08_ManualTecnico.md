# 08 · Manual Técnico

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

Este documento describe los aspectos técnicos de la implementación del Dashboard de Monitoreo de Aplicaciones, desarrollado con Java 21 y Spring Boot 4.1.1.

Su objetivo es facilitar la comprensión de la estructura del proyecto, las responsabilidades de sus componentes, las tecnologías utilizadas y las decisiones adoptadas durante el desarrollo.

El sistema permite administrar aplicaciones, ejecutar verificaciones HTTP, procesar resultados externos, almacenar ejecuciones históricas y presentar métricas mediante una interfaz web.

El proyecto dispone de monitoreo manual, automático y recepción externa mediante API REST. La distribución académica puede ejecutarse en Windows 11 con Java incluido y persistencia local H2 File.

Este manual describe la implementación técnica. Los procedimientos de instalación y puesta en marcha se desarrollan en [[Proyecto Laravel/docs/09_ManualInstalacion]].

## 1. Tecnologías utilizadas

| Tecnología | Versión o utilización |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 |
| Spring MVC | Controladores web y REST |
| Spring Security | Autenticación, autorización y CSRF |
| Spring Data JPA | Repositorios de persistencia |
| Hibernate ORM | Mapeo objeto-relacional |
| PostgreSQL | Base de datos de desarrollo |
| H2 Database | Pruebas y distribución Windows |
| Maven Wrapper | Compilación y pruebas |
| Thymeleaf | Motor de plantillas |
| HTML, CSS y JavaScript | Interfaz web |
| Server-Sent Events | Actualización automática del dashboard |
| Spring Scheduling | Monitoreo periódico |
| JUnit y Mockito | Pruebas automatizadas |
| Lombok | Reducción de código repetitivo |
| Docker y Docker Compose | Infraestructura de desarrollo |
| Git | Control de versiones |
| GitHub y GitLab | Repositorios remotos |
| Bash | Automatización del empaquetado |
| Eclipse Temurin JDK 21 | Runtime Windows incluido |
| Markdown y Mermaid | Documentación técnica |

## 2. Arquitectura del sistema

La aplicación utiliza Spring MVC y una organización por capas.

Las responsabilidades principales se distribuyen entre:

- **Controller:** recibe solicitudes web y peticiones HTTP.
- **Service:** implementa reglas de negocio y coordina operaciones.
- **Repository:** gestiona el acceso a datos mediante Spring Data JPA.
- **Model:** representa las entidades persistentes.
- **DTO:** transporta información entre componentes.
- **Bridge:** define el contrato y la implementación del procesamiento de resultados.
- **Security:** controla autenticación y autorización.
- **Config:** contiene inicialización y configuración del scheduler.

El flujo general de una solicitud web es:

```text
Navegador
   |
   v
Spring Security
   |
   v
Controller
   |
   v
Service
   |
   v
Repository
   |
   v
JPA / Hibernate
   |
   v
Base de datos
```

El monitoreo incorpora componentes adicionales para ejecutar verificaciones HTTP y evaluar sus resultados.

La descripción arquitectónica se desarrolla en [[Proyecto Spring Boot/docs/01_Arquitectura]].

## 3. Organización del proyecto

El código principal se encuentra en:

```text
app/dashboard/src/main/java/com/dashboard/
```

Estructura resumida:

```text
com/dashboard/
├── bridge/
├── config/
├── controller/
│   ├── api/
│   └── web/
├── dto/
├── model/
├── repository/
├── security/
├── service/
└── DashboardApplication.java
```

Los recursos se encuentran en:

```text
src/main/resources/
├── application.properties
├── application-dev.properties
├── application-test.properties
├── application-windows.properties
├── static/
│   ├── css/
│   └── js/
└── templates/
```

Las pruebas están organizadas en:

```text
src/test/java/com/dashboard/
```

Esta estructura permite mantener separadas las responsabilidades y facilita localizar los componentes durante el mantenimiento.

## 4. Modelo de dominio

El sistema implementa cinco entidades persistentes.

| Entidad | Responsabilidad |
|---|---|
| Application | Configuración de aplicaciones monitoreadas |
| Execution | Registro de una ejecución |
| ExecutionResult | Resultado individual de una verificación |
| Script | Registro de scripts |
| User | Usuarios autenticados |

Las entidades principales del negocio son Application, Execution y ExecutionResult.

Relaciones JPA implementadas:

- Application posee múltiples Execution.
- Application posee múltiples ExecutionResult.
- Execution contiene múltiples ExecutionResult.
- Script puede asociarse a múltiples Execution.
- User permanece independiente para autenticación.

Las asociaciones de Execution con Application y Script son opcionales según el mapeo actual.

ExecutionResult requiere referencias a Execution y Application.

Las relaciones y atributos se documentan en [[Proyecto Spring Boot/docs/02_ModeloDominio]] y [[Proyecto Spring Boot/docs/04_DER]].

## 5. Persistencia y repositorios

El acceso a datos utiliza Spring Data JPA y Hibernate.

Repositorios implementados:

- ApplicationRepository
- ExecutionRepository
- ExecutionResultRepository
- ScriptRepository
- UserRepository

Los servicios utilizan estos repositorios para consultar, crear y actualizar registros.

La persistencia histórica permite conservar:

- Aplicaciones registradas.
- Ejecuciones manuales y automáticas.
- Resultados individuales.
- Estados y tiempos de respuesta.
- Usuarios y scripts.

### 5.1. PostgreSQL

El perfil dev utiliza PostgreSQL.

La configuración de desarrollo utiliza una base denominada dashboarddb.

Hibernate tiene configurado:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Esto permite actualizar el esquema según el mapeo JPA, aunque no reemplaza un sistema formal de migraciones versionadas.

### 5.2. H2 File

La distribución Windows utiliza:

```properties
spring.datasource.url=jdbc:h2:file:./data/dashboarddb
```

Los registros se almacenan en archivos físicos dentro de la carpeta data de la distribución.

La persistencia fue validada cerrando y reiniciando la aplicación en Windows 11.

### 5.3. H2 en memoria

El perfil test utiliza:

```properties
spring.datasource.url=jdbc:h2:mem:dashboard_test;DB_CLOSE_DELAY=-1
spring.jpa.hibernate.ddl-auto=create-drop
```

Este esquema se utiliza para pruebas y no para conservar información entre ejecuciones.

La estrategia de persistencia se amplía en [[Proyecto Spring Boot/docs/03_BaseDatos]].

## 6. Inicialización de datos

La clase DataInitializer se encuentra en:

```text
src/main/java/com/dashboard/config/DataInitializer.java
```

Implementa un CommandLineRunner para crear usuarios iniciales.

Durante el arranque:

1. Consulta si existe el usuario admin.
2. Si no existe, crea la cuenta con rol ADMIN.
3. Consulta si existe el usuario user.
4. Si no existe, crea la cuenta con rol USER.
5. Codifica las contraseñas mediante PasswordEncoder.

PasswordEncoder utiliza BCryptPasswordEncoder.

El inicializador no sobrescribe las cuentas cuando ya existen.

Este comportamiento permite conservar los usuarios registrados después de reiniciar la distribución H2 File.

Las credenciales iniciales son exclusivamente académicas. Su definición fija en el código no constituye una solución apropiada para producción.

## 7. Motor de monitoreo HTTP

El componente HealthCheckEngineService realiza verificaciones HTTP directamente desde Java.

Recibe la URL de la aplicación y el tiempo máximo de espera.

Su resultado se representa mediante HealthCheckResultDTO, que contiene:

- status
- httpStatus
- responseTimeMs
- error

El motor se utiliza desde los servicios de monitoreo manual y automático.

Esto permite monitorear aplicaciones sin depender de un agente PowerShell externo.

La integración PowerShell/IIS continúa disponible mediante API REST como modalidad complementaria.

## 8. Monitoreo manual y automático

### 8.1. Monitoreo manual

ManualMonitoringService coordina la ejecución solicitada por un usuario autorizado.

El flujo funcional comprende:

1. Seleccionar una aplicación.
2. Ejecutar la comprobación HTTP.
3. Procesar el resultado.
4. Determinar el estado.
5. Persistir la ejecución y el resultado.
6. Presentar la información al usuario.

### 8.2. Monitoreo automático

ScheduledMonitorService utiliza:

```java
@Scheduled(fixedRate = 300000)
```

El intervalo fijo es de cinco minutos.

En cada ciclo:

1. Consulta las aplicaciones activas.
2. Ejecuta una verificación HTTP por aplicación.
3. Utiliza un timeout de cinco segundos.
4. Recupera el umbral fijo.
5. Calcula el umbral dinámico.
6. Evalúa el estado mediante HealthCheckProcessor.
7. Guarda Execution y ExecutionResult.
8. Continúa con las restantes aplicaciones si ocurre un fallo individual.
9. Publica un evento al finalizar el ciclo.

### 8.3. Transacciones individuales

El scheduler utiliza TransactionTemplate y PlatformTransactionManager.

Cada aplicación se persiste dentro de una transacción individual.

Esto permite aislar los errores de persistencia entre aplicaciones y evita que un fallo individual interrumpa necesariamente todo el ciclo.

### 8.4. Activación del scheduler

SchedulingConfig utiliza:

```java
@ConditionalOnProperty(
    name = "dashboard.scheduling.enabled",
    havingValue = "true",
    matchIfMissing = true
)
```

El scheduler está habilitado por defecto y se desactiva en el perfil test mediante:

```properties
dashboard.scheduling.enabled=false
```

El intervalo de cinco minutos está definido en código y no mediante una propiedad configurable.

## 9. Reglas de negocio y patrón Bridge

El procesamiento de resultados utiliza:

- HealthCheckProcessor
- DefaultHealthCheckProcessor

HealthCheckProcessor define el contrato utilizado por los servicios consumidores.

DefaultHealthCheckProcessor implementa la evaluación de los resultados.

Los estados posibles son:

| Estado | Interpretación |
|---|---|
| ERROR | Fallo de verificación |
| WARNING | Superación del umbral fijo |
| DEGRADED | Degradación respecto del comportamiento histórico |
| OK | Verificación dentro de las condiciones esperadas |

La precedencia documentada es:

```text
ERROR > WARNING > DEGRADED > OK
```

### 9.1. Umbral fijo

Se obtiene de Application.umbralRespuestaMs.

Representa el tiempo máximo configurado para una aplicación.

### 9.2. Umbral dinámico

Se calcula utilizando resultados históricos.

La regla documentada es:

```text
Umbral dinámico = Promedio + (2 × Desvío estándar)
```

Cuando no existe un baseline válido, el monitoreo automático utiliza el umbral fijo.

### 9.3. Métricas

Los servicios analíticos permiten calcular:

- Tiempo promedio.
- Tiempo mínimo y máximo.
- Desvío estándar.
- Umbral dinámico.
- Health Score.
- Rankings de rendimiento.
- Indicadores globales.

La lógica de evaluación se mantiene separada de la ejecución HTTP y de la persistencia.

La implementación contiene elementos del patrón Bridge. No se afirma que existan múltiples jerarquías completas de procesadores.

## 10. Controladores y rutas

Los controladores se organizan en web y api.

### 10.1. Controladores web

Incluyen:

- DashboardController
- ApplicationController
- ApplicationImportController
- ExecutionController
- LoginController
- ScriptController
- UserController

Administran solicitudes de la interfaz y coordinan las operaciones mediante servicios.

### 10.2. API REST

Los endpoints identificados son:

| Método | Ruta | Función |
|---|---|---|
| POST | /healthchecks/iis | Recibir resultados externos |
| GET | /status | Consultar estado técnico |
| GET | /dashboard/events | Suscripción SSE |

La API IIS utiliza IisHealthCheckDTO y HealthCheckService.

El procesamiento externo se realiza mediante una operación transaccional.

La documentación detallada se encuentra en [[Proyecto Spring Boot/docs/06_API_REST]].

## 11. Autenticación y autorización

Spring Security implementa autenticación mediante formulario y sesiones.

La configuración se encuentra en:

```text
src/main/java/com/dashboard/security/SecurityConfig.java
```

Se distinguen los roles:

- ADMIN: administración y consulta.
- USER: consulta de información autorizada.

La configuración utiliza SecurityFilterChain.

Las contraseñas se almacenan mediante BCrypt.

### 11.1. Protección de rutas

Se restringen a ADMIN:

- Administración de usuarios.
- API IIS.
- Endpoint técnico /status.
- Formularios administrativos de aplicaciones.
- Operaciones de escritura sobre aplicaciones.

ADMIN y USER pueden acceder a las consultas autorizadas del dashboard, aplicaciones, ejecuciones y scripts.

### 11.2. CSRF

La protección CSRF permanece habilitada.

Las solicitudes de modificación deben cumplir las validaciones de seguridad correspondientes.

El endpoint IIS no constituye una API pública anónima: requiere autenticación ADMIN y cumplimiento de CSRF.

### 11.3. Manejo de acceso

La aplicación utiliza páginas de login, acceso denegado y tratamiento de errores.

La seguridad fue validada mediante pruebas JUnit y comprobaciones funcionales en Windows.

## 12. Frontend y actualización mediante SSE

La interfaz utiliza Thymeleaf, HTML, CSS y JavaScript.

Los recursos se encuentran en:

```text
src/main/resources/static/css/
src/main/resources/static/js/
src/main/resources/templates/
```

Las plantillas incluyen dashboard, aplicaciones, ejecuciones, scripts, usuarios, login y páginas de error.

Los fragmentos Thymeleaf permiten reutilizar componentes comunes.

### 12.1. Server-Sent Events

DashboardNotificationService administra conexiones SseEmitter.

La suscripción se realiza mediante:

```http
GET /dashboard/events
```

El servidor envía inicialmente un evento connected.

Cuando termina un ciclo automático, ScheduledMonitorService publica el evento monitoring-cycle-completed.

DashboardNotificationService notifica a los clientes conectados.

Características implementadas:

- Conexión SSE con timeout de 30 minutos.
- Reintento sugerido de 5 segundos.
- Registro de clientes conectados.
- Eliminación de conexiones cerradas o fallidas.
- Una notificación de finalización por ciclo automático.

La notificación permite actualizar el dashboard sin recarga manual.

## 13. Configuración de entornos

Spring Boot utiliza archivos de propiedades para separar configuraciones.

| Archivo | Finalidad |
|---|---|
| application.properties | Configuración general |
| application-dev.properties | PostgreSQL en Ubuntu |
| application-test.properties | H2 en memoria |
| application-windows.properties | H2 File en Windows |

El código fuente activa dev por defecto en application.properties.

La construcción Windows elimina la configuración de desarrollo del JAR distribuido y reemplaza la configuración general.

El launcher activa explícitamente:

```text
--spring.profiles.active=windows
```

Esto evita que la distribución académica utilice accidentalmente PostgreSQL.

No deben incorporarse credenciales reales de infraestructura en la documentación pública.

## 14. Pruebas automatizadas

El proyecto utiliza JUnit, Mockito y herramientas de prueba de Spring Boot.

Las pruebas se encuentran en:

```text
src/test/java/com/dashboard/
```

Clases verificadas:

- SecurityConfigTest
- DefaultHealthCheckProcessorTest
- DashboardApplicationTests
- ExecutionResultRepositoryTest
- ManualMonitoringServiceTest
- ScheduledMonitorServiceTest
- HealthCheckEngineServiceTest

Ejecutar desde app/dashboard:

```bash
./mvnw test
```

Resultado definitivo del 20/12/2026:

```text
Tests run: 34
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

La batería cubre seguridad, procesamiento, motor HTTP, monitoreo manual y automático, persistencia y arranque del contexto.

Las pruebas automatizadas se complementaron con validaciones funcionales en Windows 11.

## 15. Construcción y distribución Windows

El proyecto utiliza Maven Wrapper.

Compilación:

```bash
./mvnw clean package
```

Artefacto:

```text
target/dashboard-0.1.0-SNAPSHOT.jar
```

La distribución Windows se construye mediante:

```bash
./build-windows.sh
```

El script:

1. Obtiene la versión Maven.
2. Compila y ejecuta las pruebas.
3. Copia el JAR a una estructura temporal.
4. Elimina la configuración dev del JAR distribuido.
5. Verifica H2 y ausencia de SQLite.
6. Reutiliza el runtime Java Windows existente.
7. Incorpora iniciar-dashboard.bat.
8. Genera VERSION.txt.
9. Crea y verifica el ZIP.

El archivo final es:

```text
distribucion-windows/Dashboard-Monitoreo-Windows.zip
```

El script no reemplaza directamente la carpeta base de la distribución y no descarga automáticamente el JDK.

La distribución incluye Eclipse Temurin JDK 21 para Windows x64.

Se validó el arranque, la autenticación, el monitoreo y la persistencia H2 después del reinicio.

## 16. Control de versiones

El proyecto utiliza Git con repositorios remotos GitHub y GitLab.

Durante el cierre del examen final se verificaron:

- Commit 6660a08: pruebas de seguridad ADMIN/USER y CSRF.
- Commit 1209d9d: actualización del README.
- Sincronización de la rama main con ambos repositorios.
- Árbol de trabajo limpio después del commit documental.

La versión Maven se mantiene en:

```text
0.1.0-SNAPSHOT
```

El versionado de código y documentación permite mantener trazabilidad entre decisiones, implementaciones y pruebas.

## 17. Mantenimiento

Para mantener el sistema se recomienda:

1. Revisar el estado de Git antes de modificar archivos.
2. Mantener la separación entre perfiles.
3. No incluir credenciales reales en repositorios públicos.
4. Ejecutar las pruebas automatizadas después de cambios funcionales.
5. Revisar los logs cuando falle un monitoreo.
6. Mantener las reglas de negocio centralizadas.
7. Actualizar los diagramas cuando cambien entidades o relaciones.
8. Mantener el README y la documentación alineados con el código.
9. Validar el paquete Windows cuando se modifique el JAR o el launcher.
10. Realizar copias de seguridad de H2 con la aplicación detenida.

Los cambios de esquema en producción requerirían una estrategia de migraciones controladas distinta de ddl-auto=update.

## 18. Limitaciones y evolución futura

El proyecto fue desarrollado con fines académicos.

No se incluyen dentro del alcance actual:

- Despliegue corporativo productivo.
- Integración LDAP.
- Notificaciones SMTP.
- Monitoreo distribuido.
- Alta disponibilidad.
- Instalador MSI.
- Publicación automática de releases.
- Auditoría integral de seguridad.
- Pruebas de carga y rendimiento a escala.

La arquitectura permite evaluar estas posibilidades posteriormente, pero no se consideran implementadas.

## 19. Conclusiones

El Dashboard de Monitoreo de Aplicaciones presenta una implementación modular basada en Java 21, Spring Boot 4.1.1, arquitectura por capas y persistencia mediante JPA/Hibernate.

La incorporación del motor HTTP Java, el monitoreo manual y automático, las reglas de evaluación, el historial y las métricas permite realizar operaciones de negocio más allá de un CRUD tradicional.

Spring Security controla el acceso mediante roles, mientras que SSE permite comunicar las actualizaciones del monitoreo automático a los navegadores.

La separación entre PostgreSQL para desarrollo y H2 File para Windows permitió preparar una distribución autónoma, validada funcionalmente y sin necesidad de instalar previamente un entorno de desarrollo.

Las 34 pruebas JUnit aprobadas y la automatización mediante Maven Wrapper y Bash aportan evidencia del funcionamiento y reproducibilidad de la entrega académica.

## 20. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura y responsabilidades.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades del sistema.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Estrategia de persistencia.
- [[Proyecto Spring Boot/docs/04_DER]] - Relaciones JPA.
- [[05_CasosUsos]] - Interacciones y operaciones de negocio.
- [[Proyecto Spring Boot/docs/06_API_REST]] - Endpoints HTTP y SSE.
- [[Proyecto Spring Boot/docs/07_UML]] - Índice de diagramas UML.
- [[Proyecto Laravel/docs/09_ManualInstalacion]] - Instalación y ejecución.
- [[Proyecto Laravel/docs/10_DiccionarioDatos]] - Atributos y restricciones.
- [[Proyecto Laravel/docs/setup-local-dev]] - Configuración del entorno Ubuntu.
- [[20_UML_CasosUso]] - Casos de uso.
- [[21_UML_ClasesDominio]] - Clases del dominio.
- [[22_UML_Bridge]] - Patrón de diseño.
- [[23_UML_SecuenciaManual]] - Monitoreo manual.
- [[24_UML_SecuenciaAutomatica]] - Monitoreo automático.
- [[25_UML_SecuenciaExterna]] - Integración IIS.
- [[26_UML_ActividadEvaluacion]] - Evaluación de salud.
