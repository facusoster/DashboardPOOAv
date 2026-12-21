# 05 · Casos de Uso

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada (Java + Spring Boot)  
**Carrera:** Tecnicatura Superior en Análisis de Sistemas  
**Institución:** Escuela Da Vinci  
**Profesor:** Lautaro Chiappero  
**Alumno:** Facundo Soster  
**Año:** 2026  
**Versión:** 0.1.0-SNAPSHOT  
**Actualización:** 20/12/2026

## Introducción

Este documento describe los principales casos de uso del Dashboard de Monitoreo de Aplicaciones, desarrollado con Java 21 y Spring Boot 4.1.1.

Los casos de uso representan las interacciones de los usuarios y sistemas externos con las funcionalidades implementadas. Permiten relacionar los requisitos funcionales con la administración de aplicaciones, el monitoreo, la persistencia histórica, las métricas y la seguridad.

El proyecto dispone de tres modalidades de monitoreo:

- **Manual:** iniciado por un usuario autorizado.
- **Automático:** ejecutado por el scheduler de Spring.
- **Externo:** recepción de resultados JSON mediante la API REST de IIS.

La información se almacena en PostgreSQL durante el desarrollo y en H2 File para la distribución Windows.

## 1. Actores

### 1.1. Usuario (USER)

Usuario autenticado con permisos de consulta.

Puede:

- Consultar el dashboard y sus indicadores.
- Consultar aplicaciones y detalles.
- Consultar ejecuciones y resultados.
- Utilizar filtros, ordenamiento y paginación.
- Consultar métricas e historial.
- Cerrar sesión.

### 1.2. Administrador (ADMIN)

Dispone de los permisos de consulta y de las operaciones administrativas habilitadas.

Puede:

- Crear y modificar aplicaciones.
- Activar y desactivar aplicaciones.
- Importar aplicaciones mediante JSON.
- Ejecutar monitoreos manuales.
- Administrar usuarios.
- Acceder a las funciones administrativas autorizadas.

### 1.3. Sistema externo de monitoreo

Componente que envía resultados al endpoint `POST /healthchecks/iis`.

La integración desarrollada durante el proyecto utiliza scripts PowerShell para monitoreo IIS. Esta modalidad se conserva como complemento del motor HTTP Java.

### 1.4. Scheduler (disparador temporal)

Spring Scheduling inicia ciclos de monitoreo automático sin intervención manual.

No es un usuario humano. Se representa como disparador temporal de un proceso automatizado.

### 1.5. Procesos internos

El procesamiento de resultados, la evaluación de estados, el cálculo de métricas, la persistencia y la publicación de eventos SSE son responsabilidades internas del sistema.

Se documentan como casos de uso incluidos o procesos de soporte, no como actores externos independientes.

## 2. Casos de Uso Principales

### CU01 · Registrar Resultado de Monitoreo Externo

**Actor principal:** Sistema externo de monitoreo.

**Objetivo:** Recibir y registrar resultados de monitoreo enviados en formato JSON.

**Precondiciones:**
- El servicio se encuentra disponible.
- El emisor utiliza el endpoint y formato esperado.

**Flujo principal:**
1. El sistema externo ejecuta sus verificaciones.
2. Construye el payload JSON.
3. Envía la información a `POST /healthchecks/iis`.
4. El controlador recibe y valida los datos.
5. Se identifica la aplicación asociada.
6. Se procesa el resultado mediante los servicios correspondientes.
7. Se determina el estado final.
8. Se persisten la ejecución y sus resultados.
9. Se devuelve la respuesta HTTP correspondiente.

**Flujos alternativos:**
- Si los datos no cumplen las validaciones, se informa el error.
- Si no puede identificarse la aplicación, se aplica el tratamiento previsto por el servicio.
- Si ocurre un error de persistencia, no se considera completado el registro.

**Postcondición:** La información válida queda registrada para su consulta histórica.

### CU02 · Calcular Estado Final de Monitoreo

**Tipo:** Proceso interno incluido en los casos de monitoreo.

**Objetivo:** Determinar el estado final aplicando las reglas de negocio.

**Flujo principal:**
1. Recibir los resultados de una verificación.
2. Identificar la aplicación y sus parámetros.
3. Obtener el umbral fijo configurado.
4. Consultar los datos históricos disponibles.
5. Calcular el umbral dinámico cuando corresponda.
6. Evaluar errores y tiempos de respuesta.
7. Determinar el estado final.
8. Entregar el resultado para su persistencia y visualización.

**Estados:**

| Estado | Interpretación |
|---|---|
| ERROR | Fallo de verificación o resultado inválido |
| WARNING | Superación del umbral fijo |
| DEGRADED | Degradación respecto del histórico |
| OK | Resultado dentro de las condiciones esperadas |

La precedencia exacta de las reglas corresponde a la implementación del procesador.

**Postcondición:** Se obtiene un estado de salud evaluado según las reglas del sistema.

### CU03 · Consultar Dashboard General

**Actor principal:** Usuario autenticado.

**Objetivo:** Consultar una visión consolidada del estado de las aplicaciones.

**Flujo principal:**
1. El usuario inicia sesión.
2. Accede al dashboard.
3. El sistema consulta la información de aplicaciones y ejecuciones.
4. Calcula indicadores globales.
5. Presenta totales, estados, métricas y rankings.
6. El usuario analiza la información disponible.

**Indicadores contemplados:**
- Aplicaciones registradas, activas e inactivas.
- Aplicaciones sin monitoreo.
- Salud global.
- Indicadores de disponibilidad y rendimiento.
- Mejores y peores puntuaciones.
- Rankings de aplicaciones.

**Postcondición:** El usuario obtiene una visión general del monitoreo.

### CU04 · Consultar Detalle de Aplicación

**Actor principal:** Usuario autenticado.

**Objetivo:** Analizar el estado y comportamiento histórico de una aplicación.

**Flujo principal:**
1. El usuario accede al listado de aplicaciones.
2. Selecciona una aplicación.
3. El sistema recupera su configuración e historial.
4. Calcula los indicadores disponibles.
5. Presenta estado, tiempos de respuesta, umbrales y Health Score.
6. El usuario consulta los resultados.

**Flujo alternativo:** Si la aplicación no existe, se informa la situación mediante el tratamiento de errores correspondiente.

**Postcondición:** El usuario consulta la información individual de la aplicación.

### CU05 · Consultar Historial de Resultados

**Actor principal:** Usuario autenticado.

**Objetivo:** Consultar las verificaciones históricas registradas.

**Flujo principal:**
1. El usuario accede al historial o detalle de aplicación.
2. El sistema recupera ejecuciones y resultados relacionados.
3. El usuario utiliza los filtros disponibles.
4. El sistema presenta estado, código HTTP, tiempo de respuesta y errores.
5. El usuario navega por las páginas de resultados.

**Postcondición:** Se consulta la información histórica sin modificar los registros.

### CU06 · Administrar Aplicaciones

**Actor principal:** Administrador.

**Objetivo:** Mantener las aplicaciones que participan del monitoreo.

**Precondición:** Sesión autenticada con permisos ADMIN.

**Flujo principal:**
1. El administrador accede al módulo de aplicaciones.
2. Selecciona una operación de administración.
3. Crea, modifica, activa o desactiva una aplicación.
4. El sistema valida los datos.
5. Persiste los cambios.
6. Presenta el resultado de la operación.

**Flujos alternativos:**
- Campos obligatorios incompletos o inválidos.
- Identificador externo duplicado.
- Aplicación inexistente.
- Usuario sin autorización.

**Postcondición:** La configuración queda actualizada si la operación fue válida.

### CU07 · Importar Aplicaciones desde JSON

**Actor principal:** Administrador.

**Objetivo:** Incorporar aplicaciones desde un archivo JSON.

**Flujo principal:**
1. El administrador accede a la importación.
2. Selecciona el archivo JSON.
3. El sistema interpreta su contenido.
4. Valida los registros.
5. Procesa las aplicaciones admisibles.
6. Controla los identificadores duplicados según la lógica de importación.
7. Informa el resultado.

**Flujos alternativos:**
- Archivo con formato inválido.
- Datos obligatorios faltantes.
- Registros duplicados.
- Error durante la persistencia.

**Postcondición:** Se registran las aplicaciones que superan las validaciones correspondientes.

### CU08 · Consultar Ejecuciones

**Actor principal:** Usuario autenticado.

**Objetivo:** Consultar las ejecuciones almacenadas.

**Flujo principal:**
1. El usuario ingresa al módulo de ejecuciones.
2. El sistema recupera los registros persistidos.
3. Ordena cronológicamente utilizando `Execution.endTime`.
4. El usuario aplica filtros disponibles.
5. Se muestran identificador, aplicación, fechas, duración, estado y conteos.
6. El usuario navega por los resultados paginados.

**Postcondición:** Se consulta el historial consolidado de ejecuciones.

### CU09 · Calcular Indicadores de Salud

**Tipo:** Proceso interno de soporte.

**Objetivo:** Obtener indicadores analíticos a partir de los datos históricos.

**Flujo principal:**
1. Consultar resultados persistidos.
2. Calcular tiempos promedio, mínimo y máximo.
3. Calcular desvío estándar.
4. Determinar el umbral dinámico.
5. Calcular Health Score y otros indicadores.
6. Entregar la información a los servicios de presentación.

**Regla documentada de umbral dinámico:**

`Promedio + (2 × Desvío estándar)`

**Postcondición:** Las métricas calculadas quedan disponibles para las vistas y reglas de negocio.

### CU10 · Ejecutar Monitoreo Manual

**Actor principal:** Administrador.

**Objetivo:** Ejecutar una comprobación HTTP sobre una aplicación registrada.

**Precondiciones:**
- Usuario autorizado.
- Aplicación existente y habilitada para la operación.
- Configuración de monitoreo válida.

**Flujo principal:**
1. El administrador selecciona una aplicación.
2. Solicita un monitoreo manual.
3. `ManualMonitoringService` coordina la operación.
4. `HealthCheckEngineService` realiza la verificación HTTP.
5. Se procesa el resultado.
6. Se registran ejecución y resultados.
7. Se presenta el resultado al usuario.

**Flujos alternativos:**
- URL inválida o inaccesible.
- Tiempo de espera agotado.
- Error de conexión.
- Usuario no autorizado.

**Postcondición:** Se registra la verificación y queda disponible para consulta.

### CU11 · Ejecutar Monitoreo Automático

**Disparador:** Scheduler de Spring.

**Objetivo:** Ejecutar periódicamente las verificaciones configuradas.

**Precondición:** Aplicaciones habilitadas para monitoreo.

**Flujo principal:**
1. Spring Scheduling inicia un ciclo.
2. `ScheduledMonitorService` obtiene las aplicaciones correspondientes.
3. Ejecuta las comprobaciones mediante el motor HTTP.
4. Procesa los resultados.
5. Persiste las ejecuciones y resultados.
6. Registra el resumen del ciclo.
7. Publica el evento de actualización del dashboard.

**Flujo alternativo:** Si falla la verificación de una aplicación, se registra el error y el procesamiento puede continuar con las restantes.

**Postcondición:** Quedan registrados los resultados del ciclo y se informa la actualización.

### CU12 · Actualizar Dashboard Automáticamente

**Disparador:** Evento de finalización del monitoreo automático.

**Objetivo:** Reflejar nueva información sin recarga manual de la página.

**Flujo principal:**
1. Finaliza un ciclo de monitoreo.
2. El servicio publica un evento de actualización.
3. `DashboardNotificationService` procesa la notificación.
4. El canal SSE comunica el evento a los clientes conectados.
5. El navegador actualiza la información correspondiente.

**Flujo alternativo:** Si no existen clientes SSE conectados, el ciclo de monitoreo igualmente finaliza.

**Postcondición:** Los clientes conectados pueden visualizar la información actualizada.

### CU13 · Iniciar y Cerrar Sesión

**Actor principal:** Usuario o administrador.

**Objetivo:** Acceder de manera autenticada a la aplicación.

**Flujo principal:**
1. El usuario accede a la pantalla de login.
2. Ingresa sus credenciales.
3. Spring Security realiza la autenticación.
4. Se establece la sesión correspondiente.
5. Se aplican los permisos del rol ADMIN o USER.
6. El usuario accede a las funciones autorizadas.
7. Puede finalizar su sesión.

**Flujos alternativos:**
- Credenciales incorrectas.
- Acceso a una ruta sin permisos.
- Sesión no autenticada.

**Postcondición:** El acceso queda sujeto a las reglas de seguridad implementadas.

### CU14 · Administrar Usuarios

**Actor principal:** Administrador.

**Objetivo:** Gestionar los usuarios del sistema.

**Precondición:** Sesión ADMIN.

**Flujo principal:**
1. El administrador accede al módulo de usuarios.
2. Consulta los registros.
3. Realiza una operación de administración habilitada.
4. El sistema valida usuario, contraseña y rol.
5. Persiste los cambios válidos.
6. Informa el resultado.

**Reglas relevantes:**
- Nombre de usuario único.
- Roles ADMIN y USER.
- Contraseñas almacenadas mediante BCrypt.
- Protección de operaciones administrativas.

**Postcondición:** Los datos de usuario quedan actualizados cuando la operación es válida.

## 3. Caso de Uso Vinculado al Patrón Bridge

El patrón GoF Bridge participa en el procesamiento de resultados, especialmente en CU01 y CU02.

**Componentes implementados:**

- `HealthCheckProcessor`: interfaz de procesamiento.
- `DefaultHealthCheckProcessor`: implementación concreta.

La separación permite que los consumidores dependan de una interfaz y no directamente de una implementación concreta.

Las reglas de negocio consideran los resultados, tiempos de respuesta y umbrales.

El motor HTTP Java y los servicios de coordinación manual y automática son componentes distintos del procesador.

No se afirma que estén implementadas múltiples jerarquías de tecnologías o procesadores.

## 4. Casos de Uso y Requisitos del Examen Final

| Requisito | Casos de uso relacionados |
|---|---|
| Administración de entidades | CU06, CU07, CU14 |
| Operación de negocio | CU02, CU09 |
| Monitoreo autónomo | CU10, CU11 |
| Persistencia histórica | CU01, CU05, CU08, CU10, CU11 |
| Seguridad por roles | CU06, CU13, CU14 |
| Consulta de información | CU03, CU04, CU05, CU08 |
| Actualización automática | CU11, CU12 |
| Patrón GoF | CU01, CU02 |

La operación de negocio principal supera un CRUD tradicional porque evalúa resultados, aplica umbrales y utiliza información histórica para calcular indicadores.

La distribución Windows permite demostrar estos casos de uso utilizando H2 File y el runtime Java incluido.

## 5. Conclusiones

Los casos de uso representan la evolución del proyecto desde la recepción externa de resultados hacia una plataforma con monitoreo HTTP autónomo, ejecución manual y automática, persistencia histórica, reglas de negocio, seguridad y actualización mediante SSE.

Los procesos de cálculo y persistencia se mantienen separados de las interacciones de los actores, respetando la arquitectura en capas.

Los casos descritos constituyen una referencia para la documentación técnica, las pruebas y la defensa académica.

## 6. Archivos relacionados

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Componentes y flujos de la aplicación.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y conceptos de negocio.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Persistencia y datos históricos.
- [[Proyecto Spring Boot/docs/04_DER]] - Relaciones entre entidades.
- [[Proyecto Laravel/docs/06_API_REST]] - Integración externa y endpoints.
- [[Proyecto Spring Boot/docs/07_UML]] - Diagramas de clases y secuencia.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Servicios, reglas y algoritmos.
