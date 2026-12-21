# Setup del Entorno de Desarrollo

> [!info]
> **Proyecto:** Dashboard de Monitoreo de Aplicaciones  
> **Materia:** Programación Avanzada (Java + Spring Boot)  
> **Carrera:** Tecnicatura Superior en Análisis de Sistemas  
> **Institución:** Escuela Da Vinci  
> **Profesor:** Lautaro Chiappero  
> **Alumno:** Facundo Soster  
> **Año:** 2026  
> **Versión del proyecto:** `0.1.0-SNAPSHOT`  
> **Actualización:** 20/12/2026

## Introducción

Este documento registra el entorno utilizado para desarrollar, probar y empaquetar el Dashboard de Monitoreo de Aplicaciones. Describe la infraestructura, las herramientas, las rutas y las decisiones técnicas verificadas durante el proyecto.

No es un requisito reproducir exactamente esta infraestructura para ejecutar la aplicación. Para instalar y utilizar la distribución académica Windows, consultar [[Proyecto Spring Boot/docs/09_ManualInstalacion]].

Se diferencia entre **configuración utilizada y confirmada** y **comandos de verificación o mantenimiento**. Estos últimos no se presentan como una reconstrucción literal de los pasos históricos de instalación.

## 1. Entorno utilizado

| Componente | Configuración |
|---|---|
| Infraestructura | Homelab con Proxmox |
| Máquina virtual | `ubuntu-01` |
| Sistema operativo | Ubuntu Server 24.04 LTS |
| Usuario de trabajo | `facusoster` |
| Java | JDK 21 |
| Framework | Spring Boot 4.1.1 |
| Construcción | Maven Wrapper (`./mvnw`) |
| Contenedores | Docker Engine instalado directamente en Ubuntu |
| Orquestación local | Docker Compose |
| Base de datos de desarrollo | PostgreSQL 16 |
| Administración de base de datos | pgAdmin 4 |
| Cliente de desarrollo | Windows con VS Code Remote SSH y PowerShell |
| Control de versiones | Git ejecutado en Ubuntu |
| Remotos Git | GitHub y GitLab |
| Documentación | Markdown, Obsidian y Mermaid |

La máquina virtual centraliza el código fuente, la compilación y los servicios de desarrollo. Windows funciona como estación de trabajo remota y como plataforma de validación de la distribución final.

## 2. Infraestructura y rutas

La estructura utilizada es:

```text
/home/facusoster/dashboard/
├── app/
│   └── dashboard/
│       ├── src/
│       ├── pom.xml
│       ├── mvnw
│       ├── build-windows.sh
│       ├── export-project.sh
│       └── distribucion-windows/
├── docker-compose.yml
├── docs/
└── README.md
```

La ruta de trabajo habitual para el código Java es:

```bash
cd ~/dashboard/app/dashboard
```

La raíz del repositorio, utilizada para Git y Docker Compose, es:

```bash
cd ~/dashboard
```

Esta distinción evita ejecutar comandos en el directorio incorrecto.

## 3. Ubuntu Server 24.04 LTS

El desarrollo se realiza en una VM Ubuntu Server 24.04 LTS dentro del homelab con Proxmox.

Comandos de consulta del estado actual:

```bash
cat /etc/os-release
hostnamectl
```

Estos comandos permiten verificar la versión y el nombre del servidor. No modifican el sistema.

No se documenta una secuencia histórica de instalación de Ubuntu porque no se dispone de un registro completo de ese procedimiento.

## 4. Java 21 y Maven Wrapper

El proyecto compila con Java 21 y Spring Boot 4.1.1.

Verificación desde Ubuntu:

```bash
java -version
cd ~/dashboard/app/dashboard
./mvnw -version
```

El archivo `pom.xml` define las dependencias y la construcción Maven. Maven Wrapper permite ejecutar Maven sin depender de una instalación global del comando `mvn`.

Comandos habituales:

```bash
./mvnw test
./mvnw clean package
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

La compilación definitiva del 20/12/2026 completó 34 pruebas JUnit sin fallos ni errores.

## 5. Docker Engine y Docker Compose

Docker Engine se encuentra instalado directamente en Ubuntu, no mediante Docker Desktop ni Snap.

Comandos de consulta:

```bash
docker --version
docker compose version
sudo systemctl status docker
```

La configuración de servicios está declarada en `~/dashboard/docker-compose.yml`.

Para iniciar los contenedores desde la raíz del repositorio:

```bash
cd ~/dashboard
docker compose up -d
docker compose ps
```

Para detenerlos sin eliminar los volúmenes:

```bash
docker compose down
```

No utilizar `docker compose down -v` cuando se necesite conservar la base de datos.

## 6. PostgreSQL 16 y pgAdmin

El archivo Docker Compose define dos servicios:

| Servicio | Imagen | Contenedor | Puerto del host |
|---|---|---|---|
| PostgreSQL | `postgres:16` | `dashboard-postgres` | `5432` |
| pgAdmin | `dpage/pgadmin4` | `dashboard-pgadmin` | `5050` |

Configuración adicional:

- Base de datos: `dashboarddb`.
- Volumen persistente: `postgres_data`.
- Red de contenedores: `dashboard-net`.
- Política de reinicio: `always`.

La aplicación Spring Boot en Ubuntu se conecta mediante `localhost:5432`. pgAdmin se publica en `http://localhost:5050` desde el host o a través de un acceso remoto autorizado.

Las credenciales de PostgreSQL y pgAdmin están definidas en el archivo Compose del entorno académico. No se reproducen en esta documentación.

Comandos de diagnóstico:

```bash
cd ~/dashboard
docker compose ps
docker logs dashboard-postgres --tail 50
docker logs dashboard-pgadmin --tail 50
```

El volumen de PostgreSQL permite conservar la información cuando se reinician los contenedores.

## 7. Configuración de Spring Boot

Los perfiles del proyecto se encuentran en:

```text
app/dashboard/src/main/resources/
├── application.properties
├── application-dev.properties
├── application-test.properties
└── application-windows.properties
```

| Perfil | Persistencia | Esquema Hibernate | Scheduler |
|---|---|---|---|
| `dev` | PostgreSQL | `update` | Habilitado por defecto |
| `test` | H2 en memoria | `create-drop` | Deshabilitado |
| `windows` | H2 File | `update` | Habilitado por defecto |

El archivo general del código fuente establece:

```properties
spring.application.name=dashboard
spring.profiles.active=dev
```

El perfil de desarrollo utiliza:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dashboarddb
```

La configuración de credenciales debe coincidir con el servicio PostgreSQL y no debe reutilizarse para producción.

El perfil `test` utiliza H2 en memoria y `dashboard.scheduling.enabled=false`. El perfil `windows` utiliza `jdbc:h2:file:./data/dashboarddb`.

Durante el empaquetado, `build-windows.sh` elimina la configuración `dev` del JAR distribuido y prepara una configuración general sin activar el perfil de desarrollo.

## 8. Inicialización de datos

La clase `DataInitializer` utiliza `CommandLineRunner` para verificar si existen los usuarios académicos `admin` y `user`.

Si alguno no existe, lo crea con su rol correspondiente y la contraseña codificada mediante BCrypt. Si ya existe, no lo reemplaza.

La generación y actualización del esquema se gestiona mediante Hibernate según el perfil activo. No se utilizan migraciones ni seeders de Laravel.

## 9. Acceso SSH desde Windows

El desarrollo remoto se realiza desde Windows utilizando PowerShell, SSH y VS Code Remote SSH.

El servidor Ubuntu utilizado durante las pruebas fue accesible como:

```text
facusoster@192.168.1.102
```

Ejemplo de conexión desde **PowerShell en Windows**:

```powershell
ssh facusoster@192.168.1.102
```

La autenticación puede utilizar una clave SSH, según la configuración local del cliente. La dirección IP es específica del homelab y deberá adaptarse si cambia la red.

No es necesario exponer SSH a Internet para reproducir este flujo dentro de una red local.

## 10. Desarrollo remoto con Visual Studio Code

VS Code se utiliza en Windows mediante la extensión Remote SSH para editar los archivos alojados en Ubuntu.

Flujo de trabajo:

1. Establecer la conexión SSH con `ubuntu-01`.
2. Abrir la carpeta remota `/home/facusoster/dashboard`.
3. Editar código y documentación directamente en Ubuntu.
4. Ejecutar Maven, Docker y Git desde la terminal remota de Ubuntu.
5. Verificar los resultados en la consola y en el navegador cuando corresponda.

Este mecanismo evita mantener copias independientes del código fuente entre Windows y Ubuntu.

## 11. Git, GitHub y GitLab

Los comandos Git se ejecutan en Ubuntu, desde la raíz del repositorio.

```bash
cd ~/dashboard
git status
git log -1 --oneline
git remote -v
```

Los remotos utilizados son:

- `origin`: GitHub.
- `gitlab`: instancia GitLab del homelab.

Para enviar cambios confirmados:

```bash
git push origin main
git push gitlab main
```

El commit `6660a08` corresponde a la validación de seguridad y pruebas de la versión funcional. El commit `1209d9d` incorporó la actualización del README y fue sincronizado con ambos remotos.

Antes de cualquier commit o actualización, se comprueba el estado del repositorio para no sobrescribir cambios locales.

## 12. Ejecución y depuración

Desde Ubuntu, con PostgreSQL iniciado:

```bash
cd ~/dashboard/app/dashboard
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

La aplicación utiliza el puerto HTTP 8080. El acceso al navegador depende de la conectividad y configuración de red entre Windows y Ubuntu.

Para detener el proceso en la terminal:

```text
Ctrl+C
```

Las verificaciones se realizan mediante logs de Spring Boot, pruebas JUnit y pruebas funcionales de autenticación, administración y monitoreo.

## 13. Pruebas automatizadas

Desde la carpeta `app/dashboard`:

```bash
./mvnw test
```

La batería final incluye pruebas de:

- Procesamiento de resultados.
- Motor HTTP de Health Checks.
- Monitoreo manual.
- Monitoreo automático.
- Repositorios.
- Contexto Spring Boot.
- Seguridad, roles y CSRF.

Resultado final registrado:

```text
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

El perfil de pruebas utiliza H2 en memoria y deshabilita el scheduler para evitar ejecuciones periódicas durante la batería automatizada.

## 14. Construcción de la distribución Windows

La distribución se genera en Ubuntu mediante el script existente:

```bash
cd ~/dashboard/app/dashboard
./build-windows.sh
```

El script:

1. Obtiene la versión desde Maven.
2. Ejecuta `./mvnw clean package` y las pruebas.
3. Prepara una copia temporal del JAR.
4. Excluye la configuración específica de desarrollo.
5. Comprueba el perfil Windows y H2.
6. Reutiliza el runtime Java Windows y el launcher BAT existentes.
7. Genera `VERSION.txt` y el ZIP.
8. Verifica el paquete antes de sustituir el ZIP anterior.

Resultado:

```text
app/dashboard/distribucion-windows/Dashboard-Monitoreo-Windows.zip
```

El script no instala ni descarga el runtime Windows. Requiere que ya exista en la distribución base.

Para transferir el ZIP desde **PowerShell en Windows**:

```powershell
scp facusoster@192.168.1.102:/home/facusoster/dashboard/app/dashboard/distribucion-windows/Dashboard-Monitoreo-Windows.zip "$env:USERPROFILE\Downloads"
```

La instalación, ejecución y persistencia de la distribución están documentadas en [[Proyecto Spring Boot/docs/09_ManualInstalacion]].

## 15. Herramientas complementarias

- **PowerShell:** terminal de Windows, SSH y SCP.
- **VS Code Remote SSH:** edición y trabajo remoto en Ubuntu.
- **pgAdmin:** inspección de la base PostgreSQL.
- **GitHub y GitLab:** repositorios remotos del código.
- **Obsidian:** organización de la documentación Markdown.
- **Mermaid:** diagramas editables vinculados desde la wiki.

No se incorporan herramientas de Laravel, PHP, Composer, MySQL ni Docker Desktop porque no forman parte de este entorno Spring Boot.

## 16. Buenas prácticas y mantenimiento

- Trabajar sobre el repositorio de Ubuntu como fuente de código.
- Verificar `git status` antes de confirmar o actualizar cambios.
- Sincronizar los commits con GitHub y GitLab.
- Ejecutar las pruebas antes de generar una distribución final.
- No incluir bases locales, logs, artefactos compilados ni credenciales de desarrollo en commits públicos.
- Conservar los volúmenes Docker que contienen datos necesarios.
- Diferenciar el perfil `dev` del perfil `windows`.
- Mantener la documentación y los diagramas alineados con el código real.
- Utilizar el script de empaquetado existente en lugar de reconstruir manualmente la distribución.

## 17. Limitaciones y alcance

Este documento registra el entorno académico realmente utilizado. No constituye una guía de hardening de Ubuntu, Docker, PostgreSQL o SSH, ni una especificación para desplegar el Dashboard en producción.

La configuración de la red local, las credenciales y los detalles particulares de Proxmox pueden variar en otra instalación.

La distribución Windows está orientada a la evaluación académica, no a una operación corporativa de alta disponibilidad.

## 18. Consideraciones finales

El entorno de desarrollo combina una VM Ubuntu Server 24.04 LTS en Proxmox, Java 21, Spring Boot 4.1.1, Docker Engine, PostgreSQL 16 y Maven Wrapper.

El acceso remoto desde Windows mediante SSH y VS Code permitió trabajar sobre una única copia del proyecto, ejecutar las pruebas y mantener el control de versiones desde Ubuntu.

La separación entre desarrollo y distribución permitió generar un paquete autónomo Windows con Java incluido y H2 File, validado mediante pruebas funcionales y persistencia entre reinicios.

Este documento complementa el Manual Técnico y el Manual de Instalación, registrando las decisiones y herramientas del entorno específico de desarrollo.

## 19. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
- [[README]] - Presentación general del proyecto.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos del sistema.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura y separación de entornos.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - PostgreSQL, H2 y persistencia.
- [[Proyecto Spring Boot/docs/08_ManualTecnico]] - Implementación y componentes internos.
- [[Proyecto Spring Boot/docs/09_ManualInstalacion]] - Instalación y ejecución en Windows y Ubuntu.
- [[Proyecto Spring Boot/docs/10_DiccionarioDatos]] - Tablas, campos y restricciones.
- [[Proyecto Spring Boot/docs/07_UML]] - Índice de diagramas UML.
