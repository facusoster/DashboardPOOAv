# 03. Diagrama de despliegue (Deployment)

**Proyecto:** Dashboard de Monitoreo de Aplicaciones  
**Materia:** Programación Avanzada  
**Tecnologías:** Java 21, Spring Boot 4.1.1, PostgreSQL y H2 File  
**Alcance:** entorno de desarrollo Ubuntu y distribución académica Windows

## 1. Objetivo

Representar dónde se ejecutan los componentes del Dashboard de Monitoreo de Aplicaciones, cómo se comunican y qué diferencias existen entre el entorno de desarrollo y el paquete de entrega académica. Los dos escenarios son **alternativas de ejecución del mismo proyecto**, no nodos que deban funcionar simultáneamente.

## 2. Despliegue en Ubuntu Server (desarrollo)

```mermaid
flowchart LR
    B["Navegador web"]
    T["Aplicaciones / servicios HTTP monitoreados"]
    P["Fuente externa JSON / PowerShell (opcional)"]
    subgraph UB["Ubuntu Server - entorno de desarrollo"]
      direction TB
      JAVA["Java 21 + Spring Boot 4.1.1
Perfil dev / puerto 8080"]
      MVN["Maven Wrapper
Inicio de desarrollo"]
      subgraph DOCKER["Docker Compose"]
        PG[("PostgreSQL")]
      end
      MVN --> JAVA
      JAVA <-->|"JPA / JDBC"| PG
    end
    B <-->|"HTTP / HTML / SSE"| JAVA
    JAVA -->|"Health Check HTTP"| T
    P -->|"JSON / API REST"| JAVA
```

### Descripción

- La aplicación Spring Boot se ejecuta en Java 21 en Ubuntu Server, utilizando el perfil `dev`.
- PostgreSQL se ejecuta mediante Docker Compose y conserva la información persistente del entorno.
- El navegador accede a las vistas web; las actualizaciones automáticas del dashboard utilizan SSE.
- El motor HTTP Java consulta las aplicaciones registradas y procesa sus respuestas.
- La API REST puede recibir resultados JSON de una fuente externa; esta integración no es obligatoria para el monitoreo autónomo.

### Inicio de referencia

Desde la raíz del repositorio, iniciar los servicios definidos en Docker Compose:

```bash
docker compose up -d
```

Desde `app/dashboard`, iniciar la aplicación con el perfil de desarrollo:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

El acceso documentado es `http://localhost:8080/login` cuando el navegador se ejecuta en el mismo equipo que la aplicación. Desde otro equipo debe utilizarse la dirección accesible del servidor, siempre que la red y la configuración lo permitan.

## 3. Despliegue en Windows (entrega académica)

```mermaid
flowchart LR
    B["Navegador web
localhost:8080"]
    T["Aplicaciones / servicios HTTP monitoreados"]
    subgraph W["Windows 11 x64 - distribución local"]
      direction TB
      BAT["iniciar-dashboard.bat"]
      RT["runtime/
JDK 21 incluido"]
      JAR["dashboard.jar
Spring Boot / perfil windows"]
      H2[("data/dashboarddb.mv.db
H2 File")]
      BAT --> RT
      RT --> JAR
      JAR <-->|"JPA / JDBC"| H2
    end
    B <-->|"HTTP / HTML / SSE"| JAR
    JAR -->|"Health Check HTTP"| T
```

### Descripción

- El paquete Windows contiene el JAR compilado, el launcher `iniciar-dashboard.bat` y el runtime Java incluido.
- El launcher ejecuta la aplicación con el perfil `windows` y prepara la carpeta `data`.
- H2 File guarda los datos en `data/dashboarddb.mv.db`, por lo que la información persiste entre reinicios.
- El usuario accede desde el navegador a `http://localhost:8080/login`.
- No se requiere instalar Java, Maven, PostgreSQL ni Docker para ejecutar esta distribución.

### Estructura de referencia del paquete

```text
Dashboard-Monitoreo/
├── dashboard.jar
├── iniciar-dashboard.bat
├── VERSION.txt
├── runtime/
│   ├── bin/
│   ├── conf/
│   ├── legal/
│   └── lib/
└── data/                  # Se prepara al iniciar
    └── dashboarddb.mv.db  # Base persistente una vez creada
```

### Ejecución

Extraer el paquete en una carpeta local con permisos de escritura y ejecutar `iniciar-dashboard.bat`. Para detenerlo, utilizar `Ctrl+C` en la consola. No iniciar dos instancias simultáneas sobre la misma base H2.

## 4. Comparación de entornos

| Elemento | Ubuntu Server | Windows 11 x64 |
| --- | --- | --- |
| Propósito | Desarrollo y pruebas | Ejecución y evaluación académica |
| Aplicación | Spring Boot 4.1.1 | El mismo proyecto Spring Boot |
| Java | JDK 21 del entorno | JDK 21 incluido en `runtime/` |
| Perfil | `dev` | `windows` |
| Base de datos | PostgreSQL | H2 File |
| Infraestructura de BD | Docker Compose | Archivo local |
| Inicio | Maven Wrapper | `iniciar-dashboard.bat` |
| Puerto web documentado | 8080 | 8080 |
| Persistencia | PostgreSQL | `data/dashboarddb.mv.db` |

## 5. Comunicaciones y flujos

1. **Acceso web:** el navegador realiza solicitudes HTTP a Spring Boot, que aplica la seguridad configurada y sirve las vistas Thymeleaf.
2. **Monitoreo HTTP:** el backend ejecuta Health Checks hacia las URL de las aplicaciones registradas.
3. **Evaluación:** los servicios procesan las respuestas y determinan estados e indicadores.
4. **Persistencia:** Spring Data JPA/Hibernate almacena aplicaciones, ejecuciones y resultados en la base correspondiente al perfil.
5. **Actualización:** los eventos SSE permiten actualizar el dashboard sin recargar manualmente la página.
6. **Integración opcional:** la API REST conserva la recepción de resultados externos, por ejemplo desde PowerShell.

## 6. Consideraciones operativas

- Ambos despliegues comparten código y reglas de negocio; la configuración de persistencia cambia según el perfil.
- El puerto 8080 debe estar disponible.
- El paquete Windows debe mantenerse completo, especialmente `dashboard.jar`, `iniciar-dashboard.bat` y `runtime/`.
- No borrar `data/` si se desea conservar la base H2; detener la aplicación antes de copiar sus archivos como respaldo.
- El diagrama no presupone despliegue productivo, balanceadores, servidores web adicionales ni comunicación entre Ubuntu y Windows.
- Visual Studio Code, Git y herramientas de documentación pertenecen al proceso de desarrollo, no al despliegue necesario para ejecutar la aplicación.

## 7. Documentación relacionada

- [HOME - Índice general](../docs/HOME.md)
- [01 - Arquitectura por capas](01_ArquitecturaCapas.md)
- [02 - Componentes del sistema](02_Componentes.md)
- [Documentación general del proyecto](../doc.md)

## 8. Consideración final

El Dashboard de Monitoreo de Aplicaciones puede ejecutarse en Ubuntu Server con PostgreSQL para desarrollo o distribuirse como paquete autónomo para Windows con H2 File y un runtime Java incluido. Esta separación facilita la entrega académica sin convertir el proyecto en una arquitectura distribuida entre ambos sistemas operativos.
