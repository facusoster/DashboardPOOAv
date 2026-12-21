# 00 · Análisis de Requisitos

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

## 1. Introducción

El proyecto Dashboard de Monitoreo de Aplicaciones es una aplicación web desarrollada en Java 21 y Spring Boot 4.1.1, cuyo objetivo es centralizar el monitoreo de disponibilidad y rendimiento de aplicaciones y servicios web.

El sistema permite administrar aplicaciones, ejecutar verificaciones de salud (Health Checks), procesar sus resultados, calcular indicadores y conservar un historial de ejecuciones.

El monitoreo puede realizarse manualmente o de manera automática mediante un scheduler. También se conserva una API REST para recibir resultados externos, como los generados por scripts PowerShell para aplicaciones IIS.

La información se presenta mediante una interfaz web con autenticación, autorización por roles, indicadores de salud, rankings e historial. El dashboard incorpora actualización automática mediante Server-Sent Events (SSE).

El proyecto fue desarrollado como trabajo integrador de Programación Avanzada y preparado para su entrega y defensa mediante una distribución autónoma para Windows.

## 2. Problema a resolver

En entornos con múltiples aplicaciones resulta difícil obtener una visión centralizada de su estado operativo.

La información suele encontrarse dispersa entre registros de eventos, herramientas independientes, scripts de diagnóstico y verificaciones manuales.

Esta dispersión dificulta:

1. Identificar aplicaciones con problemas de disponibilidad.
2. Detectar degradaciones de rendimiento.
3. Comparar tiempos de respuesta.
4. Consultar ejecuciones anteriores.
5. Establecer prioridades según la criticidad.
6. Obtener indicadores consolidados del estado general.

El sistema desarrollado permite reunir estas operaciones en una única aplicación, con almacenamiento histórico y reglas de evaluación comunes.

## 3. Objetivo general

Desarrollar una aplicación web que permita administrar aplicaciones monitoreadas, ejecutar y recibir verificaciones de disponibilidad y rendimiento, procesar los resultados mediante reglas de negocio, almacenar ejecuciones históricas y presentar indicadores de salud en un dashboard centralizado.

## 4. Objetivos específicos

1. Administrar aplicaciones y sus parámetros de monitoreo.
2. Ejecutar Health Checks HTTP mediante un motor desarrollado en Java.
3. Permitir ejecuciones manuales de monitoreo.
4. Automatizar verificaciones mediante Spring Scheduling.
5. Recibir resultados externos mediante API REST.
6. Registrar ejecuciones y resultados individuales.
7. Calcular estados de salud mediante reglas de negocio.
8. Aplicar umbrales fijos y dinámicos.
9. Calcular métricas históricas, rankings y Health Score.
10. Implementar filtros, ordenamiento y paginación del historial.
11. Incorporar autenticación y autorización basada en roles.
12. Actualizar automáticamente el dashboard mediante SSE.
13. Persistir información utilizando Spring Data JPA e Hibernate.
14. Aplicar elementos del patrón de diseño GoF Bridge.
15. Preparar una distribución autónoma para Windows con H2 File.
16. Implementar pruebas automatizadas y documentar el sistema.

## 5. Actores

### 5.1. Usuario (USER)

Puede:

1. Iniciar y cerrar sesión.
2. Acceder al dashboard.
3. Consultar aplicaciones.
4. Consultar resultados y ejecuciones.
5. Visualizar métricas, rankings e historial.
6. Utilizar las funciones de consulta habilitadas para su rol.

No dispone de permisos administrativos para modificar los recursos protegidos.

### 5.2. Administrador (ADMIN)

Puede:

1. Realizar las operaciones de consulta del usuario.
2. Crear y modificar aplicaciones.
3. Activar y desactivar aplicaciones.
4. Configurar URL, criticidad y parámetros de monitoreo.
5. Ejecutar monitoreos manuales.
6. Administrar scripts registrados.
7. Gestionar usuarios y sus roles.
8. Acceder a las operaciones administrativas autorizadas.

### 5.3. Sistema de monitoreo

Actor interno responsable de:

1. Ejecutar verificaciones HTTP.
2. Programar ciclos automáticos de monitoreo.
3. Procesar resultados.
4. Aplicar reglas de negocio.
5. Calcular estados e indicadores.
6. Persistir ejecuciones y resultados.
7. Publicar eventos de actualización del dashboard.

### 5.4. Integración externa

Los scripts PowerShell pueden enviar resultados de monitoreo IIS mediante la API REST existente.

Esta integración complementa al motor HTTP Java y no constituye el mecanismo principal de monitoreo autónomo.

## 6. Requisitos funcionales

### 6.1. Gestión de aplicaciones

- **RF01:** El sistema debe permitir registrar aplicaciones monitoreadas.
- **RF02:** El sistema debe permitir modificar aplicaciones existentes.
- **RF03:** El sistema debe permitir activar y desactivar aplicaciones.
- **RF04:** El sistema debe permitir importar aplicaciones desde archivos JSON.
- **RF05:** El sistema debe permitir configurar parámetros de monitoreo, como URL, criticidad y umbrales.

### 6.2. Ejecución del monitoreo

- **RF06:** El sistema debe ejecutar Health Checks HTTP mediante un motor desarrollado en Java.
- **RF07:** El administrador debe poder iniciar un monitoreo manual.
- **RF08:** El sistema debe ejecutar monitoreos automáticos mediante Spring Scheduling.
- **RF09:** El sistema debe recibir resultados externos de monitoreo mediante API REST.
- **RF10:** El sistema debe registrar cada ejecución de monitoreo.
- **RF11:** El sistema debe registrar resultados individuales asociados a una ejecución.
- **RF12:** El sistema debe conservar información de estado y tiempo de respuesta.

### 6.3. Procesamiento y reglas de negocio

- **RF13:** El sistema debe determinar el estado de salud de una ejecución aplicando reglas de negocio.
- **RF14:** El sistema debe contemplar los estados OK, WARNING, DEGRADED y ERROR.
- **RF15:** El sistema debe evaluar los tiempos de respuesta mediante umbrales fijos y dinámicos.
- **RF16:** El sistema debe calcular métricas históricas por aplicación.
- **RF17:** El sistema debe calcular promedio, mínimo, máximo y desvío estándar de tiempos de respuesta.
- **RF18:** El sistema debe calcular indicadores de salud, incluyendo Health Score.
- **RF19:** El sistema debe generar rankings e indicadores consolidados.

### 6.4. Consulta y visualización

- **RF20:** El sistema debe mostrar un dashboard con información consolidada.
- **RF21:** El sistema debe permitir consultar el detalle de una aplicación.
- **RF22:** El sistema debe permitir consultar ejecuciones y resultados históricos.
- **RF23:** El sistema debe proporcionar filtros, ordenamiento y paginación para las consultas disponibles.
- **RF24:** El sistema debe actualizar automáticamente la información del dashboard mediante SSE.

### 6.5. Seguridad y usuarios

- **RF25:** El sistema debe permitir autenticación de usuarios.
- **RF26:** El sistema debe aplicar autorización basada en roles ADMIN y USER.
- **RF27:** El sistema debe restringir el acceso a operaciones administrativas.
- **RF28:** El sistema debe incorporar protección CSRF para las operaciones correspondientes.
- **RF29:** El sistema debe permitir la administración de usuarios según los permisos definidos.
- **RF30:** El sistema debe gestionar sesiones y respuestas ante accesos no autorizados.

### 6.6. Persistencia

- **RF31:** El sistema debe almacenar aplicaciones, usuarios, scripts, ejecuciones y resultados mediante una base de datos relacional.
- **RF32:** El sistema debe conservar el historial de monitoreo.
- **RF33:** El sistema debe recuperar los datos después de cerrar y reiniciar la aplicación.
- **RF34:** El sistema debe permitir utilizar PostgreSQL en desarrollo y H2 File en la distribución Windows.

## 7. Operación de negocio principal

La principal operación de negocio consiste en ejecutar una verificación de salud y determinar el estado resultante mediante reglas de evaluación.

El procesamiento contempla:

1. El resultado de disponibilidad obtenido o recibido.
2. El tiempo de respuesta.
3. El umbral fijo configurado para la aplicación.
4. El umbral dinámico calculado a partir de información histórica.
5. Las reglas de evaluación correspondientes.

Los estados contemplados son:

- **OK:** funcionamiento dentro de las condiciones esperadas.
- **WARNING:** situación que requiere atención según las reglas de evaluación.
- **DEGRADED:** degradación detectada en el funcionamiento o rendimiento.
- **ERROR:** condición de fallo de monitoreo o disponibilidad.

La asignación exacta de cada estado depende de las reglas implementadas en los servicios del sistema.

El procesamiento utiliza la interfaz `HealthCheckProcessor` y su implementación `DefaultHealthCheckProcessor`, incorporando elementos del patrón Bridge.

El resultado se persiste y queda disponible para consultas históricas, métricas y visualización en el dashboard.

## 8. Requisitos no funcionales

### 8.1. Tecnologías y arquitectura

- **RNF01:** Utilizar Java 21.
- **RNF02:** Utilizar Spring Boot 4.1.1.
- **RNF03:** Utilizar Thymeleaf, HTML, CSS y JavaScript para la interfaz web.
- **RNF04:** Organizar la aplicación mediante capas Controller, Service, Repository y Model, complementadas con DTO, configuración y seguridad.
- **RNF05:** Utilizar Spring Data JPA e Hibernate para la persistencia.
- **RNF06:** Aplicar elementos del patrón GoF Bridge para desacoplar el procesamiento de resultados.

### 8.2. Seguridad

- **RNF07:** Almacenar contraseñas mediante BCrypt.
- **RNF08:** Aplicar controles de autenticación y autorización mediante Spring Security.
- **RNF09:** Incorporar protección CSRF y restricciones de acceso según roles.

### 8.3. Persistencia y portabilidad

- **RNF10:** Utilizar PostgreSQL en el entorno de desarrollo Ubuntu.
- **RNF11:** Utilizar H2 File en la distribución Windows.
- **RNF12:** Conservar información persistida después de reiniciar la aplicación.
- **RNF13:** Permitir ejecutar la distribución Windows sin instalar previamente Java, Maven o PostgreSQL.
- **RNF14:** Incluir Java 21 para Windows x64 dentro del paquete.
- **RNF15:** Proporcionar un launcher BAT para iniciar la aplicación.

### 8.4. Calidad y mantenimiento

- **RNF16:** Utilizar Git para control de versiones.
- **RNF17:** Utilizar Maven Wrapper para la construcción.
- **RNF18:** Incorporar pruebas automatizadas mediante JUnit.
- **RNF19:** Mantener documentación técnica en Markdown.
- **RNF20:** Automatizar el empaquetado Windows mediante el script `build-windows.sh`.

No se establecen garantías de alta disponibilidad, escalabilidad empresarial ni tiempos máximos de respuesta de la propia aplicación web.

## 9. Alcance del proyecto

El alcance implementado comprende:

1. Dashboard de monitoreo.
2. Gestión de aplicaciones.
3. Gestión de scripts.
4. Gestión de usuarios y roles.
5. Motor HTTP autónomo Java.
6. Monitoreo manual.
7. Monitoreo automático.
8. Recepción de resultados externos mediante API REST.
9. Persistencia de ejecuciones y resultados.
10. Evaluación de estados mediante reglas de negocio.
11. Métricas históricas, rankings y Health Score.
12. Historial con filtros, ordenamiento y paginación.
13. Actualización automática del dashboard mediante SSE.
14. Seguridad con Spring Security.
15. Persistencia PostgreSQL y H2 File según entorno.
16. Distribución autónoma Windows.
17. Automatización de compilación y empaquetado.
18. Pruebas automatizadas y documentación académica.

## 10. Fuera de alcance

No forman parte del alcance implementado para el examen final:

1. Despliegue productivo corporativo.
2. Integración LDAP o Active Directory.
3. Alertas por correo electrónico mediante SMTP.
4. Notificaciones push externas.
5. Monitoreo distribuido mediante agentes remotos coordinados.
6. Arquitectura multitenant.
7. Alta disponibilidad y tolerancia a fallos mediante múltiples nodos.
8. Integración específica con todas las tecnologías de servidores web.
9. Instalador MSI o servicio Windows.
10. Publicación automática de versiones estables.
11. Auditoría integral de seguridad.
12. Pruebas de carga y rendimiento de nivel productivo.

La integración externa IIS mediante PowerShell y API REST sí forma parte de las capacidades desarrolladas.

## 11. Restricciones del proyecto

El proyecto se desarrolla bajo las condiciones académicas establecidas para Programación Avanzada.

Los criterios considerados para la entrega incluyen:

1. Aplicación desarrollada con Spring Boot.
2. Persistencia mediante base de datos relacional.
3. Modelo con tres o más entidades de dominio.
4. Aplicación de un patrón de diseño GoF.
5. Operaciones CRUD.
6. Operación de negocio demostrable.
7. Seguridad mediante roles.
8. Persistencia real de información.
9. Pruebas automatizadas JUnit.
10. Distribución ejecutable para Windows.
11. Perfil H2 para demostración académica.
12. Documentación técnica y defensa del proyecto.

### Restricciones operativas

- El puerto 8080 debe encontrarse disponible para la ejecución prevista.
- La distribución Windows requiere permisos de lectura y escritura en su carpeta de trabajo.
- La base H2 debe conservarse para mantener el historial entre ejecuciones.
- Las credenciales de demostración no están destinadas a entornos productivos.
- La aplicación se entrega con el runtime Java necesario para Windows x64.

## 12. Validación de requisitos

La versión final fue compilada desde el commit `6660a08`, correspondiente a la validación de permisos ADMIN/USER y CSRF.

La construcción definitiva ejecutó 34 pruebas JUnit:

```text
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

La distribución Windows fue probada con:

1. Inicio mediante launcher BAT.
2. Autenticación ADMIN y USER.
3. Protección de rutas.
4. Creación y modificación de aplicaciones.
5. Activación y desactivación.
6. Monitoreo manual y automático.
7. Actualización automática del dashboard.
8. Consulta de resultados.
9. Pantallas de error.
10. Persistencia H2 después del reinicio.

Estas pruebas validan los circuitos principales del sistema para el alcance académico, sin constituir una certificación productiva.

## 13. Conclusiones

El Dashboard de Monitoreo de Aplicaciones permite centralizar la administración, ejecución, procesamiento y consulta de verificaciones de salud de aplicaciones web.

El proyecto evolucionó desde la recepción de resultados externos hacia una solución con motor HTTP Java, scheduler automático, reglas de negocio, persistencia histórica, seguridad y actualización automática del dashboard.

La distribución Windows con Java 21 y H2 File permite demostrar el sistema sin depender del entorno de desarrollo Ubuntu.

Los requisitos documentados constituyen la base para el modelo de dominio, la arquitectura, la base de datos, los casos de uso y los diagramas UML.

## 14. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de la documentación.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura y responsabilidades de los componentes.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y relaciones del dominio.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Persistencia PostgreSQL y H2 File.
- [[05_CasosUsos]] - Actores e interacciones.
- [[Proyecto Spring Boot/docs/07_UML]] - Modelos y diagramas del sistema.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Servicios, reglas de negocio y algoritmos.
