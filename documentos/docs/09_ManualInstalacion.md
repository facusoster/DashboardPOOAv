# 09 · Manual de Instalación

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

Este documento describe los procedimientos necesarios para instalar, ejecutar y verificar el funcionamiento del Dashboard de Monitoreo de Aplicaciones, desarrollado con Java 21 y Spring Boot 4.1.1.

Se contemplan dos modalidades:

1. **Distribución académica Windows 11:** ejecución autónoma mediante un paquete ZIP que incluye Java 21, el JAR ejecutable y persistencia H2 File.

2. **Entorno de desarrollo Ubuntu Server:** ejecución desde el código fuente mediante Maven Wrapper, utilizando PostgreSQL 16.

También se documenta el procedimiento de construcción del paquete Windows desde Ubuntu y su transferencia mediante SCP.

Se prioriza la ejecución en Windows porque es la modalidad prevista para la evaluación académica.

La configuración particular de la máquina virtual utilizada durante el desarrollo se documentará en [[Proyecto Laravel/docs/setup-local-dev]].

## 1. Requisitos previos

### 1.1. Distribución Windows

| Componente | Requisito |

|---|---|

| Sistema operativo | Windows 11 x64 |

| Java | Eclipse Temurin JDK 21 incluido |

| Navegador | Navegador web moderno |

| Puerto | TCP 8080 disponible |

| Base de datos | H2 File |

| Permisos | Lectura, ejecución y escritura en la carpeta extraída |

No se requiere instalar Java, Maven, PostgreSQL, Docker, Git ni un entorno de desarrollo.

### 1.2. Entorno Ubuntu

| Componente | Configuración |

|---|---|

| Sistema operativo | Ubuntu Server |

| Java | JDK 21 |

| Framework | Spring Boot 4.1.1 |

| Construcción | Maven Wrapper |

| Base de datos | PostgreSQL 16 |

| Contenedores | Docker y Docker Compose |

| Control de versiones | Git |

| Editor | Visual Studio Code, opcional |

## 2. Obtener la distribución Windows

La distribución académica se entrega mediante:

`Dashboard-Monitoreo-Windows.zip`

Este paquete contiene:

- Aplicación Java compilada.

- Runtime Java para Windows x64.

- Lanzador BAT.

- Identificación de versión.

No es necesario clonar el repositorio ni compilar el código fuente para ejecutar el paquete.

El ZIP fue generado mediante `build-windows.sh` desde Ubuntu y validado en Windows 11 el 20/12/2026.

## 3. Instalación y ejecución en Windows 11

### 3.1. Extraer el paquete

1. Copiar el ZIP al equipo Windows.

2. Extraerlo completamente en una carpeta local con permisos de escritura.

3. Ingresar al directorio `Dashboard-Monitoreo`.

Estructura principal:

```text

Dashboard-Monitoreo/

├── dashboard.jar

├── iniciar-dashboard.bat

├── VERSION.txt

└── runtime/

    ├── bin/

    │   └── java.exe

    ├── conf/

    ├── include/

    ├── jmods/

    ├── legal/

    └── lib/

```

La carpeta `runtime` contiene el JDK Windows completo y no debe modificarse.

### 3.2. Iniciar la aplicación

Desde el Explorador de Windows, ejecutar:

`iniciar-dashboard.bat`

También puede ejecutarse desde PowerShell, ubicado dentro de la carpeta de distribución:

```powershell

.\iniciar-dashboard.bat

```

El launcher:

1. Establece la carpeta de distribución como directorio de trabajo.

2. Comprueba la existencia de Java.

3. Crea la carpeta `data` si no existe.

4. Ejecuta el JAR con el perfil `windows`.

5. Muestra los mensajes de Spring Boot.

Comando interno:

```bat

"runtime\bin\java.exe" -jar "dashboard.jar" --spring.profiles.active=windows

```

### 3.3. Verificar el inicio

Los logs deben confirmar:

```text

Starting DashboardApplication v0.1.0-SNAPSHOT

using Java 21.0.13.1

```

```text

The following 1 profile is active: "windows"

```

```text

Database JDBC URL [jdbc:h2:file:./data/dashboarddb]

```

```text

Tomcat started on port 8080 (http)

```

Finalmente debe aparecer el mensaje de inicio de `DashboardApplication`.

### 3.4. Acceso web

Abrir en el navegador:

http://localhost:8080/login

### 3.5. Usuarios de demostración

| Usuario | Rol | Finalidad |

|---|---|---|

| admin | ADMIN | Administración y monitoreo |

| user | USER | Consulta de información |

Las contraseñas académicas se proporcionan junto con la entrega.

El sistema almacena las contraseñas utilizando BCrypt.

### 3.6. Detener la aplicación

En la consola de Spring Boot:

```text

Ctrl+C

```

Esperar a que finalice el proceso.

Para reiniciar, ejecutar nuevamente `iniciar-dashboard.bat`.

## 4. Funcionamiento de la distribución Windows

### 4.1. Administración de aplicaciones

El administrador puede:

- Crear aplicaciones.

- Modificar parámetros.

- Configurar URL, criticidad y umbral.

- Activar y desactivar aplicaciones.

- Consultar resultados.

### 4.2. Monitoreo manual

El administrador puede solicitar una comprobación HTTP sobre una aplicación registrada.

El sistema utiliza `HealthCheckEngineService`, procesa el resultado mediante las reglas de negocio y registra la ejecución.

### 4.3. Monitoreo automático

Spring Scheduling ejecuta periódicamente los monitoreos de aplicaciones activas.

La implementación utiliza:

```java

@Scheduled(fixedRate = 300000)

```

La frecuencia programada es de cinco minutos.

Cada aplicación se procesa individualmente, con registro de ejecuciones y resultados.

### 4.4. Dashboard e historial

Los usuarios autorizados pueden consultar:

- Indicadores generales.

- Estados de salud.

- Health Score.

- Rankings.

- Ejecuciones históricas.

- Resultados individuales.

- Filtros y paginación.

El dashboard utiliza SSE para recibir notificaciones cuando finaliza un ciclo automático.

## 5. Persistencia H2 File

### 5.1. Configuración

Archivo de origen:

`src/main/resources/application-windows.properties`

```properties

spring.datasource.url=jdbc:h2:file:./data/dashboarddb

spring.datasource.driver-class-name=org.h2.Driver

spring.datasource.username=sa

spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=false

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect

```

### 5.2. Ubicación de los datos

El archivo principal de la base es:

```text

Dashboard-Monitoreo/data/dashboarddb.mv.db

```

La carpeta `data` se crea automáticamente durante la ejecución.

### 5.3. Persistencia entre reinicios

Durante la validación definitiva se comprobó:

1. Creación de una aplicación.

2. Ejecución de monitoreos.

3. Cierre de Spring Boot.

4. Reinicio mediante el BAT.

5. Recuperación de la información registrada.

La persistencia H2 File quedó validada funcionalmente.

### 5.4. Copia de seguridad

Para conservar la información:

1. Detener la aplicación.

2. Esperar a que finalice Java.

3. Copiar la carpeta `data` a una ubicación segura.

No eliminar la carpeta `data` si se desea conservar el historial.

No copiar la base mientras se encuentra en uso.

## 6. Verificación funcional de la instalación

La instalación se considera satisfactoria cuando:

- [ ] El launcher inicia correctamente.

- [ ] Se utiliza Java 21 incluido.

- [ ] Se activa el perfil `windows`.

- [ ] Tomcat inicia en el puerto 8080.

- [ ] H2 File establece la conexión.

- [ ] Se visualiza la pantalla de login.

- [ ] ADMIN puede iniciar sesión.

- [ ] USER puede iniciar sesión.

- [ ] Se respetan las rutas protegidas.

- [ ] Se puede crear y modificar una aplicación.

- [ ] Funciona el monitoreo manual.

- [ ] Funciona el monitoreo automático.

- [ ] El dashboard se actualiza automáticamente.

- [ ] Se pueden consultar resultados históricos.

- [ ] Los datos persisten después del reinicio.

Estas comprobaciones fueron realizadas satisfactoriamente en la distribución definitiva del 20/12/2026.

## 7. Obtener el código fuente en Ubuntu

### 7.1. Clonar el repositorio

Desde una terminal Ubuntu:

```bash

git clone https://github.com/facusoster/DashboardPOOAv.git dashboard

cd dashboard

```

Estructura principal:

```text

dashboard/

├── app/

│   └── dashboard/

│       ├── src/

│       ├── pom.xml

│       ├── mvnw

│       ├── build-windows.sh

│       └── distribucion-windows/

├── docker-compose.yml

├── docs/

└── README.md

```

Los artefactos generados y el runtime Windows pueden no estar incluidos en Git.

### 7.2. Verificar Java

```bash

java -version

```

Se requiere Java 21.

### 7.3. Verificar Maven Wrapper

```bash

cd app/dashboard

./mvnw -version

```

Maven Wrapper permite utilizar la configuración Maven del proyecto sin depender de una instalación global.

## 8. PostgreSQL mediante Docker Compose

El entorno de desarrollo utiliza PostgreSQL 16 y pgAdmin.

Archivo:

`docker-compose.yml`

### 8.1. Servicios

| Servicio | Imagen | Puerto local |

|---|---|---|

| PostgreSQL | postgres:16 | 5432 |

| pgAdmin | dpage/pgadmin4 | 5050 |

Contenedores:

```text

dashboard-postgres

dashboard-pgadmin

```

Base de datos:

`dashboarddb`

Red Docker:

`dashboard-net`

Volumen:

`postgres_data`

### 8.2. Iniciar los contenedores

Desde la raíz del repositorio:

```bash

docker compose up -d

```

### 8.3. Verificar el estado

```bash

docker compose ps

```

### 8.4. Acceder a pgAdmin

Desde el equipo Ubuntu:

http://localhost:5050

El acceso requiere las credenciales configuradas en Docker Compose.

La aplicación Spring Boot utiliza PostgreSQL mediante el puerto local 5432.

### 8.5. Persistencia PostgreSQL

El volumen `postgres_data` conserva los datos entre reinicios de contenedores.

No eliminar el volumen si se desea conservar la base.

## 9. Configuración del entorno de desarrollo

### 9.1. Perfil dev

Archivo:

`src/main/resources/application-dev.properties`

Conexión:

```properties

spring.datasource.url=jdbc:postgresql://localhost:5432/dashboarddb

```

Persistencia:

```properties

spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=true

spring.jpa.properties.hibernate.format_sql=true

spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

```

Las credenciales deben coincidir con PostgreSQL.

### 9.2. Configuración general

Archivo:

`src/main/resources/application.properties`

```properties

spring.application.name=dashboard

spring.profiles.active=dev

```

El código fuente utiliza `dev` por defecto.

El script Windows reemplaza la configuración general dentro del JAR distribuido para no activar ese perfil.

### 9.3. Perfil test

Archivo:

`src/main/resources/application-test.properties`

```properties

spring.datasource.url=jdbc:h2:mem:dashboard_test;DB_CLOSE_DELAY=-1

spring.datasource.driver-class-name=org.h2.Driver

spring.datasource.username=sa

spring.datasource.password=

spring.jpa.hibernate.ddl-auto=create-drop

spring.jpa.show-sql=false

dashboard.scheduling.enabled=false

```

Este perfil utiliza H2 en memoria y deshabilita el scheduler durante las pruebas.

## 10. Ejecución y pruebas en Ubuntu

### 10.1. Iniciar la aplicación

Desde el entorno original:

```bash

cd ~/dashboard/app/dashboard

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

```

La aplicación utiliza PostgreSQL.

Acceso:

http://localhost:8080/login

### 10.2. Detener la aplicación

Presionar:

```text

Ctrl+C

```

### 10.3. Ejecutar pruebas

```bash

./mvnw test

```

### 10.4. Compilar

```bash

./mvnw clean package

```

El comando limpia artefactos anteriores, compila Java, ejecuta pruebas y genera el JAR.

Archivo:

```text

target/dashboard-0.1.0-SNAPSHOT.jar

```

### 10.5. Resultado definitivo

Compilación del 20/12/2026:

```text

Tests run: 34, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

```

Las pruebas cubren servicios, procesamiento, repositorios, monitoreo, contexto Spring y seguridad.

## 11. Construcción Windows desde Ubuntu

Script:

`app/dashboard/build-windows.sh`

### 11.1. Requisitos

- Java y Maven Wrapper operativos.

- Código fuente del proyecto.

- Herramientas `jar`, `zip`, `unzip`, `grep` y `mktemp`.

- Runtime Windows previamente incorporado.

- Launcher `iniciar-dashboard.bat`.

- Perfil `application-windows.properties`.

El script no descarga Java ni crea el runtime desde cero.

### 11.2. Ejecución

```bash

cd ~/dashboard/app/dashboard

./build-windows.sh

```

### 11.3. Operaciones automatizadas

El script:

1. Obtiene la versión desde `pom.xml`.

2. Verifica los requisitos.

3. Ejecuta `./mvnw clean package`.

4. Ejecuta las pruebas JUnit.

5. Prepara una distribución temporal.

6. Copia el JAR generado.

7. Reutiliza el runtime Windows.

8. Incorpora el launcher BAT.

9. Elimina `application-dev.properties` del JAR distribuido.

10. Reemplaza la configuración general.

11. Verifica H2 y ausencia de SQLite.

12. Genera `VERSION.txt`.

13. Genera el ZIP.

14. Comprueba su integridad.

15. Sustituye el ZIP anterior después de superar las verificaciones.

### 11.4. Archivo generado

```text

distribucion-windows/Dashboard-Monitoreo-Windows.zip

```

El script reutiliza la carpeta base existente, pero genera el paquete definitivo mediante una estructura temporal.

### 11.5. Verificación

```bash

unzip -tq distribucion-windows/Dashboard-Monitoreo-Windows.zip

```

Para comprobar archivos principales:

```bash

unzip -l distribucion-windows/Dashboard-Monitoreo-Windows.zip | grep -E 'dashboard.jar|java.exe|iniciar-dashboard.bat|VERSION.txt'

```

La construcción definitiva superó estas verificaciones.

## 12. Transferencia de Ubuntu a Windows

El ZIP puede transferirse mediante SCP u otro medio de copia.

Durante el desarrollo se utilizó SCP mediante SSH.

### 12.1. Transferencia desde PowerShell

```powershell

scp facusoster@192.168.1.102:/home/facusoster/dashboard/app/dashboard/distribucion-windows/Dashboard-Monitoreo-Windows.zip "$env:USERPROFILE\Downloads\"

```

El comando corresponde al entorno utilizado durante el proyecto.

En otros equipos deben reemplazarse usuario, IP y ruta.

### 12.2. Destino

```text

C:\Users\<usuario>\Downloads\Dashboard-Monitoreo-Windows.zip

```

### 12.3. Ejecución

1. Extraer el ZIP en una carpeta limpia.

2. Ingresar a `Dashboard-Monitoreo`.

3. Ejecutar `iniciar-dashboard.bat`.

4. Esperar el inicio de Spring Boot.

5. Acceder a `http://localhost:8080/login`.

No se requiere recompilar en Windows.

## 13. Problemas frecuentes

### 13.1. Puerto 8080 ocupado

Desde PowerShell:

```powershell

Get-NetTCPConnection -LocalPort 8080 -State Listen

```

Identificar el proceso:

```powershell

Get-Process -Id <PID>

```

Cerrar el proceso únicamente si corresponde.

Durante una prueba inicial se detectó un conflicto asociado a Visual Studio Code.

### 13.2. Java no encontrado

El launcher puede informar:

```text

ERROR: No se encontro Java en runtime.

```

Verificar:

```text

Dashboard-Monitoreo/runtime/bin/java.exe

```

Debe extraerse la distribución completa.

### 13.3. Error de conexión H2

Verificar:

- Perfil `windows`.

- Permisos de escritura.

- Carpeta `data`.

- Ausencia de otra instancia utilizando la base.

- Integridad de `dashboarddb.mv.db`.

No eliminar la base como primera medida.

### 13.4. Error PostgreSQL

Desde Ubuntu:

```bash

docker compose ps

```

Comprobar:

- PostgreSQL iniciado.

- Puerto 5432 disponible.

- Base `dashboarddb`.

- Credenciales correctas.

- Perfil `dev`.

### 13.5. Maven Wrapper sin permisos

```bash

chmod +x mvnw

```

### 13.6. Dashboard sin actualización automática

Verificar:

- Aplicaciones activas.

- Scheduler habilitado.

- Finalización del ciclo automático.

- Conexión SSE del navegador.

- Ausencia de errores en consola.

El intervalo programado es de cinco minutos.

### 13.7. Datos no persistidos

Confirmar:

```text

jdbc:h2:file:./data/dashboarddb

```

No confundir H2 File con H2 en memoria del perfil `test`.

## 14. Actualización del proyecto

### 14.1. Revisar Git

Desde la raíz del repositorio:

```bash

git status

```

Si no existen cambios pendientes y se desea actualizar:

```bash

git pull origin main

```

No ejecutar `git pull` sin revisar previamente el estado del repositorio.

### 14.2. Ejecutar pruebas

```bash

cd app/dashboard

./mvnw test

```

### 14.3. Generar la distribución

```bash

./build-windows.sh

```

El script vuelve a compilar y genera el ZIP actualizado.

### 14.4. Actualizar Windows

1. Transferir el ZIP nuevo.

2. Extraerlo en una carpeta limpia.

3. Ejecutar el BAT.

4. Comprobar las operaciones principales.

Para conservar una base H2 anterior, detener la aplicación y verificar la compatibilidad del esquema antes de trasladarla.

No sobrescribir indiscriminadamente una distribución que contiene información importante.

## 15. Consideraciones de seguridad

### 15.1. Credenciales

El sistema utiliza usuarios académicos de demostración.

`DataInitializer` crea las cuentas iniciales solamente cuando no existen.

Las contraseñas se almacenan mediante BCrypt.

Estas credenciales no deben reutilizarse en producción.

### 15.2. Configuración de desarrollo

El perfil `dev` contiene la configuración PostgreSQL.

El script Windows elimina `application-dev.properties` del JAR distribuido y reemplaza la configuración general para evitar activar el entorno de desarrollo.

### 15.3. Seguridad web

Spring Security implementa:

- Autenticación por formulario.

- Roles ADMIN y USER.

- Restricciones de acceso.

- Protección CSRF.

- Gestión de sesiones.

### 15.4. Alcance

La distribución fue validada funcionalmente para el examen final.

No constituye un despliegue corporativo ni una auditoría integral de seguridad.

## 16. Conclusiones

El Dashboard de Monitoreo de Aplicaciones dispone de un entorno de desarrollo Ubuntu y una distribución autónoma Windows.

La separación de perfiles permite utilizar PostgreSQL durante el desarrollo y H2 File durante la evaluación académica.

El paquete Windows incorpora el JAR ejecutable, Java 21 y un launcher BAT, sin requerir instalaciones adicionales.

La automatización mediante `build-windows.sh` permite compilar, ejecutar las pruebas y generar una distribución consistente desde Ubuntu.

El proceso fue validado el 20/12/2026 con 34 pruebas JUnit aprobadas, ejecución satisfactoria en Windows 11 y persistencia de datos después del reinicio.

La documentación permite reproducir el procedimiento de desarrollo, construcción, transferencia y ejecución, distinguiendo los requisitos de cada entorno.

## 17. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.

- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos del sistema.

- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura y separación de entornos.

- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Configuración PostgreSQL y H2.

- [[Proyecto Spring Boot/docs/06_API_REST]] - Endpoints e integración externa.

- [[Proyecto Spring Boot/docs/08_ManualTecnico]] - Implementación y componentes internos.

- [[Proyecto Laravel/docs/10_DiccionarioDatos]] - Entidades y atributos persistidos.

- [[Proyecto Laravel/docs/setup-local-dev]] - Configuración específica del entorno Ubuntu.

- [[Proyecto Spring Boot/docs/07_UML]] - Diagramas y flujos del sistema.