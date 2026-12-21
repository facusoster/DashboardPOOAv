# 10. Diagrama Entidad–Relación (DER)

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot, Spring Data JPA / Hibernate  
**Persistencia:** PostgreSQL (perfil `dev`) y H2 File (perfil `windows`)

## 1. Objetivo

Representar el modelo lógico de datos que sostiene el registro de aplicaciones, las ejecuciones de monitoreo, los resultados técnicos y la autenticación. El DER describe las entidades persistentes y sus relaciones funcionales. No representa clases de servicios ni el flujo de ejecución de los Health Checks.

## 2. Diagrama entidad–relación

```mermaid
erDiagram
    APPLICATION {
        long id PK
        string externalId
        string name
        string url
        string description
        string type
        string criticality
        number responseThreshold
        boolean active
    }
    EXECUTION {
        long id PK
        long applicationId FK
        datetime startedAt
        datetime finishedAt
        number duration
        string businessStatus
        int successfulCount
        int failedCount
    }
    EXECUTION_RESULT {
        long id PK
        long executionId FK
        long applicationId FK
        string externalId
        string applicationName
        string technicalStatus
        int httpStatusCode
        number responseTime
        string errorMessage
    }
    USER {
        long id PK
        string username
        string passwordHash
        string role
    }
    SCRIPT {
        long id PK
        string name
        string description
        string version
        text content
    }
    APPLICATION ||--o{ EXECUTION : tiene
    EXECUTION ||--o{ EXECUTION_RESULT : contiene
    APPLICATION ||--o{ EXECUTION_RESULT : registra
    SCRIPT |o--o{ EXECUTION : asociacion_heredada
```

> **Importante:** los atributos y tipos del diagrama son **lógicos y orientativos**, no una transcripción verificada de nombres de columnas o tipos SQL. `applicationId`, `executionId` y `passwordHash` expresan su función conceptual; no se afirma que sean los nombres exactos en las entidades JPA. La opcionalidad de la asociación heredada con `Script` debe contrastarse con el mapeo real.

## 3. Entidades

### 3.1. Application

Representa una aplicación o servicio monitoreado. Incluye identificación interna y externa (`externalId`), nombre, URL, descripción, tipo, criticidad, umbral fijo de respuesta y condición activa/inactiva. El identificador externo se genera mediante UUID al crear aplicaciones, para mantener compatibilidad con resultados JSON externos.

### 3.2. Execution

Registra una ejecución de monitoreo, su aplicación asociada, fechas de inicio y finalización, duración, estado final de negocio y cantidades de resultados correctos o fallidos. Los estados de negocio documentados son `OK`, `WARNING`, `DEGRADED` y `ERROR`.

### 3.3. ExecutionResult

Almacena el resultado técnico individual: identificación externa, aplicación, resultado `OK` o `FAIL`, código HTTP, tiempo de respuesta y eventual mensaje de error. Se vincula con una ejecución y una aplicación. El resultado técnico no equivale necesariamente al estado de negocio: una respuesta HTTP correcta puede quedar clasificada como degradada por sus tiempos de respuesta.

### 3.4. User

Representa a los usuarios autenticados, con nombre de usuario, contraseña protegida mediante BCrypt y rol `ADMIN` o `USER`. No se documenta una relación persistente directa entre User y las ejecuciones de monitoreo.

### 3.5. Script

Entidad conservada de la etapa original basada en PowerShell. Incluye nombre, descripción, versión y contenido. Se mantiene una asociación heredada con Execution, pero no se implementa un CRUD de scripts como parte del alcance final. El motor HTTP Java funciona sin depender de esta entidad.

## 4. Relaciones y cardinalidades

| Relación | Cardinalidad lógica | Interpretación |
| --- | --- | --- |
| Application → Execution | 1:N | Una aplicación puede acumular múltiples ejecuciones. |
| Execution → ExecutionResult | 1:N | Una ejecución puede contener múltiples resultados técnicos. |
| Application → ExecutionResult | 1:N | Una aplicación conserva un historial de resultados. |
| Script → Execution | 1:N heredada | Un script puede asociarse a distintas ejecuciones; no interviene obligatoriamente en el monitoreo Java. |
| User | Independiente | Gestiona autenticación y autorización. |

Las cardinalidades representan el modelo documentado. La obligatoriedad de cada clave foránea, las restricciones `NOT NULL`, las reglas de borrado y los nombres físicos de las tablas requieren cotejo con las anotaciones JPA y el esquema de la base de datos.

## 5. Reglas de negocio reflejadas en el modelo

1. Cada aplicación registrada posee un identificador interno y un identificador externo para interoperabilidad.
2. Una aplicación activa puede incorporarse a los ciclos del scheduler sin modificar el código.
3. Las ejecuciones conservan el estado consolidado de negocio.
4. Los resultados individuales conservan datos técnicos y permiten calcular indicadores históricos, promedios, desvíos estándar, umbrales dinámicos y Health Score.
5. El modelo distingue la disponibilidad técnica del rendimiento evaluado mediante reglas de negocio.
6. Los usuarios disponen de roles de acceso; la entidad Script se conserva sin convertirse en un módulo administrativo operativo.

## 6. Correspondencia con la persistencia

El backend utiliza entidades JPA, repositorios Spring Data JPA y Hibernate para persistir y consultar información. El perfil `dev` utiliza PostgreSQL en Ubuntu y el perfil `windows` utiliza H2 File en la distribución académica. Ambos comparten el mismo modelo de dominio de la aplicación.

Este documento es un **DER lógico**. No pretende ser un diccionario físico de datos ni un script de creación de tablas. Para convertirlo en DER físico definitivo deben verificarse en el código vigente los campos exactos, tipos, claves, restricciones e índices.

## 7. Documentación relacionada

- [HOME - Índice de documentación](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [02 - Componentes del sistema](02_Componentes.md)
- [03 - Despliegue](03_Deployment.md)
- [21 - UML de clases de dominio](21_UML_ClasesDominio.md) (planificado)


## 8. Consideraciones finales

El modelo se concentra en las aplicaciones monitoreadas, las ejecuciones y los resultados que alimentan el dashboard. User resuelve el acceso al sistema y Script permanece como parte heredada del modelo. El DER se mantiene separado del UML de clases: este último documentará las relaciones y responsabilidades del código Java, no solamente la persistencia.
