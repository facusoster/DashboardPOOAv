# 01 · Arquitectura

## Información general

> [!info]
> - **Proyecto:** Dashboard de Monitoreo de Aplicaciones
> - **Materia:** Programación Avanzada (Java + Spring Boot)
> - **Carrera:** Tecnicatura Superior en Análisis de Sistemas
> - **Institución:** Escuela Da Vinci
> - **Profesor:** Lautaro Chiappero
> - **Alumno:** Facundo Soster
> - **Año:** 2026
> - **Versión:** 0.1.0-SNAPSHOT
> - **Tecnologías principales:** Java 21 y Spring Boot 4.1.1
> - **Estado:** Arquitectura implementada y validada para el examen final
> 

## 1. Introducción

Este documento describe la arquitectura del Dashboard de Monitoreo de Aplicaciones, desarrollado en Java 21 y Spring Boot 4.1.1.

La solución utiliza una arquitectura MVC organizada en capas, con separación entre presentación, lógica de negocio, procesamiento de monitoreos, persistencia y componentes transversales.

El sistema permite administrar aplicaciones, ejecutar verificaciones HTTP manuales y automáticas, recibir resultados externos mediante API REST, calcular estados e indicadores de salud, almacenar ejecuciones históricas y presentar información consolidada en una interfaz web.

La arquitectura fue evolucionando durante la cursada. El monitoreo externo mediante PowerShell, utilizado durante el segundo parcial, se complementó con un motor HTTP autónomo desarrollado en Java.

Para la entrega final se incorporaron seguridad por roles, actualización del dashboard mediante SSE y una distribución Windows con Java incluido y persistencia H2 File.

El diseño prioriza claridad, separación de responsabilidades, mantenibilidad y cumplimiento de los objetivos académicos.

## 2. Objetivos arquitectónicos

Los principales objetivos son:

1. Separar responsabilidades entre presentación, servicios, dominio y persistencia.
2. Centralizar las reglas de negocio en servicios especializados.
3. Evitar que los controladores implementen directamente la lógica de monitoreo.
4. Desacoplar el procesamiento de resultados mediante interfaces.
5. Permitir el monitoreo manual y automático utilizando componentes compartidos.
6. Conservar el historial de ejecuciones y resultados.
7. Facilitar las pruebas automatizadas de componentes.
8. Incorporar autenticación, autorización y protección CSRF.
9. Mantener independencia entre la lógica de negocio y la base de datos seleccionada.
10. Permitir la ejecución en Ubuntu y Windows mediante perfiles de configuración.
11. Actualizar la interfaz sin recargas completas mediante SSE.
12. Mantener posibilidades de extensión sin incorporar complejidad innecesaria al alcance actual.

## 3. Estilo arquitectónico

El sistema utiliza Spring MVC y una organización multicapa.

Flujo general de solicitudes web:

```text
Navegador web
      |
      v
Spring Security
      |
      v
Controllers Web
      |
      v
Services
      |
      v
Repositories
      |
      v
Spring Data JPA / Hibernate
      |
      v
Base de datos
```

Los DTO transportan información entre componentes y las entidades JPA representan el modelo persistente.

El monitoreo incorpora además procesos iniciados por servicios internos, sin necesidad de una solicitud HTTP del navegador.

Por lo tanto, no todas las operaciones comienzan en un controlador web.

### 3.1. Modalidades de monitoreo

El sistema contempla tres vías:

- **Manual:** una acción del usuario solicita ejecutar un Health Check.
- **Automática:** Spring Scheduling inicia periódicamente un ciclo de monitoreo.
- **Externa:** una API REST recibe resultados generados por herramientas como PowerShell.

Estas modalidades comparten componentes de negocio y persistencia, aunque sus puntos de entrada son diferentes.

## 4. Arquitectura por capas

### 4.1. Capa de presentación

Ubicación principal:

`src/main/java/com/dashboard/controller/`

#### Controladores web

- `ApplicationController`
- `ApplicationImportController`
- `DashboardController`
- `DashboardSseController`
- `ExecutionController`
- `LoginController`
- `ScriptController`
- `UserController`

Responsabilidades:

1. Recibir solicitudes web.
2. Interpretar y validar parámetros de entrada.
3. Invocar servicios de aplicación.
4. Preparar datos para las vistas.
5. Gestionar navegación y respuestas HTTP.
6. Exponer el mecanismo de actualización del dashboard mediante SSE.

#### Controladores API

Ubicación:

`controller/api/`

- `IisHealthCheckController`
- `StatusController`

Estos componentes permiten la recepción de resultados externos y la consulta del estado del servicio.

#### Vistas

Ubicación:

`src/main/resources/templates/`

Se utiliza Thymeleaf junto con HTML, CSS y JavaScript.

Las vistas principales incluyen:

- Dashboard.
- Aplicaciones y detalle.
- Formularios e importación.
- Historial de ejecuciones.
- Scripts.
- Usuarios.
- Login.
- Páginas de error 403, 404 y 500.

Los recursos estáticos se organizan en:

```text
static/
├── css/
│   ├── base.css
│   ├── components.css
│   └── tokens.css
└── js/
    └── app.js
```

### 4.2. Capa de servicios

Ubicación:

`src/main/java/com/dashboard/service/`

Servicios implementados:

| Servicio | Responsabilidad principal |
|---|---|
| `ApplicationService` | Administración de aplicaciones |
| `ApplicationImportService` | Importación de aplicaciones |
| `ApplicationHealthService` | Evaluación de salud por aplicación |
| `DashboardHealthService` | Indicadores y métricas consolidadas |
| `DashboardNotificationService` | Notificaciones de actualización del dashboard |
| `ExecutionService` | Gestión de ejecuciones |
| `ExecutionResultService` | Gestión de resultados |
| `HealthCheckService` | Procesamiento de resultados de monitoreo |
| `HealthCheckEngineService` | Ejecución de verificaciones HTTP desde Java |
| `ManualMonitoringService` | Coordinación del monitoreo manual |
| `ScheduledMonitorService` | Coordinación del monitoreo automático |
| `ScriptService` | Gestión de scripts |
| `UserService` | Gestión de usuarios |

La capa de servicios concentra la lógica funcional y coordina el uso de repositorios, entidades y procesadores.

El motor HTTP ejecuta comprobaciones, mientras que la evaluación del estado de salud y la persistencia se resuelven mediante los componentes correspondientes.

### 4.3. Capa de persistencia

Ubicación:

`src/main/java/com/dashboard/repository/`

Repositorios:

- `ApplicationRepository`
- `ExecutionRepository`
- `ExecutionResultRepository`
- `ScriptRepository`
- `UserRepository`

Se utiliza Spring Data JPA con Hibernate.

Responsabilidades:

1. Acceder a los datos persistidos.
2. Registrar y recuperar entidades.
3. Ejecutar consultas.
4. Obtener información histórica.
5. Facilitar filtros, ordenamiento y paginación.

Las consultas de historial permiten organizar los resultados cronológicamente, utilizando `Execution.endTime` como referencia para el ordenamiento de ejecuciones.

### 4.4. Capa de dominio

Ubicación:

`src/main/java/com/dashboard/model/`

Entidades:

- `Application`
- `Execution`
- `ExecutionResult`
- `Script`
- `User`

Enumeraciones:

- `ExecutionStatus`
- `Role`

Las entidades representan las aplicaciones registradas, las ejecuciones de monitoreo, sus resultados y los componentes de administración del sistema.

Las relaciones y atributos se documentan en [[Proyecto Spring Boot/docs/02_ModeloDominio]], [[Proyecto Spring Boot/docs/03_BaseDatos]] y [[Proyecto Spring Boot/docs/04_DER]].

### 4.5. Componentes transversales e infraestructura

El proyecto utiliza:

- Spring Boot 4.1.1.
- Spring Security.
- Spring Data JPA y Hibernate.
- Spring Scheduling.
- Maven Wrapper.
- Configuración mediante perfiles Spring.
- JUnit y Mockito.
- Server-Sent Events.

Componentes de configuración:

```text
config/
├── DataInitializer.java
└── SchedulingConfig.java

security/
├── CustomUserDetailsService.java
└── SecurityConfig.java
```

`DataInitializer` prepara los usuarios iniciales de demostración, comprobando su existencia antes de insertarlos.

`SchedulingConfig` forma parte de la configuración de ejecución programada.

`SecurityConfig` centraliza las reglas de seguridad web y `CustomUserDetailsService` participa en la autenticación.

El patrón Bridge se documenta por separado como una decisión de diseño del procesamiento, no como una capa de infraestructura independiente.

## 5. Patrón de diseño aplicado: Bridge

El proyecto incorpora componentes propios orientados al patrón GoF Bridge para desacoplar el procesamiento de resultados de monitoreo de sus consumidores.

Ubicación:

`src/main/java/com/dashboard/bridge/`

Componentes:

- `HealthCheckProcessor`: interfaz de procesamiento.
- `DefaultHealthCheckProcessor`: implementación concreta.

Los servicios consumidores pueden utilizar la interfaz en lugar de depender directamente de una implementación.

### 5.1. Responsabilidades del procesamiento

El procesador participa en la evaluación de resultados y en la aplicación de reglas de negocio relacionadas con:

- Estado reportado por el monitoreo.
- Tiempo de respuesta.
- Umbrales configurados.
- Referencias históricas y umbrales dinámicos.
- Determinación del estado final.

Los estados contemplados son:

- `OK`
- `WARNING`
- `DEGRADED`
- `ERROR`

### 5.2. Beneficios

- Menor acoplamiento entre consumidores y procesadores.
- Posibilidad de incorporar implementaciones alternativas.
- Mayor facilidad para realizar pruebas aisladas.
- Separación entre coordinación de monitoreos y procesamiento de resultados.

### 5.3. Alcance real

Actualmente existe una interfaz y una implementación concreta utilizadas mediante inyección de dependencias.

La separación está implementada y probada, pero no debe confundirse con una arquitectura completa de múltiples abstracciones y familias de implementadores.

La incorporación de nuevas estrategias o tecnologías específicas constituye una posible evolución.

## 6. Flujos principales de procesamiento

### 6.1. Monitoreo manual

```text
Usuario autorizado
        |
        v
Solicitud desde interfaz web
        |
        v
Controller
        |
        v
ManualMonitoringService
        |
        v
HealthCheckEngineService
        |
        v
Verificación HTTP
        |
        v
Procesamiento y reglas de negocio
        |
        v
Persistencia de ejecución y resultados
        |
        v
Consulta en dashboard e historial
```

El usuario solicita una comprobación de una aplicación registrada.

El motor HTTP ejecuta el Health Check y los componentes de negocio registran e interpretan los resultados.

### 6.2. Monitoreo automático

```text
Spring Scheduling
        |
        v
ScheduledMonitorService
        |
        v
Aplicaciones habilitadas
        |
        v
HealthCheckEngineService
        |
        v
Procesamiento y persistencia
        |
        v
DashboardNotificationService
        |
        v
Evento SSE
        |
        v
Dashboard actualizado
```

El scheduler permite ejecutar monitoreos sin intervención del usuario.

La lógica contempla la continuidad del ciclo cuando una aplicación individual falla.

Al finalizar el ciclo se publica un evento para actualizar la información del dashboard.

### 6.3. Recepción de resultados externos

```text
Script PowerShell / cliente externo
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
        v
Procesamiento de resultados
        |
        v
Persistencia
        |
        v
Dashboard e historial
```

Esta integración se conserva como una modalidad complementaria.

PowerShell no es una dependencia obligatoria para ejecutar el monitoreo HTTP autónomo.

### 6.4. Procesamiento de resultados

Las operaciones de monitoreo contemplan:

1. Identificación de la aplicación.
2. Obtención o recepción de resultados.
3. Evaluación de tiempos y estados.
4. Aplicación de reglas de negocio.
5. Registro de la ejecución.
6. Registro de resultados asociados.
7. Consulta histórica y cálculo de indicadores.

## 7. Arquitectura de métricas

El sistema utiliza la información histórica almacenada para generar indicadores de disponibilidad y rendimiento.

### 7.1. Métricas contempladas

- Tiempo promedio de respuesta.
- Tiempo mínimo.
- Tiempo máximo.
- Desvío estándar.
- Umbral dinámico.
- Health Score.
- Indicadores consolidados.
- Rankings de aplicaciones.

### 7.2. Umbrales

Se contemplan umbrales fijos configurados para cada aplicación y umbrales dinámicos derivados de información histórica.

La expresión documentada para el umbral dinámico es:

```text
Umbral dinámico = Promedio + (2 × Desvío estándar)
```

La aplicación de esta referencia depende de las reglas de negocio y de la información histórica disponible.

El cálculo de indicadores y la determinación del estado de salud no deben confundirse con la ejecución HTTP: son responsabilidades funcionales diferentes.

### 7.3. Health Score

El Health Score representa una evaluación resumida de la salud de una aplicación a partir de los resultados y reglas implementadas.

Su cálculo y los algoritmos asociados deben mantenerse documentados conforme a la implementación efectiva, sin atribuir fórmulas no verificadas.

## 8. Dashboard y actualización automática

El dashboard presenta información generada por los servicios analíticos.

Indicadores contemplados:

1. Aplicaciones registradas.
2. Aplicaciones activas.
3. Aplicaciones inactivas.
4. Aplicaciones sin monitoreo.
5. Salud global.
6. Mejores puntuaciones.
7. Peores puntuaciones.
8. Mejor rendimiento.
9. Peor rendimiento.

También se presentan métricas individuales e información histórica.

### 8.1. Server-Sent Events

La actualización automática utiliza SSE.

Componentes relacionados:

- `DashboardSseController`
- `DashboardNotificationService`
- JavaScript del frontend.

SSE permite que el servidor envíe eventos al navegador mediante una conexión HTTP persistente.

El cliente puede actualizar los datos visibles cuando recibe una notificación, sin recargar manualmente toda la página.

Este mecanismo fue comprobado funcionalmente después de ciclos de monitoreo automático en Windows.

No se implementa como una comunicación WebSocket bidireccional.

## 9. Seguridad

La seguridad está implementada mediante Spring Security.

Componentes:

- `SecurityConfig`
- `CustomUserDetailsService`
- `DataInitializer`
- Entidades `User` y `Role`

### 9.1. Autenticación

Los usuarios acceden mediante un formulario de login.

Las contraseñas se almacenan mediante BCrypt.

Se dispone de usuarios iniciales de demostración, creados si todavía no existen.

### 9.2. Autorización

Se contemplan dos roles:

**USER**

- Consultar dashboard.
- Consultar aplicaciones.
- Consultar ejecuciones e historial.
- Acceder a las funcionalidades de consulta autorizadas.

**ADMIN**

- Realizar operaciones de consulta.
- Administrar aplicaciones.
- Gestionar usuarios.
- Ejecutar las operaciones administrativas habilitadas.

Las restricciones se aplican mediante la configuración de seguridad y los controles correspondientes.

### 9.3. Protección CSRF y pruebas

El sistema utiliza protección CSRF para las operaciones que corresponden.

La batería final incluye seis pruebas en `SecurityConfigTest` y un total de 34 pruebas JUnit aprobadas.

En Windows se comprobaron los accesos ADMIN y USER, la protección de rutas y las páginas de error.

Las credenciales de demostración están destinadas al ámbito académico y no constituyen un mecanismo de aprovisionamiento para producción.

## 10. Persistencia y entornos

La persistencia utiliza Spring Data JPA y Hibernate.

Las entidades persistentes principales son:

- `Application`
- `Execution`
- `ExecutionResult`
- `Script`
- `User`

### 10.1. Entorno de desarrollo

- Sistema operativo: Ubuntu Server.
- Base de datos: PostgreSQL.
- Perfil Spring: `dev`.
- Construcción: Maven Wrapper.

Configuración:

`application-dev.properties`

### 10.2. Distribución Windows

- Sistema operativo: Windows 11 x64.
- Base de datos: H2 File.
- Perfil Spring: `windows`.
- Java: Eclipse Temurin JDK 21 incluido.
- Ejecución: `iniciar-dashboard.bat`.

Configuración H2:

```properties
spring.datasource.url=jdbc:h2:file:./data/dashboarddb
```

El almacenamiento se realiza mediante un archivo local dentro de la carpeta `data` de la distribución.

Se comprobó la conservación de los datos después de cerrar y reiniciar la aplicación.

### 10.3. Perfil de pruebas

El proyecto dispone de:

`application-test.properties`

Durante las pruebas de integración se utiliza H2 en memoria, separado de las bases persistentes de desarrollo y distribución.

### 10.4. Distribución y construcción

La construcción Windows se automatiza mediante:

`app/dashboard/build-windows.sh`

El script:

1. Obtiene la versión Maven.
2. Compila el proyecto.
3. Ejecuta las pruebas.
4. Prepara una copia del JAR.
5. Elimina la configuración de desarrollo de esa copia.
6. Verifica H2 y dependencias.
7. Reutiliza el runtime Java y launcher existentes.
8. Genera el ZIP de distribución.

El paquete final incorpora:

```text
Dashboard-Monitoreo/
├── dashboard.jar
├── iniciar-dashboard.bat
├── VERSION.txt
└── runtime/
```

La carpeta `data` se genera durante la ejecución.

La distribución no necesita Maven, PostgreSQL ni una instalación previa de Java.

## 11. Evolución del proyecto y alcance futuro

### 11.1. Funcionalidades ya incorporadas

Durante la preparación del examen final se completaron:

1. Motor HTTP autónomo Java.
2. Monitoreo manual.
3. Scheduler automático.
4. Procesamiento de resultados.
5. Métricas históricas.
6. Health Score y rankings.
7. Seguridad ADMIN/USER y CSRF.
8. Historial con filtros y paginación.
9. Actualización automática mediante SSE.
10. Persistencia H2 File.
11. Distribución Windows autónoma.
12. Automatización de empaquetado.
13. Batería de 34 pruebas JUnit aprobadas.

Estas capacidades ya no deben presentarse como futuras.

### 11.2. Posibles extensiones

Fuera del alcance actual quedan:

- Despliegue corporativo mediante WAR y Tomcat externo.
- Autenticación LDAP.
- Notificaciones SMTP.
- Monitoreo distribuido.
- Nuevas implementaciones de procesadores.
- Instalador Windows.
- Publicación automatizada de versiones.
- Alta disponibilidad.
- Auditoría integral de seguridad.
- Optimización avanzada de rendimiento.

Estas posibilidades requerirían nuevas decisiones de diseño y pruebas.

## 12. Conclusiones

El Dashboard de Monitoreo de Aplicaciones utiliza una arquitectura MVC organizada en capas, con responsabilidades diferenciadas entre presentación, servicios, dominio y persistencia.

La evolución del proyecto permitió incorporar un motor HTTP autónomo, monitoreo manual y automático, procesamiento de resultados, métricas históricas, seguridad y actualización automática del dashboard.

El uso de interfaces para el procesamiento reduce el acoplamiento entre los servicios consumidores y la implementación concreta.

La separación de perfiles permite utilizar PostgreSQL durante el desarrollo en Ubuntu y H2 File en la distribución académica Windows, conservando el mismo proyecto Java.

La distribución final fue compilada y validada sobre el commit `6660a08`, con 34 pruebas JUnit aprobadas y funcionamiento comprobado en Windows 11, incluida la persistencia después del reinicio.

La arquitectura se considera implementada y funcional para el alcance académico definido. Las posibles extensiones empresariales quedan fuera del examen final.

## 13. Archivos relacionados

- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales, no funcionales y alcance.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y relaciones del negocio.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Persistencia PostgreSQL y H2.
- [[Proyecto Spring Boot/docs/04_DER]] - Modelo entidad-relación.
- [[05_CasosUsos]] - Actores e interacciones.
- [[Proyecto Laravel/docs/06_API_REST]] - Integraciones HTTP externas.
- [[Proyecto Spring Boot/docs/07_UML]] - Representación de clases y secuencias.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Servicios, componentes y funcionamiento interno.
- [[Proyecto Laravel/docs/09_ManualInstalacion]] - Ejecución y distribución.
- [[Proyecto Laravel/docs/10_DiccionarioDatos]] - Atributos y estructuras persistentes.
- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
