# 07 · UML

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
> 

## Introducción

Este documento describe la organización de los diagramas UML del proyecto Dashboard de Monitoreo de Aplicaciones, desarrollado con Java 21 y Spring Boot 4.1.1.

Los diagramas permiten representar la estructura estática, las interacciones de los actores y el comportamiento de los principales procesos del sistema.

La documentación contempla el motor HTTP autónomo desarrollado en Java, el monitoreo manual y automático, la recepción de resultados externos, la persistencia histórica, las reglas de negocio, la seguridad y la actualización del dashboard mediante SSE.

Para facilitar el mantenimiento y la navegación en Obsidian, los diagramas se organizan como archivos Markdown independientes dentro de la carpeta `diagramas/`. Este documento funciona como índice y referencia general.

Los diagramas se elaborarán a partir de las clases, servicios, controladores y relaciones efectivamente implementados, sin representar funcionalidades futuras como si estuvieran disponibles.

## 1. Organización de los diagramas UML

Se definieron siete diagramas para documentar los aspectos principales del sistema.

| Documento | Tipo | Objetivo |
|---|---|---|
| [[20_UML_CasosUso]] | Casos de uso | Representar actores y funcionalidades principales. |
| [[21_UML_ClasesDominio]] | Clases | Representar las entidades del dominio y sus asociaciones. |
| [[22_UML_Bridge]] | Clases y patrón | Explicar la interfaz de procesamiento, su implementación y los servicios consumidores. |
| [[23_UML_SecuenciaManual]] | Secuencia | Representar el monitoreo HTTP iniciado manualmente. |
| [[24_UML_SecuenciaAutomatica]] | Secuencia | Representar el scheduler, la persistencia y la publicación de eventos SSE. |
| [[25_UML_SecuenciaExterna]] | Secuencia | Representar la recepción y procesamiento de resultados externos mediante API REST. |
| [[26_UML_ActividadEvaluacion]] | Actividad | Representar las decisiones de evaluación del estado de salud. |

Los diagramas se desarrollarán en Mermaid dentro de sus respectivos documentos Markdown, siempre que la notación permita expresar adecuadamente el modelo.

El DER se mantiene documentado por separado en [[Proyecto Spring Boot/docs/04_DER]].

## 2. Diagrama de Casos de Uso

**Documento:** [[20_UML_CasosUso]]

### Objetivo

Representar las interacciones entre los actores y las funcionalidades principales del Dashboard de Monitoreo.

### Actores

**Usuario (USER)**

- Consultar dashboard.
- Consultar aplicaciones y detalles.
- Consultar ejecuciones e historial.
- Consultar métricas y rankings.

**Administrador (ADMIN)**

Además de las operaciones de consulta:

- Crear y modificar aplicaciones.
- Activar y desactivar aplicaciones.
- Importar aplicaciones mediante JSON.
- Ejecutar monitoreos manuales.
- Administrar usuarios.

**Sistema externo de monitoreo**

Envía resultados JSON mediante el endpoint `POST /healthchecks/iis`. La integración desarrollada utiliza scripts PowerShell para monitoreo IIS.

**Scheduler**

Representa un disparador temporal de los ciclos automáticos, no un usuario humano.

### Alcance

El diagrama agrupará los casos de uso definidos en [[05_CasosUsos]], evitando incluir los cálculos internos como si fueran actores independientes.

## 3. Diagrama de Clases del Dominio

**Documento:** [[21_UML_ClasesDominio]]

### Objetivo

Representar las cinco entidades JPA y las asociaciones verificadas en el código.

### Entidades

- `Application`: configuración de aplicaciones monitoreadas.
- `Execution`: ejecuciones de monitoreo.
- `ExecutionResult`: resultados individuales.
- `Script`: scripts registrados.
- `User`: usuarios y roles de acceso.

### Relaciones

| Relación | Cardinalidad | Obligatoriedad de la referencia |
|---|---|---|
| Application → Execution | 1:N | Opcional desde Execution |
| Execution → ExecutionResult | 1:N | Obligatoria desde ExecutionResult |
| Application → ExecutionResult | 1:N | Obligatoria desde ExecutionResult |
| Script → Execution | 1:N | Opcional desde Execution |

`User` se representa como entidad independiente, vinculada al mecanismo de autenticación y autorización.

Las asociaciones se basan en las anotaciones JPA existentes. Las cardinalidades del diagrama deben reflejar la opcionalidad de las claves foráneas.

### Diferencia con el DER

El diagrama de clases representa clases Java, atributos, tipos y asociaciones.

El DER de [[Proyecto Spring Boot/docs/04_DER]] representa tablas, claves y relaciones persistentes.

Ambos modelos deben ser consistentes, aunque tienen propósitos diferentes.

## 4. Diagrama de Clases y Patrón Bridge

**Documento:** [[22_UML_Bridge]]

### Objetivo

Explicar la separación entre el contrato de procesamiento de resultados y su implementación concreta.

### Componentes principales

**HealthCheckProcessor**

Interfaz que define la operación de procesamiento utilizada para determinar el estado final de una ejecución.

**DefaultHealthCheckProcessor**

Implementación concreta que evalúa los resultados y aplica las reglas correspondientes.

**HealthCheckService**

Servicio que recibe resultados externos, obtiene información de aplicaciones, utiliza el procesador y coordina la persistencia.

### Componentes relacionados

- `ApplicationService`.
- `ExecutionService`.
- `ExecutionResultService`.

### Alcance del patrón

El proyecto utiliza una interfaz y una implementación concreta para desacoplar el procesamiento de sus consumidores.

No se representarán jerarquías adicionales de implementadores ni tecnologías de monitoreo que no estén desarrolladas.

El diagrama deberá distinguir el contrato del procesador de los servicios responsables de ejecutar verificaciones HTTP.

## 5. Diagrama de Secuencia del Monitoreo Manual

**Documento:** [[23_UML_SecuenciaManual]]

### Objetivo

Representar el flujo iniciado por un administrador al solicitar un Health Check sobre una aplicación registrada.

### Participantes principales

- Administrador.
- Interfaz web y controlador correspondiente.
- `ManualMonitoringService`.
- `HealthCheckEngineService`.
- Servicios de persistencia.
- Base de datos.

### Flujo general

1. El administrador solicita un monitoreo manual.
2. El controlador recibe la solicitud.
3. `ManualMonitoringService` coordina la operación.
4. `HealthCheckEngineService` realiza la comprobación HTTP.
5. Se obtiene el resultado de la verificación.
6. Se aplican las reglas correspondientes.
7. Se registran la ejecución y sus resultados.
8. El sistema presenta el resultado al usuario.

### Flujos alternativos

Se contemplarán fallos de conexión, tiempos de espera agotados, respuestas HTTP no satisfactorias y aplicaciones no disponibles.

El diagrama utilizará las llamadas reales verificadas en los servicios antes de incorporar nombres de métodos específicos.

## 6. Diagrama de Secuencia del Monitoreo Automático

**Documento:** [[24_UML_SecuenciaAutomatica]]

### Objetivo

Representar la ejecución periódica del monitoreo y la posterior notificación al dashboard.

### Participantes principales

- Spring Scheduling.
- `ScheduledMonitorService`.
- `HealthCheckEngineService`.
- Servicios de persistencia.
- Base de datos.
- `DashboardNotificationService`.
- Cliente web conectado mediante SSE.

### Flujo general

1. Spring Scheduling inicia un ciclo automático.
2. El servicio obtiene las aplicaciones correspondientes.
3. Ejecuta las verificaciones HTTP.
4. Procesa y persiste los resultados.
5. Registra el resumen del ciclo.
6. Publica el evento de finalización.
7. `DashboardNotificationService` recibe el evento.
8. Notifica a los clientes SSE conectados.
9. El navegador actualiza la información del dashboard.

### Manejo de errores

El diagrama debe contemplar que un fallo individual no necesariamente interrumpe el monitoreo de las demás aplicaciones.

También debe representar el caso en que no existen clientes SSE conectados.

## 7. Diagrama de Secuencia del Monitoreo Externo

**Documento:** [[25_UML_SecuenciaExterna]]

### Objetivo

Representar la recepción de resultados externos mediante la API REST de IIS.

### Participantes principales

- Sistema externo PowerShell.
- `IisHealthCheckController`.
- `HealthCheckService`.
- `ApplicationService`.
- `ExecutionResultService`.
- `HealthCheckProcessor`.
- `ExecutionService`.
- Base de datos.

### Flujo general

1. El sistema externo genera un JSON de monitoreo.
2. Envía una solicitud `POST /healthchecks/iis`.
3. Spring Security aplica las restricciones correspondientes.
4. El controlador recibe el DTO.
5. `HealthCheckService` identifica la primera aplicación asociada.
6. Obtiene el umbral fijo y calcula el umbral dinámico cuando corresponde.
7. `HealthCheckProcessor` determina el estado final.
8. Se registra la ejecución.
9. Se registran los resultados individuales.
10. El controlador devuelve `200 OK` si el procesamiento finaliza correctamente.

### Seguridad y transacciones

El endpoint requiere el rol ADMIN y la protección CSRF permanece habilitada.

El método de procesamiento utiliza `@Transactional`.

El diagrama debe diferenciar el flujo exitoso de los posibles errores de procesamiento y persistencia.

## 8. Diagrama de Actividad de Evaluación de Salud

**Documento:** [[26_UML_ActividadEvaluacion]]

### Objetivo

Representar las decisiones utilizadas para determinar el estado final de un monitoreo.

### Entradas

- Resultado de la verificación.
- Tiempo de respuesta.
- Umbral fijo de la aplicación.
- Umbral dinámico obtenido del historial, cuando corresponde.

### Estados posibles

| Estado | Interpretación |
|---|---|
| ERROR | Fallo de verificación o resultado inválido. |
| WARNING | Superación del umbral fijo. |
| DEGRADED | Degradación respecto del comportamiento histórico. |
| OK | Resultado dentro de las condiciones esperadas. |

### Flujo conceptual

1. Obtener los resultados del monitoreo.
2. Identificar la aplicación y sus parámetros.
3. Consultar el historial disponible.
4. Calcular el umbral dinámico cuando corresponda.
5. Evaluar fallos y tiempos de respuesta.
6. Determinar el estado final.
7. Entregar el resultado para persistencia y visualización.

La precedencia exacta de las condiciones se tomará del código de `DefaultHealthCheckProcessor`, evitando representar reglas aproximadas como si fueran equivalentes a la implementación.

## 9. Relación con la Arquitectura y la Consigna

Los diagramas complementan la documentación técnica y permiten explicar las decisiones implementadas.

| Aspecto | Diagrama relacionado |
|---|---|
| Actores y funcionalidades | Casos de uso |
| Entidades y asociaciones JPA | Clases del dominio |
| Patrón GoF | Bridge |
| Monitoreo autónomo | Secuencia manual |
| Automatización y SSE | Secuencia automática |
| Integración REST externa | Secuencia externa |
| Operación de negocio | Actividad de evaluación |

En conjunto, representan:

- Arquitectura organizada en capas.
- Entidades de dominio relacionadas.
- Persistencia mediante JPA/Hibernate.
- Operaciones de monitoreo.
- Procesamiento de resultados.
- Seguridad por roles.
- Patrón GoF implementado.
- Reglas de negocio demostrables.

Los diagramas complementan las pruebas JUnit y la validación funcional de la distribución Windows, pero no sustituyen esas verificaciones.

## 10. Criterios de Elaboración y Mantenimiento

Para mantener la documentación consistente con el proyecto se establecen los siguientes criterios:

1. Utilizar las clases y asociaciones presentes en el código fuente definitivo.
2. Evitar incluir componentes futuros como si estuvieran implementados.
3. Mantener los nombres Java de clases y servicios.
4. Distinguir actores externos, servicios internos y disparadores temporales.
5. Representar las relaciones opcionales y obligatorias según JPA.
6. Verificar los métodos invocados antes de incorporarlos a los diagramas de secuencia.
7. Utilizar Mermaid en los documentos individuales cuando resulte adecuado.
8. Mantener vínculos cruzados mediante Obsidian.
9. Revisar los diagramas cuando existan cambios significativos de arquitectura o dominio.

Los archivos individuales de `diagramas/` serán la referencia visual. Este documento conservará la explicación general y los enlaces, evitando duplicar los diagramas completos.

## 11. Conclusiones

La documentación UML del Dashboard de Monitoreo de Aplicaciones se organiza en siete diagramas complementarios.

Esta separación permite explicar tanto la estructura estática del sistema como sus principales procesos de ejecución, integración, persistencia y evaluación de resultados.

El modelo contempla la evolución del proyecto hacia un motor HTTP Java autónomo, el monitoreo manual y automático, la actualización mediante SSE y la seguridad basada en roles.

La organización en documentos independientes facilita el mantenimiento de la wiki, la navegación mediante Obsidian y la preparación de la defensa académica.

Los diagramas se completarán tomando como referencia el código fuente y la documentación técnica actualizados.

## 12. Archivos relacionados

### Índice general

- [[Proyecto Spring Boot/docs/HOME]] - Índice general de documentación.

### Documentación técnica

- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Requisitos funcionales y no funcionales.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura por capas y componentes.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y relaciones del dominio.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Persistencia y repositorios.
- [[Proyecto Spring Boot/docs/04_DER]] - Modelo entidad-relación.
- [[05_CasosUsos]] - Especificación de casos de uso.
- [[Proyecto Spring Boot/docs/06_API_REST]] - Endpoints e integración externa.
- [[Proyecto Laravel/docs/08_ManualTecnico]] - Servicios y reglas de negocio.

### Diagramas UML

- [[20_UML_CasosUso]] - Actores y funcionalidades.
- [[21_UML_ClasesDominio]] - Clases y asociaciones del dominio.
- [[22_UML_Bridge]] - Patrón de diseño y procesamiento.
- [[23_UML_SecuenciaManual]] - Monitoreo manual.
- [[24_UML_SecuenciaAutomatica]] - Scheduler y SSE.
- [[25_UML_SecuenciaExterna]] - Integración REST de IIS.
- [[26_UML_ActividadEvaluacion]] - Evaluación de estados de salud.