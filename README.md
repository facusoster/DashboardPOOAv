# Dashboard de Monitoreo de Aplicaciones

Proyecto académico desarrollado para la materia **Programación Avanzada**, de la Tecnicatura Superior en Análisis de Sistemas de la Escuela Da Vinci.

## Información académica

- **Alumno:** Facundo Soster
- **Profesor:** Lautaro Chiappero
- **Comisión:** ACN3AV
- **Año:** 2026
- **Versión:** 0.1.0-SNAPSHOT
- **Java:** 21
- **Spring Boot:** 4.1.1

## 1. Descripción

Dashboard web desarrollado con Java y Spring Boot para administrar, monitorear y consultar el estado de aplicaciones y servicios.

El sistema permite registrar aplicaciones, configurar parámetros de monitoreo, ejecutar Health Checks y almacenar los resultados para su posterior análisis.

Durante el desarrollo se evolucionó desde un modelo basado principalmente en resultados externos enviados por scripts PowerShell hacia un sistema que también dispone de un motor HTTP autónomo desarrollado en Java.

El monitoreo puede ejecutarse manualmente o de manera automática mediante un scheduler.

Los resultados son procesados aplicando reglas de negocio para determinar estados de salud, calcular indicadores y mantener un historial de ejecuciones.

La información se presenta mediante una interfaz web con autenticación, administración de aplicaciones, métricas, rankings y actualización automática del dashboard.

## 2. Funcionalidades principales

### Administración de aplicaciones

- Registro de aplicaciones monitoreadas.
- Modificación de parámetros de configuración.
- Activación y desactivación de aplicaciones.
- Configuración de URL de monitoreo.
- Definición de criticidad y umbrales.
- Consulta de aplicaciones y sus resultados.

### Monitoreo

- Motor HTTP autónomo desarrollado en Java.
- Ejecución manual de Health Checks.
- Monitoreo automático mediante Spring Scheduling.
- Procesamiento de resultados de monitoreo.
- Evaluación de estados mediante reglas de negocio.
- Registro de tiempos de respuesta.
- Persistencia de ejecuciones y resultados.
- Integración con resultados externos mediante API REST.

### Análisis y visualización

- Dashboard con indicadores generales.
- Estados de salud OK, WARNING, DEGRADED y ERROR.
- Evaluación mediante umbrales fijos y dinámicos.
- Cálculo de indicadores y Health Score.
- Promedios y desvío estándar.
- Rankings de aplicaciones.
- Historial de ejecuciones.
- Filtros, ordenamiento y paginación.
- Actualización automática mediante Server-Sent Events (SSE).

### Seguridad

- Autenticación mediante Spring Security.
- Roles ADMIN y USER.
- Restricciones de acceso según permisos.
- Protección CSRF.
- Gestión de sesiones.
- Páginas de error y acceso denegado.

## 3. Tecnologías utilizadas

### Backend

- Java 21
- Spring Boot 4.1.1
- Spring MVC
- Spring Data JPA
- Hibernate ORM
- Spring Security
- Spring Scheduling
- Maven Wrapper
- Lombok

### Frontend

- Thymeleaf
- HTML
- CSS
- JavaScript
- Server-Sent Events (SSE)

### Persistencia

- PostgreSQL para desarrollo en Ubuntu.
- H2 File para la distribución Windows.

### Herramientas e infraestructura

- Ubuntu Server
- Windows 11 x64
- Docker y Docker Compose
- PowerShell
- Git
- Maven Wrapper
- Eclipse Temurin JDK 21

### Pruebas

- JUnit
- Spring Boot Test
- Mockito
- Maven Surefire

## 4. Arquitectura

La aplicación utiliza una arquitectura organizada en capas, con separación entre la interfaz, la lógica de negocio y el acceso a datos.

### Componentes principales

- **Controller:** recibe solicitudes HTTP de la interfaz web y peticiones REST.
- **Service:** implementa la lógica de negocio y coordina los monitoreos.
- **Repository:** gestiona la persistencia mediante Spring Data JPA.
- **Model:** representa las entidades del dominio.
- **DTO:** define las estructuras utilizadas para intercambiar información.
- **Bridge:** contiene la interfaz HealthCheckProcessor y su implementación DefaultHealthCheckProcessor.
- **Security:** implementa autenticación, autorización y restricciones de acceso.

### Flujo principal de monitoreo

1. Una aplicación registrada es seleccionada para monitoreo manual o automático.
2. El servicio correspondiente solicita la ejecución del Health Check.
3. El motor HTTP Java realiza la comprobación.
4. Los resultados se procesan mediante los servicios y reglas de negocio.
5. Se registra la ejecución y sus resultados.
6. El dashboard permite consultar el estado, los indicadores y el historial.
7. Los eventos SSE permiten actualizar la información presentada sin recargar manualmente la página.

### Integración externa

El proyecto conserva la integración de resultados externos mediante API REST, utilizada durante etapas anteriores con scripts PowerShell para aplicaciones IIS.

Esta integración complementa al motor HTTP Java y no constituye el único mecanismo de monitoreo.

## 5. Patrón de diseño Bridge

El proyecto incorpora elementos del patrón Bridge para separar el procesamiento de resultados de monitoreo.

Se implementaron:

- Interfaz `HealthCheckProcessor`.
- Implementación `DefaultHealthCheckProcessor`.
- Inyección de dependencias mediante la interfaz.

Esta separación permite desacoplar parte de la lógica de procesamiento y facilitar futuras extensiones.

La abstracción completa de tecnologías monitoreadas y su conexión con distintos procesadores queda planteada como una evolución arquitectónica.

No se considera implementada una integración específica para todas las tecnologías posibles.

## 6. Reglas de negocio e indicadores

Los resultados de monitoreo se evalúan mediante reglas que permiten interpretar la disponibilidad y el rendimiento de las aplicaciones.

El sistema contempla:

- Estados OK, WARNING, DEGRADED y ERROR.
- Umbrales fijos y dinámicos.
- Criticidad de las aplicaciones.
- Tiempos de respuesta.
- Promedios.
- Desvío estándar.
- Health Score.
- Rankings e indicadores generales.

El historial permite analizar las ejecuciones registradas y consultar resultados mediante filtros, ordenamiento y paginación.

## 7. Entornos de ejecución

El proyecto dispone de dos configuraciones principales.

| Componente | Desarrollo | Distribución Windows |
|---|---|---|
| Sistema operativo | Ubuntu Server | Windows 11 x64 |
| Java | Java 21 | JDK 21 incluido |
| Spring Boot | 4.1.1 | 4.1.1 |
| Base de datos | PostgreSQL | H2 File |
| Perfil | dev | windows |
| Construcción | Maven Wrapper | JAR precompilado |
| Inicio | Maven / Java | iniciar-dashboard.bat |

Ambos entornos utilizan el mismo proyecto Java y sus reglas de negocio.

La distribución Windows está destinada a facilitar la ejecución y evaluación académica sin instalar un entorno de desarrollo.

## 8. Ejecución en Windows

### 8.1. Requisitos

- Windows 11 x64.
- Navegador web.
- Puerto 8080 disponible.
- Permisos para ejecutar la aplicación y escribir archivos en su carpeta.

No es necesario instalar Java, Maven, PostgreSQL ni Docker.

### 8.2. Preparación

1. Obtener el archivo `Dashboard-Monitoreo-Windows.zip`.
2. Extraerlo en una carpeta local.
3. Ingresar a la carpeta `Dashboard-Monitoreo`.

Estructura principal:

```text
Dashboard-Monitoreo/
├── dashboard.jar
├── iniciar-dashboard.bat
├── VERSION.txt
└── runtime/
    ├── bin/
    │   └── java.exe
    ├── conf/
    ├── legal/
    └── lib/
```

El paquete incluye el JDK completo para Windows x64.

### 8.3. Iniciar la aplicación

Ejecutar:

```bat
iniciar-dashboard.bat
```

También puede iniciarse desde PowerShell, ubicado en la carpeta de distribución:

```powershell
.\iniciar-dashboard.bat
```

El launcher:

1. Comprueba que exista Java dentro del paquete.
2. Prepara la carpeta `data`.
3. Ejecuta el JAR con el perfil `windows`.
4. Muestra los mensajes de Spring Boot en consola.

Esperar a que la aplicación termine de iniciar.

Abrir en el navegador:

http://localhost:8080/login

### 8.4. Usuarios de demostración

| Usuario | Rol |
|---|---|
| admin | ADMIN |
| user | USER |

Utilizar las contraseñas de demostración proporcionadas junto con la entrega académica.

Las contraseñas se almacenan mediante BCrypt.

Estas cuentas están destinadas exclusivamente al entorno académico y no deben utilizarse como mecanismo de autenticación para producción.

### 8.5. Detener la aplicación

En la consola donde se ejecuta Spring Boot:

```text
Ctrl+C
```

Esperar a que finalice el proceso.

Para volver a iniciar, ejecutar nuevamente `iniciar-dashboard.bat`.

### 8.6. Persistencia de información

La distribución utiliza H2 File.

Configuración:

```properties
spring.datasource.url=jdbc:h2:file:./data/dashboarddb
```

La base de datos se almacena en la carpeta `data` de la distribución.

Archivo principal:

```text
data/dashboarddb.mv.db
```

Los datos permanecen disponibles después de cerrar y volver a iniciar la aplicación.

**Importante:** no eliminar la carpeta `data` si se desea conservar la información registrada.

Si se necesita realizar una copia de seguridad, detener previamente la aplicación y conservar los archivos de la base de datos.

### 8.7. Consideraciones

- Si el puerto 8080 está ocupado, deberá liberarse antes de iniciar.
- No ejecutar dos instancias sobre la misma base H2 local.
- Mantener juntos el JAR, el launcher y la carpeta runtime.
- No modificar ni eliminar archivos del runtime incluido.
- Extraer el paquete en una ubicación donde el usuario tenga permisos de escritura.

## 9. Ejecución en Ubuntu

Este procedimiento corresponde al entorno de desarrollo.

### 9.1. Requisitos

- Ubuntu con Java 21.
- Docker Engine y Docker Compose, para la configuración PostgreSQL utilizada en el proyecto.
- Maven Wrapper incluido en el repositorio.
- Configuración de conexión PostgreSQL correspondiente al entorno.

### 9.2. Preparar el entorno

Desde la raíz del repositorio:

```bash
docker compose up -d
```

Ingresar al proyecto:

```bash
cd app/dashboard
```

### 9.3. Ejecutar la aplicación

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

El perfil `dev` utiliza la configuración PostgreSQL.

La aplicación queda disponible en:

http://localhost:8080/login

### 9.4. Configuración

Los archivos de configuración principales son:

```text
src/main/resources/application.properties
src/main/resources/application-dev.properties
src/main/resources/application-windows.properties
```

- `application.properties`: configuración general.
- `application-dev.properties`: configuración del entorno Ubuntu y PostgreSQL.
- `application-windows.properties`: configuración de Windows y H2 File.

No publicar contraseñas reales ni información sensible de los entornos de desarrollo.

## 10. API REST

El proyecto conserva endpoints para recibir resultados externos de monitoreo.

### Recepción de resultados IIS

```http
POST /healthchecks/iis
```

Permite recibir información de monitoreo en formato JSON para su procesamiento.

### Estado del servicio

```http
GET /status
```

Endpoint destinado a consultar el estado del servicio.

Estos endpoints corresponden a la integración externa y no reemplazan al motor HTTP autónomo utilizado por el monitoreo manual y automático.

El acceso efectivo a los endpoints está sujeto a la configuración de seguridad de la aplicación.

## 11. Construcción del proyecto

Desde Ubuntu, dentro de `app/dashboard`:

```bash
./mvnw clean package
```

Este comando compila el proyecto, ejecuta las pruebas automatizadas y genera el artefacto JAR.

Artefacto:

```text
target/dashboard-0.1.0-SNAPSHOT.jar
```

## 12. Construcción de la distribución Windows

La distribución se genera desde Ubuntu utilizando el script existente:

```text
app/dashboard/build-windows.sh
```

Ejecutar desde `app/dashboard`:

```bash
./build-windows.sh
```

El script:

1. Obtiene la versión del proyecto desde Maven.
2. Compila el código y ejecuta las pruebas.
3. Prepara el JAR destinado a Windows.
4. Excluye la configuración específica de desarrollo.
5. Verifica las dependencias y configuración H2.
6. Reutiliza el runtime Windows y el launcher existentes.
7. Genera `VERSION.txt`.
8. Construye y verifica el archivo ZIP.

Resultado:

```text
distribucion-windows/Dashboard-Monitoreo-Windows.zip
```

El script requiere que la distribución base ya contenga el runtime Java para Windows y el launcher BAT.

No descarga automáticamente Java ni crea una distribución desde cero.

La carpeta base se utiliza como origen de los archivos necesarios. El ZIP final se genera utilizando una estructura temporal.

## 13. Pruebas automatizadas

Las pruebas se ejecutan mediante Maven Wrapper:

```bash
./mvnw test
```

También se ejecutan durante:

```bash
./mvnw clean package
```

La batería incluye pruebas de:

- Procesamiento de resultados de monitoreo.
- Motor de Health Checks.
- Monitoreo manual.
- Scheduler automático.
- Persistencia y repositorios.
- Contexto de aplicación.
- Configuración de seguridad, roles y CSRF.

### Resultado definitivo

Fecha: 20/12/2026.
# Dashboard de Monitoreo de Aplicaciones

Proyecto académico desarrollado para la materia **Programación Avanzada**, de la Tecnicatura Superior en Análisis de Sistemas de la Escuela Da Vinci.

## Información académica

- **Alumno:** Facundo Soster
- **Profesor:** Lautaro Chiappero
- **Comisión:** ACN3AV
- **Año:** 2026
- **Versión:** 0.1.0-SNAPSHOT
- **Java:** 21
- **Spring Boot:** 4.1.1

## 1. Descripción

Dashboard web desarrollado con Java y Spring Boot para administrar, monitorear y consultar el estado de aplicaciones y servicios.

El sistema permite registrar aplicaciones, configurar parámetros de monitoreo, ejecutar Health Checks y almacenar los resultados para su posterior análisis.

Durante el desarrollo se evolucionó desde un modelo basado principalmente en resultados externos enviados por scripts PowerShell hacia un sistema que también dispone de un motor HTTP autónomo desarrollado en Java.

El monitoreo puede ejecutarse manualmente o de manera automática mediante un scheduler.

Los resultados son procesados aplicando reglas de negocio para determinar estados de salud, calcular indicadores y mantener un historial de ejecuciones.

La información se presenta mediante una interfaz web con autenticación, administración de aplicaciones, métricas, rankings y actualización automática del dashboard.

## 2. Funcionalidades principales

### Administración de aplicaciones

- Registro de aplicaciones monitoreadas.
- Modificación de parámetros de configuración.
- Activación y desactivación de aplicaciones.
- Configuración de URL de monitoreo.
- Definición de criticidad y umbrales.
- Consulta de aplicaciones y sus resultados.

### Monitoreo

- Motor HTTP autónomo desarrollado en Java.
- Ejecución manual de Health Checks.
- Monitoreo automático mediante Spring Scheduling.
- Procesamiento de resultados de monitoreo.
- Evaluación de estados mediante reglas de negocio.
- Registro de tiempos de respuesta.
- Persistencia de ejecuciones y resultados.
- Integración con resultados externos mediante API REST.

### Análisis y visualización

- Dashboard con indicadores generales.
- Estados de salud OK, WARNING, DEGRADED y ERROR.
- Evaluación mediante umbrales fijos y dinámicos.
- Cálculo de indicadores y Health Score.
- Promedios y desvío estándar.
- Rankings de aplicaciones.
- Historial de ejecuciones.
- Filtros, ordenamiento y paginación.
- Actualización automática mediante Server-Sent Events (SSE).

### Seguridad

- Autenticación mediante Spring Security.
- Roles ADMIN y USER.
- Restricciones de acceso según permisos.
- Protección CSRF.
- Gestión de sesiones.
- Páginas de error y acceso denegado.

## 3. Tecnologías utilizadas

### Backend

- Java 21
- Spring Boot 4.1.1
- Spring MVC
- Spring Data JPA
- Hibernate ORM
- Spring Security
- Spring Scheduling
- Maven Wrapper
- Lombok

### Frontend

- Thymeleaf
- HTML
- CSS
- JavaScript
- Server-Sent Events (SSE)

### Persistencia

- PostgreSQL para desarrollo en Ubuntu.
- H2 File para la distribución Windows.

### Herramientas e infraestructura

- Ubuntu Server
- Windows 11 x64
- Docker y Docker Compose
- PowerShell
- Git
- Maven Wrapper
- Eclipse Temurin JDK 21

### Pruebas

- JUnit
- Spring Boot Test
- Mockito
- Maven Surefire

## 4. Arquitectura

La aplicación utiliza una arquitectura organizada en capas, con separación entre la interfaz, la lógica de negocio y el acceso a datos.

### Componentes principales

- **Controller:** recibe solicitudes HTTP de la interfaz web y peticiones REST.
- **Service:** implementa la lógica de negocio y coordina los monitoreos.
- **Repository:** gestiona la persistencia mediante Spring Data JPA.
- **Model:** representa las entidades del dominio.
- **DTO:** define las estructuras utilizadas para intercambiar información.
- **Bridge:** contiene la interfaz `HealthCheckProcessor` y su implementación `DefaultHealthCheckProcessor`.
- **Security:** implementa autenticación, autorización y restricciones de acceso.

### Flujo principal de monitoreo

1. Una aplicación registrada es seleccionada para monitoreo manual o automático.
2. El servicio correspondiente solicita la ejecución del Health Check.
3. El motor HTTP Java realiza la comprobación.
4. Los resultados se procesan mediante los servicios y reglas de negocio.
5. Se registra la ejecución y sus resultados.
6. El dashboard permite consultar el estado, los indicadores y el historial.
7. Al finalizar los ciclos automáticos, los eventos SSE permiten actualizar la información presentada sin recargar manualmente la página.

### Integración externa

El proyecto conserva la integración de resultados externos mediante API REST, utilizada durante etapas anteriores con scripts PowerShell para aplicaciones IIS.

Esta integración complementa al motor HTTP Java y no constituye el único mecanismo de monitoreo.

**Diagramas relacionados:** [Arquitectura por capas](diagramas/01_ArquitecturaCapas.md), [Componentes](diagramas/02_Componentes.md) y [Deployment](diagramas/03_Deployment.md).

## 5. Patrón de diseño Bridge

El proyecto incorpora una separación de responsabilidades inspirada en Bridge para desacoplar el procesamiento de los resultados del servicio que coordina el monitoreo.

Se implementaron:

- Interfaz `HealthCheckProcessor`, que declara `calculateFinalStatus(...)`.
- Implementación `DefaultHealthCheckProcessor`, que aplica las validaciones, los umbrales y las prioridades de negocio.
- Inyección de dependencias mediante la interfaz, utilizando Spring y constructores.

El contrato se utiliza en los tres mecanismos de procesamiento:

| Mecanismo | Servicio coordinador | Origen del resultado |
|---|---|---|
| Manual | `ManualMonitoringService` | Motor HTTP Java |
| Automático | `ScheduledMonitorService` | Motor HTTP Java |
| Externo | `HealthCheckService` | JSON recibido mediante API REST |

Los servicios de monitoreo manual y automático adaptan `HealthCheckResultDTO` al formato de entrada de `HealthCheckProcessor`. La integración externa utiliza directamente `IisHealthCheckDTO`.

**Alcance real:** se implementó desacoplamiento por interfaz, inyección de dependencias y delegación del procesamiento. No se afirma que exista una implementación completa del Bridge GoF con dos jerarquías independientes de abstracciones e implementaciones, ni procesadores específicos para todas las tecnologías posibles.

Para la explicación detallada y la defensa académica, consultar [22_UML_Bridge.md](diagramas/22_UML_Bridge.md).

## 6. Reglas de negocio e indicadores

El sistema diferencia dos niveles de estado:

- **Resultado técnico:** `OK` o `FAIL`, obtenido de la verificación.
- **Estado de negocio:** `OK`, `WARNING`, `DEGRADED` o `ERROR`, calculado por el procesador.

La evaluación aplica esta prioridad:

1. **ERROR:** algún resultado técnico es `FAIL`.
2. **WARNING:** sin `FAIL`, algún tiempo supera el umbral fijo.
3. **DEGRADED:** sin estados de mayor prioridad, algún tiempo supera el umbral dinámico.
4. **OK:** resultados correctos sin superar umbrales.

Los resultados inválidos pueden producir `IllegalArgumentException`; no equivalen automáticamente al estado de negocio `ERROR`.

El sistema también contempla criticidad, tiempos de respuesta, promedios, desvío estándar, Health Score, rankings e indicadores generales. El historial permite consultar resultados mediante filtros, ordenamiento y paginación.

Ver [Actividad de evaluación](diagramas/26_UML_ActividadEvaluacion.md).

## 7. Entornos de ejecución

El proyecto dispone de dos configuraciones principales.

| Componente | Desarrollo | Distribución Windows |
|---|---|---|
| Sistema operativo | Ubuntu Server | Windows 11 x64 |
| Java | Java 21 | JDK 21 incluido |
| Spring Boot | 4.1.1 | 4.1.1 |
| Base de datos | PostgreSQL | H2 File |
| Perfil | `dev` | `windows` |
| Construcción | Maven Wrapper | JAR precompilado |
| Inicio | Maven / Java | `iniciar-dashboard.bat` |

Ambos entornos utilizan el mismo proyecto Java y sus reglas de negocio. La distribución Windows está destinada a facilitar la ejecución y evaluación académica sin instalar un entorno de desarrollo.

## 8. Ejecución en Windows

### 8.1. Requisitos

- Windows 11 x64.
- Navegador web.
- Puerto 8080 disponible.
- Permisos para ejecutar la aplicación y escribir archivos en su carpeta.

No es necesario instalar Java, Maven, PostgreSQL ni Docker.

### 8.2. Preparación

1. Obtener el archivo `Dashboard-Monitoreo-Windows.zip`.
2. Extraerlo en una carpeta local.
3. Ingresar a la carpeta `Dashboard-Monitoreo`.

Estructura principal:

```text
Dashboard-Monitoreo/
├── dashboard.jar
├── iniciar-dashboard.bat
├── VERSION.txt
└── runtime/
    ├── bin/
    │   └── java.exe
    ├── conf/
    ├── legal/
    └── lib/
```

El paquete incluye el JDK completo para Windows x64.

### 8.3. Iniciar la aplicación

Ejecutar `iniciar-dashboard.bat` o, desde PowerShell ubicado en la carpeta de distribución:

```powershell
.\iniciar-dashboard.bat
```

El launcher:

1. Comprueba que exista Java dentro del paquete.
2. Prepara la carpeta `data`.
3. Ejecuta el JAR con el perfil `windows`.
4. Muestra los mensajes de Spring Boot en consola.

Esperar a que la aplicación termine de iniciar. Abrir `http://localhost:8080/login` en el navegador.

### 8.4. Usuarios de demostración

| Usuario | Rol |
|---|---|
| admin | ADMIN |
| user | USER |

Utilizar las contraseñas de demostración proporcionadas junto con la entrega académica. Las contraseñas se almacenan mediante BCrypt.

Estas cuentas están destinadas exclusivamente al entorno académico y no deben utilizarse como mecanismo de autenticación para producción.

### 8.5. Detener la aplicación

En la consola donde se ejecuta Spring Boot, presionar `Ctrl+C` y esperar a que finalice el proceso. Para volver a iniciar, ejecutar nuevamente `iniciar-dashboard.bat`.

### 8.6. Persistencia de información

La distribución utiliza H2 File:

```properties
spring.datasource.url=jdbc:h2:file:./data/dashboarddb
```

Archivo principal: `data/dashboarddb.mv.db`.

Los datos permanecen disponibles después de cerrar y volver a iniciar la aplicación.

**Importante:** no eliminar la carpeta `data` si se desea conservar la información registrada. Para realizar una copia de seguridad, detener previamente la aplicación y conservar los archivos de la base de datos.

### 8.7. Consideraciones

- Si el puerto 8080 está ocupado, deberá liberarse antes de iniciar.
- No ejecutar dos instancias sobre la misma base H2 local.
- Mantener juntos el JAR, el launcher y la carpeta `runtime`.
- No modificar ni eliminar archivos del runtime incluido.
- Extraer el paquete en una ubicación donde el usuario tenga permisos de escritura.

## 9. Ejecución en Ubuntu

Este procedimiento corresponde al entorno de desarrollo.

### 9.1. Requisitos

- Ubuntu con Java 21.
- Docker Engine y Docker Compose para PostgreSQL.
- Maven Wrapper incluido en el repositorio.
- Configuración de conexión PostgreSQL correspondiente al entorno.

### 9.2. Preparar el entorno

Desde la raíz del repositorio:

```bash
docker compose up -d
cd app/dashboard
```

### 9.3. Ejecutar la aplicación

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

El perfil `dev` utiliza PostgreSQL. Si el navegador está en el mismo servidor, el acceso es `http://localhost:8080/login`; desde otro equipo debe usarse la dirección accesible del servidor.

### 9.4. Configuración

Archivos principales:

```text
src/main/resources/application.properties
src/main/resources/application-dev.properties
src/main/resources/application-windows.properties
```

- `application.properties`: configuración general.
- `application-dev.properties`: Ubuntu y PostgreSQL.
- `application-windows.properties`: Windows y H2 File.

No publicar contraseñas reales ni información sensible de los entornos de desarrollo.

## 10. API REST

El proyecto conserva endpoints para recibir resultados externos de monitoreo.

### Recepción de resultados IIS

```http
POST /healthchecks/iis
```

Recibe resultados JSON externos para su procesamiento. En la configuración de seguridad revisada, requiere rol `ADMIN` y está sujeto a los controles de Spring Security, incluido CSRF según corresponda.

### Estado del servicio

```http
GET /status
```

Endpoint de estado técnico, restringido a `ADMIN` en la configuración revisada.

Estos endpoints no reemplazan al motor HTTP autónomo utilizado por el monitoreo manual y automático.

## 11. Construcción del proyecto

Desde Ubuntu, dentro de `app/dashboard`:

```bash
./mvnw clean package
```

Este comando compila el proyecto, ejecuta las pruebas automatizadas y genera el artefacto JAR.

```text
target/dashboard-0.1.0-SNAPSHOT.jar
```

## 12. Construcción de la distribución Windows

La distribución se genera desde Ubuntu utilizando `app/dashboard/build-windows.sh`.

Desde `app/dashboard`:

```bash
./build-windows.sh
```

El script:

1. Obtiene la versión del proyecto desde Maven.
2. Compila el código y ejecuta las pruebas.
3. Prepara el JAR destinado a Windows.
4. Excluye la configuración específica de desarrollo.
5. Verifica las dependencias y configuración H2.
6. Reutiliza el runtime Windows y el launcher existentes.
7. Genera `VERSION.txt`.
8. Construye y verifica el archivo ZIP.

Resultado:

```text
distribucion-windows/Dashboard-Monitoreo-Windows.zip
```

El script requiere que la distribución base ya contenga el runtime Java para Windows y el launcher BAT. No descarga automáticamente Java ni crea una distribución desde cero. La carpeta base se utiliza como origen de los archivos necesarios; el ZIP final se genera mediante una estructura temporal.

## 13. Pruebas automatizadas

Las pruebas se ejecutan mediante Maven Wrapper:

```bash
./mvnw test
```

También se ejecutan durante `./mvnw clean package`.

La batería incluye pruebas de:

- Procesamiento de resultados de monitoreo.
- Motor de Health Checks.
- Monitoreo manual.
- Scheduler automático.
- Persistencia y repositorios.
- Contexto de aplicación.
- Configuración de seguridad, roles y CSRF.

### Última validación registrada en la entrega

**Fecha:** 20/12/2026.  
**Commit validado:** `6660a08`.

```text
Tests run: 34
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Este es el resultado documentado para ese commit; no implica que se hayan ejecutado nuevamente las pruebas después de las actualizaciones de documentación.

## 14. Validación funcional en Windows

El paquete definitivo fue probado en Windows 11 x64. Se verificaron satisfactoriamente:

- Inicio mediante `iniciar-dashboard.bat`.
- Ejecución con Java 21 incluido y perfil `windows`.
- Conexión H2 File e inicio de Tomcat en el puerto 8080.
- Redirección a login y autenticación ADMIN/USER.
- Protección de rutas.
- Creación, modificación, activación y desactivación de aplicaciones.
- Monitoreo manual y automático.
- Actualización automática del dashboard.
- Consulta de resultados y pantallas de error.
- Persistencia de datos después del reinicio.

La distribución se considera validada para el alcance de la entrega académica. Estas pruebas no constituyen una certificación de funcionamiento en producción ni una auditoría integral de seguridad.

## 15. Estructura del proyecto

```text
DashboardPOOAv/
├── app/
│   ├── dashboard/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/dashboard/
│   │   │   │   │   ├── bridge/
│   │   │   │   │   ├── config/
│   │   │   │   │   ├── controller/
│   │   │   │   │   │   ├── api/
│   │   │   │   │   │   └── web/
│   │   │   │   │   ├── dto/
│   │   │   │   │   ├── model/
│   │   │   │   │   ├── repository/
│   │   │   │   │   ├── security/
│   │   │   │   │   └── service/
│   │   │   │   └── resources/
│   │   │   │       ├── application.properties
│   │   │   │       ├── application-dev.properties
│   │   │   │       ├── application-test.properties
│   │   │   │       ├── application-windows.properties
│   │   │   │       ├── static/
│   │   │   │       │   ├── css/
│   │   │   │       │   └── js/
│   │   │   │       └── templates/
│   │   │   └── test/java/com/dashboard/
│   │   ├── distribucion-windows/
│   │   │   ├── Dashboard-Monitoreo/
│   │   │   │   ├── dashboard.jar
│   │   │   │   ├── iniciar-dashboard.bat
│   │   │   │   └── runtime/
│   │   │   └── Dashboard-Monitoreo-Windows.zip
│   │   ├── build-windows.sh
│   │   ├── export-project.sh
│   │   ├── Dockerfile
│   │   ├── mvnw
│   │   ├── mvnw.cmd
│   │   └── pom.xml
│   └── dashboard.zip
├── docs/
│   ├── HOME.md
│   ├── 00_AnalisisRequisitos.md
│   ├── 01_Arquitectura.md
│   ├── 02_ModeloDominio.md
│   ├── 03_BaseDatos.md
│   ├── 04_DER.md
│   ├── 05_CasosUsos.md
│   └── 07_UML.md
├── diagramas/
│   ├── 01_ArquitecturaCapas.md
│   ├── 02_Componentes.md
│   ├── 03_Deployment.md
│   ├── 10_DER.md
│   ├── 11_ModeloDominio.md
│   ├── 20_UML_CasosUso.md
│   ├── 21_UML_ClasesDominio.md
│   ├── 22_UML_Bridge.md
│   ├── 23_UML_SecuenciaManual.md
│   ├── 24_UML_SecuenciaAutomatica.md
│   ├── 25_UML_SecuenciaExterna.md
│   └── 26_UML_ActividadEvaluacion.md
├── docker-compose.yml
└── README.md
```

La estructura muestra los componentes principales y los documentos de diagramas preparados para la entrega. Se omiten los archivos compilados de `target/`, bases locales, logs y archivos internos del JDK para facilitar la lectura. La distribución generada y los archivos temporales pueden excluirse del control de versiones.

## 16. Limitaciones y alcance

El proyecto fue desarrollado con fines académicos. La distribución Windows permite ejecutar y demostrar las funcionalidades principales sin preparar un entorno de desarrollo.

No se incluyen dentro del alcance actual:

- Despliegue productivo corporativo.
- Integración LDAP.
- Notificaciones SMTP.
- Monitoreo distribuido.
- Instalador MSI.
- Publicación automatizada de releases.
- Auditoría integral de seguridad.
- Optimización avanzada de rendimiento.

Estas posibilidades podrán evaluarse como evoluciones futuras.

## 17. Documentación complementaria

El punto de entrada de la documentación técnica es **[HOME](docs/HOME.md)**.

### Diagramas de arquitectura y dominio

| Documento | Contenido |
|---|---|
| [01 - Arquitectura por capas](diagramas/01_ArquitecturaCapas.md) | Organización Spring MVC y capas. |
| [02 - Componentes](diagramas/02_Componentes.md) | Módulos y dependencias principales. |
| [03 - Deployment](diagramas/03_Deployment.md) | Ejecución en Ubuntu y Windows. |
| [10 - DER](diagramas/10_DER.md) | Modelo lógico persistente. |
| [11 - Modelo de dominio](diagramas/11_ModeloDominio.md) | Conceptos y relaciones funcionales. |

### Diagramas UML

| Documento | Contenido |
|---|---|
| [20 - Casos de uso](diagramas/20_UML_CasosUso.md) | Actores y funcionalidades. |
| [21 - Clases de dominio](diagramas/21_UML_ClasesDominio.md) | Clases y asociaciones documentadas. |
| [22 - Bridge](diagramas/22_UML_Bridge.md) | Contrato, implementación real y defensa del patrón. |
| [23 - Secuencia manual](diagramas/23_UML_SecuenciaManual.md) | Ejecución manual y persistencia. |
| [24 - Secuencia automática](diagramas/24_UML_SecuenciaAutomatica.md) | Scheduler, transacciones y SSE. |
| [25 - Secuencia externa](diagramas/25_UML_SecuenciaExterna.md) | Recepción JSON mediante REST. |
| [26 - Actividad de evaluación](diagramas/26_UML_ActividadEvaluacion.md) | Validaciones, umbrales y estados. |

El repositorio también contiene documentación de requisitos, arquitectura, base de datos, casos de uso y UML en `docs/`. El README resume la ejecución y las funcionalidades; los documentos enlazados desarrollan las decisiones y los diagramas con mayor detalle.

## 18. Repositorio

**Código fuente:** [DashboardPOOAv en GitHub](https://github.com/facusoster/DashboardPOOAv)

**Proyecto académico - Programación Avanzada - Escuela Da Vinci - 2026.**

```text
Tests run: 34
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Commit validado:

```text
6660a08
```

## 14. Validación funcional en Windows

El paquete definitivo fue probado en Windows 11 x64.

Se verificaron satisfactoriamente:

- Inicio mediante `iniciar-dashboard.bat`.
- Ejecución con Java 21 incluido.
- Activación del perfil `windows`.
- Conexión H2 File.
- Inicio de Tomcat en el puerto 8080.
- Redirección a la pantalla de login.
- Autenticación ADMIN y USER.
- Protección de rutas.
- Creación y modificación de aplicaciones.
- Activación y desactivación de aplicaciones.
- Monitoreo manual.
- Monitoreo automático.
- Actualización automática del dashboard.
- Consulta de resultados.
- Pantallas de error.
- Persistencia de datos después del reinicio.

La distribución se considera validada para el alcance de la entrega académica.

Estas pruebas no constituyen una certificación de funcionamiento en producción ni una auditoría integral de seguridad.



## 15. Estructura del proyecto

```text
DashboardPOOAv/
├── app/
│   ├── dashboard/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/dashboard/
│   │   │   │   │   ├── bridge/
│   │   │   │   │   ├── config/
│   │   │   │   │   ├── controller/
│   │   │   │   │   │   ├── api/
│   │   │   │   │   │   └── web/
│   │   │   │   │   ├── dto/
│   │   │   │   │   ├── model/
│   │   │   │   │   ├── repository/
│   │   │   │   │   ├── security/
│   │   │   │   │   └── service/
│   │   │   │   └── resources/
│   │   │   │       ├── application.properties
│   │   │   │       ├── application-dev.properties
│   │   │   │       ├── application-test.properties
│   │   │   │       ├── application-windows.properties
│   │   │   │       ├── static/
│   │   │   │       │   ├── css/
│   │   │   │       │   └── js/
│   │   │   │       └── templates/
│   │   │   └── test/java/com/dashboard/
│   │   ├── distribucion-windows/
│   │   │   ├── Dashboard-Monitoreo/
│   │   │   │   ├── dashboard.jar
│   │   │   │   ├── iniciar-dashboard.bat
│   │   │   │   └── runtime/
│   │   │   └── Dashboard-Monitoreo-Windows.zip
│   │   ├── build-windows.sh
│   │   ├── export-project.sh
│   │   ├── Dockerfile
│   │   ├── mvnw
│   │   ├── mvnw.cmd
│   │   └── pom.xml
│   └── dashboard.zip
├── docs/
│   ├── 00_AnalisisRequisitos.md
│   ├── 01_Arquitectura.md
│   ├── 02_ModeloDominio.md
│   ├── 03_BaseDatos.md
│   ├── 04_DER.md
│   ├── 05_CasosUsos.md
│   └── 07_UML.md
├── docker-compose.yml
└── README.md
```

La estructura muestra los componentes principales. Se omiten los archivos compilados de `target/`, bases de datos locales, logs y archivos internos del JDK para facilitar su lectura.

La distribución generada, los archivos temporales y las bases locales pueden excluirse del control de versiones.

## 16. Limitaciones y alcance

El proyecto fue desarrollado con fines académicos.

La distribución Windows permite ejecutar y demostrar las funcionalidades principales sin preparar un entorno de desarrollo.

No se incluyen dentro del alcance actual:

- Despliegue productivo corporativo.
- Integración LDAP.
- Notificaciones SMTP.
- Monitoreo distribuido.
- Instalador MSI.
- Publicación automatizada de releases.
- Auditoría integral de seguridad.
- Optimización avanzada de rendimiento.

Estas posibilidades podrán evaluarse como evoluciones futuras.

## 17. Documentación complementaria

La documentación del proyecto incluye:

- Registro de hitos de desarrollo.
- Descripción técnica del sistema.
- Diagramas de arquitectura y modelo de dominio.
- Algoritmos utilizados.
- Material de presentación y defensa académica.

El README resume las funcionalidades y los procedimientos principales de ejecución.

Para consultar decisiones arquitectónicas, evolución del proyecto y validaciones detalladas, utilizar la documentación técnica complementaria.

## 18. Repositorio

Código fuente:

https://github.com/facusoster/DashboardPOOAv

**Proyecto académico - Programación Avanzada - Escuela Da Vinci - 2026.**