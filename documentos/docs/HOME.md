# Dashboard de Monitoreo de Aplicaciones

> [!info]
> **Proyecto final:** Programación Avanzada  
> **Carrera:** Tecnicatura Superior en Análisis de Sistemas  
> **Institución:** Escuela Da Vinci  
> **Alumno:** Facundo Soster  
> **Profesor:** Lautaro Chiappero  
> **Año:** 2026  
> **Versión:** `0.1.0-SNAPSHOT`  
> **Actualización:** 20/12/2026

## Bienvenido

Esta wiki reúne el análisis, diseño, implementación y validación del **Dashboard de Monitoreo de Aplicaciones**, desarrollado con Java 21 y Spring Boot 4.1.1.

El sistema administra aplicaciones, ejecuta monitoreos HTTP manuales y automáticos, recibe resultados externos de IIS mediante una API REST, conserva ejecuciones históricas y presenta indicadores de salud mediante una interfaz web. Incluye autenticación por roles, actualización del dashboard mediante SSE y distribución autónoma para Windows 11.

**Este archivo es el punto de entrada de la documentación.** Los enlaces internos utilizan la sintaxis `[[WikiLinks]]` de Obsidian.

## 1. Navegación de la documentación

### Análisis y requisitos

- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Problema, objetivos, actores, requisitos y alcance.

### Arquitectura y modelo de datos

- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Arquitectura por capas, servicios y flujos de monitoreo.
- [[Proyecto Spring Boot/docs/02_ModeloDominio]] - Entidades y conceptos del negocio.
- [[Proyecto Spring Boot/docs/03_BaseDatos]] - Estrategia de persistencia y perfiles PostgreSQL/H2.
- [[Proyecto Spring Boot/docs/04_DER]] - Modelo entidad-relación y cardinalidades JPA.
- [[Proyecto Spring Boot/docs/10_DiccionarioDatos]] - Tablas, columnas, restricciones y claves foráneas.

### Funcionalidad e interfaces

- [[05_CasosUsos]] - Actores, procesos manuales, automáticos y externos.
- [[Proyecto Spring Boot/docs/06_API_REST]] - Endpoints IIS, estado técnico y eventos SSE.

### Implementación y operación

- [[Proyecto Spring Boot/docs/07_UML]] - Índice y explicación de los diagramas UML.
- [[Proyecto Spring Boot/docs/08_ManualTecnico]] - Componentes, servicios, reglas y decisiones técnicas.
- [[Proyecto Spring Boot/docs/09_ManualInstalacion]] - Ejecución Windows y desarrollo Ubuntu, construcción y transferencia.
- [[Proyecto Spring Boot/docs/setup-local-dev]] - Configuración del entorno Ubuntu Server 24.04 LTS, Docker, SSH y Git.

### Presentación general

- [[README]] - Descripción del proyecto, tecnologías, ejecución y pruebas.

## 2. Diagramas UML

Los siguientes documentos están **planificados para la carpeta `diagramas/`**. Sus enlaces podrán aparecer como pendientes en Obsidian hasta que sean creados.

- [[20_UML_CasosUso]] - Actores y operaciones principales.
- [[21_UML_ClasesDominio]] - Clases y asociaciones del modelo de dominio.
- [[22_UML_Bridge]] - Contrato de procesamiento e implementación.
- [[23_UML_SecuenciaManual]] - Monitoreo manual y persistencia.
- [[24_UML_SecuenciaAutomatica]] - Scheduler, procesamiento y SSE.
- [[25_UML_SecuenciaExterna]] - Recepción de resultados IIS mediante REST.
- [[26_UML_ActividadEvaluacion]] - Evaluación de estados de salud.

El DER se documenta en [[Proyecto Spring Boot/docs/04_DER]] y no se duplica como un octavo diagrama UML.

## 3. Tecnologías utilizadas

| Área | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 4.1.1, Spring MVC |
| Persistencia | Spring Data JPA, Hibernate, PostgreSQL 16, H2 File |
| Seguridad | Spring Security, BCrypt, CSRF, roles ADMIN/USER |
| Monitoreo | Motor HTTP Java, Spring Scheduling, integración REST IIS |
| Frontend | Thymeleaf, HTML, CSS, JavaScript, SSE |
| Construcción | Maven Wrapper, Bash, JAR ejecutable |
| Desarrollo | Ubuntu Server 24.04 LTS, Docker Engine, Docker Compose |
| Distribución | Windows 11 x64, Eclipse Temurin JDK 21 incluido, launcher BAT |
| Control de versiones | Git, GitHub y GitLab |
| Documentación | Markdown, Obsidian y Mermaid |

## 4. Organización del proyecto

```text
dashboard/
├── README.md
├── docker-compose.yml
├── app/
│   └── dashboard/
│       ├── src/
│       ├── pom.xml
│       ├── mvnw
│       ├── build-windows.sh
│       └── distribucion-windows/
├── docs/
│   ├── HOME.md
│   ├── 00_AnalisisRequisitos.md
│   ├── 01_Arquitectura.md
│   ├── 02_ModeloDominio.md
│   ├── 03_BaseDatos.md
│   ├── 04_DER.md
│   ├── 05_CasosUsos.md
│   ├── 06_API_REST.md
│   ├── 07_UML.md
│   ├── 08_ManualTecnico.md
│   ├── 09_ManualInstalacion.md
│   ├── 10_DiccionarioDatos.md
│   └── setup-local-dev.md
└── diagramas/                 # Planificada
    ├── 20_UML_CasosUso.md
    ├── 21_UML_ClasesDominio.md
    ├── 22_UML_Bridge.md
    ├── 23_UML_SecuenciaManual.md
    ├── 24_UML_SecuenciaAutomatica.md
    ├── 25_UML_SecuenciaExterna.md
    └── 26_UML_ActividadEvaluacion.md
```

La carpeta `diagramas/` y sus archivos se indican como estructura prevista, no como archivos ya verificados en el repositorio.

## 5. Estado del proyecto y la documentación

| Componente | Estado al 20/12/2026 |
|---|---|
| Motor HTTP y monitoreo manual/automático | Implementados y probados |
| Persistencia PostgreSQL y H2 File | Implementada; H2 validada tras reinicio |
| Seguridad ADMIN/USER y CSRF | Implementada y probada |
| Dashboard y SSE | Implementados y validados funcionalmente |
| Pruebas automatizadas | 34 JUnit aprobadas |
| Distribución Windows | Generada y probada |
| README | Actualizado y sincronizado en GitHub y GitLab |
| Documentos `00` a `10` | Redactados o actualizados; pendiente consolidar y versionar el conjunto |
| `setup-local-dev.md` | Preparado para incorporar al repositorio |
| Siete diagramas UML independientes | Pendientes de creación |
| Defensa académica | Pendiente de preparación final |

La validación técnica de Windows corresponde al paquete construido desde el commit `6660a08`. El README fue actualizado posteriormente en el commit `1209d9d`.

## 6. Recorridos recomendados

**Para ejecutar la aplicación en Windows:** [[Proyecto Spring Boot/docs/09_ManualInstalacion]] → [[05_CasosUsos]] → [[Proyecto Spring Boot/docs/08_ManualTecnico]].

**Para comprender el diseño:** [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] → [[Proyecto Spring Boot/docs/01_Arquitectura]] → [[Proyecto Spring Boot/docs/02_ModeloDominio]] → [[Proyecto Spring Boot/docs/04_DER]] → [[Proyecto Spring Boot/docs/07_UML]].

**Para estudiar la persistencia:** [[Proyecto Spring Boot/docs/03_BaseDatos]] → [[Proyecto Spring Boot/docs/10_DiccionarioDatos]] → [[Proyecto Spring Boot/docs/04_DER]].

**Para continuar el desarrollo:** [[Proyecto Spring Boot/docs/setup-local-dev]] → [[Proyecto Spring Boot/docs/08_ManualTecnico]] → [[Proyecto Spring Boot/docs/06_API_REST]].

## 7. Criterios de mantenimiento documental

- Actualizar la documentación cuando cambien funcionalidades, entidades, contratos o configuraciones.
- Distinguir lo implementado de las mejoras futuras.
- Conservar los nombres de archivo para mantener los vínculos de Obsidian.
- Evitar duplicar el contenido completo de manuales, diagramas y README.
- Contrastar diagramas y restricciones con el código fuente vigente.
- Versionar los documentos junto con el proyecto mediante Git.

## 8. Archivos relacionados

- [[README]] - Presentación general del proyecto.
- [[Proyecto Spring Boot/docs/00_AnalisisRequisitos]] - Inicio del análisis funcional.
- [[Proyecto Spring Boot/docs/01_Arquitectura]] - Visión arquitectónica.
- [[Proyecto Spring Boot/docs/07_UML]] - Índice de los diagramas previstos.
- [[Proyecto Spring Boot/docs/08_ManualTecnico]] - Referencia de implementación.
- [[Proyecto Spring Boot/docs/09_ManualInstalacion]] - Guía de ejecución académica.
- [[Proyecto Spring Boot/docs/setup-local-dev]] - Entorno real de desarrollo.

## Última actualización

**Fecha:** 20/12/2026  
**Estado:** índice general preparado; diagramas UML independientes pendientes.  
**Alcance:** proyecto académico de Programación Avanzada, Escuela Da Vinci.
