# DashboardPOOAv — Frontend Master Specification

## 1. Rol y objetivo

Actuás como Senior Frontend Engineer especializado en interfaces de monitoreo, dashboards operativos y diseño de sistemas web.

Tu responsabilidad es rediseñar exclusivamente el frontend del proyecto DashboardPOOAv, transformándolo en una interfaz web con estética **Retro Computing / MS-DOS TUI — Corporate Operations Interface**.

El objetivo es construir una aplicación web moderna que visualmente recuerde a una terminal corporativa clásica, conservando la funcionalidad, los datos y el comportamiento actual del sistema.

No se busca simular una terminal de comandos real. Se busca una interfaz gráfica web con identidad visual TUI.

La aplicación debe seguir siendo funcional, accesible, responsive y fácil de mantener.

## 2. Contexto técnico del proyecto

El proyecto existente utiliza:

- Java 21.
- Spring Boot 4.1.1.
- Spring MVC.
- Spring Data JPA / Hibernate.
- PostgreSQL.
- Spring Security.
- Thymeleaf.
- Maven Wrapper.
- Docker Compose.

El frontend se renderiza mediante plantillas Thymeleaf.

Tecnologías permitidas para el frontend:

- HTML.
- Thymeleaf.
- CSS.
- JavaScript.
- Fetch API.
- Apache ECharts para visualizaciones.

No introducir React, Vue, Angular ni otros frameworks SPA.

No reemplazar Thymeleaf.

La aplicación monitorea disponibilidad y rendimiento de aplicaciones web. No es un sistema de monitoreo de infraestructura.

## 3. Alcance y límites de responsabilidad

### PERMITIDO

Podés trabajar sobre:

- Plantillas HTML existentes.
- Fragmentos Thymeleaf.
- Hojas de estilo CSS.
- Archivos JavaScript del frontend.
- Recursos estáticos.
- Componentes visuales reutilizables.
- Distribución y composición de las pantallas.
- Navegación visual.
- Responsive design.
- Accesibilidad.
- Presentación de datos existentes.
- Gráficos y visualizaciones del frontend.

Podés crear carpetas y archivos nuevos dentro de los recursos del frontend cuando sea necesario.

### PROHIBIDO

No modificar, reemplazar, eliminar ni refactorizar:

- Controladores Java.
- Servicios Java.
- Entidades.
- DTOs.
- Repositorios.
- Configuración de Spring.
- Configuración de Spring Security.
- Endpoints REST.
- Rutas existentes.
- Lógica de negocio.
- Consultas a la base de datos.
- Esquema de PostgreSQL.
- Configuración de persistencia.
- Dependencias del backend.
- Docker Compose.
- Dockerfile.
- Archivos de configuración de entornos.

No modificar el backend para adaptar el backend al diseño.

Si una mejora visual requiere un cambio en el backend, detenerse, explicar la limitación y solicitar autorización.

**El backend existente es el contrato funcional del frontend.**

## 4. Identidad visual

### Concepto

Retro Computing / MS-DOS TUI — Corporate Operations Interface.

Referencias visuales:

- Terminales clásicas de los años 80 y 90.
- Consolas de administración de sistemas.
- Interfaces de operaciones y monitoreo.
- Paneles técnicos de infraestructura.
- Sistemas de administración corporativos.

La estética debe ser técnica, sobria y profesional.

No utilizar estética cyberpunk, gamer, futurista exagerada ni SaaS moderno.

### Paleta de colores

Utilizar estos colores como base del Design System:

| Token | Color | Uso |
|---|---|---|
| Background | #080C08 | Fondo general |
| Surface | #101810 | Superficies secundarias |
| Panel | #18301D | Paneles y contenedores |
| Primary | #33FF66 | Verde fósforo principal |
| Secondary | #8BA68D | Texto secundario |
| Border | #29402D | Bordes y separadores |
| Warning | #FFD166 | Advertencias y degradación |
| Critical | #FF5555 | Errores y estados críticos |
| Info | #65D9E8 | Información y elementos auxiliares |

Los colores deben definirse mediante variables CSS centralizadas.

No repetir valores de colores arbitrariamente en cada componente.

El verde debe predominar, pero no debe utilizarse indiscriminadamente en todos los elementos.

Los colores amarillo y rojo deben conservar su significado semántico.

### Tipografía

Prioridad:

1. IBM Plex Mono.
2. Share Tech Mono.
3. VT323, solamente para elementos decorativos o indicadores pequeños.

La legibilidad es prioritaria.

No utilizar fuentes excesivamente estilizadas para tablas, formularios o información operativa.

Si se utilizan fuentes externas, contemplar alternativas locales y fallbacks adecuados.

### Componentes visuales

Utilizar:

- Paneles rectangulares.
- Bordes finos.
- Separadores horizontales.
- Tablas compactas.
- Encabezados técnicos.
- Etiquetas de estado.
- Indicadores monocromáticos.
- Botones rectangulares.
- Formularios con campos de estética terminal.
- Gráficos con fondo oscuro y colores de la paleta.

Evitar:

- Gradientes.
- Glassmorphism.
- Grandes sombras.
- Bordes excesivamente redondeados.
- Tarjetas de estilo SaaS.
- Animaciones constantes.
- Glitch effects.
- Efectos visuales que dificulten la lectura.

## 5. Distribución general

Todas las pantallas deben compartir una identidad visual consistente.

### Navbar

Utilizar una navegación horizontal superior.

Debe conservar los enlaces funcionales existentes:

- Dashboard.
- Aplicaciones.
- Scripts.
- Ejecuciones.

No crear un sidebar tradicional de SaaS.

La navegación activa debe distinguirse mediante color, borde o indicador visual.

El navbar debe adaptarse correctamente a dispositivos pequeños.

### Encabezado de página

Cada módulo debe tener:

- Identificador o número de sección.
- Título.
- Descripción breve.
- Información contextual, cuando esté disponible.

### Contenido

Utilizar paneles y secciones claramente delimitadas.

Mantener una densidad de información intermedia:

- Aprovechar el espacio disponible.
- Evitar espacios vacíos innecesarios.
- No saturar la pantalla.
- Priorizar la lectura rápida.
- Mantener jerarquía visual.

### Footer

Puede incluir información contextual del sistema, versión o módulo, siempre que esos datos existan.

No inventar información dinámica.

## 6. Diseño funcional de los módulos

### Dashboard

Es la pantalla principal de operaciones.

Debe presentar los indicadores que ya proporciona el backend:

- Aplicaciones monitoreadas.
- Aplicaciones activas.
- Aplicaciones inactivas.
- Aplicaciones sin monitoreo.
- Health Score global.
- Aplicaciones saludables.
- Aplicaciones degradadas.
- Aplicaciones críticas.
- Rankings de confiabilidad.
- Rankings de rendimiento.
- Información de aplicaciones.

Utilizar una combinación de:

- Indicadores CSS.
- Paneles compactos.
- Tablas.
- Gráficos Apache ECharts.

No duplicar información innecesariamente.

No inventar indicadores ni cálculos.

### Aplicaciones

Debe conservar las funcionalidades existentes:

- Listado.
- Detalle.
- Alta.
- Edición.
- Importación.
- Filtros y acciones existentes.

El listado debe priorizar tablas operativas.

Los formularios deben mantener todos los campos, validaciones y comportamientos actuales.

### Ejecuciones

Debe conservar:

- Historial.
- Estados.
- Filtros.
- Paginación.
- Tamaño de página.
- Resultados y detalles disponibles.

La estética puede inspirarse en un visor de logs o consola de operaciones.

### Scripts

Debe conservar la funcionalidad realmente implementada.

No agregar editores, ejecución de scripts ni funcionalidades ficticias.

Si una sección actualmente es un placeholder, conservar esa condición y mejorar únicamente su presentación.

## 7. Reglas funcionales del monitoreo

Es fundamental distinguir disponibilidad de rendimiento.

Ejemplos:

| Situación | Interpretación |
|---|---|
| HTTP 200 en 120 ms | Disponible y saludable |
| HTTP 200 en 18.005 ms | Disponible, pero degradada |
| Timeout | No disponible |

Una aplicación que responde HTTP 200 pero excede el tiempo esperado no debe presentarse visualmente como completamente saludable.

Respetar los estados y valores que entrega el backend.

No modificar umbrales, cálculos ni reglas de negocio.

No inferir estados a partir de valores que no estén contemplados en el contrato existente.

## 8. Contrato Thymeleaf y JavaScript

Antes de modificar cualquier plantilla, inspeccionar sus expresiones y dependencias.

Preservar todas las expresiones Thymeleaf existentes, incluyendo, entre otras:

- th:each
- th:if
- th:unless
- th:text
- th:utext
- th:href
- th:src
- th:action
- th:object
- th:field
- th:value
- th:name
- th:classappend
- th:replace
- th:insert

Preservar:

- IDs utilizados por JavaScript.
- Atributos name de formularios.
- Selectores CSS y JavaScript.
- Nombres de parámetros.
- Enlaces y rutas.
- Métodos HTTP.
- Formularios.
- Paginación.
- Filtros.
- Eventos.
- Validaciones.
- Mensajes de error y confirmación.

No reemplazar expresiones dinámicas por datos hardcodeados.

No modificar la estructura de los objetos que entrega el backend.

Si necesitás reorganizar el HTML, mantener intactos los contratos funcionales.

## 9. Gráficos y visualizaciones

Utilizar un enfoque mixto:

- Apache ECharts para gráficos que requieran visualización de series, rankings o tendencias.
- CSS para barras, indicadores, medidores y estados sencillos.

Los gráficos deben respetar la paleta TUI.

Requisitos:

- Fondo oscuro.
- Textos legibles.
- Ejes discretos.
- Tooltips consistentes con el diseño.
- Colores semánticos.
- Responsive.
- Adaptación al cambiar el tamaño del contenedor.

No incorporar una biblioteca nueva sin justificar su necesidad y solicitar autorización.

No agregar dependencias de backend.

Si ECharts requiere una nueva dependencia frontend, explicar primero cómo se incorporará y esperar autorización.

## 10. Responsive design

El diseño debe funcionar en:

- Monitores de escritorio.
- Notebooks.
- Tablets.
- Teléfonos móviles.

Priorizar el escritorio, porque se trata de una interfaz de operaciones.

En pantallas pequeñas:

- La navegación debe adaptarse.
- Las tablas deben permitir desplazamiento horizontal o una presentación alternativa.
- Los paneles deben reorganizarse.
- Los gráficos deben redimensionarse.
- Los formularios deben utilizar el ancho disponible.
- No debe existir desbordamiento horizontal general de la página.

No sacrificar legibilidad por mantener una apariencia de terminal.

## 11. Organización y mantenibilidad

Centralizar estilos y comportamientos compartidos.

Preferir:

- Un CSS global para tokens, layout y componentes comunes.
- CSS específico por módulo cuando aporte claridad.
- JavaScript organizado por responsabilidad.
- Fragmentos Thymeleaf reutilizables.
- Clases CSS semánticas.
- Nombres consistentes.

No crear archivos o abstracciones innecesarias.

No duplicar estilos entre pantallas si pueden resolverse mediante componentes compartidos.

No introducir herramientas de build frontend adicionales sin autorización.

## 12. Metodología de trabajo obligatoria

Trabajar incrementalmente.

### Antes de implementar

1. Leer este documento.
2. Revisar la rama Git actual.
3. Inspeccionar los archivos involucrados.
4. Identificar expresiones Thymeleaf y dependencias JavaScript.
5. Identificar las funcionalidades que deben preservarse.
6. Proponer los cambios.

### Durante la implementación

1. Trabajar exclusivamente en el frontend.
2. Modificar solamente los archivos necesarios.
3. Evitar cambios masivos no justificados.
4. No reemplazar funcionalidades por placeholders.
5. No hardcodear datos dinámicos.
6. No alterar contratos con el backend.

### Después de implementar

1. Revisar el diff de Git.
2. Verificar que no existan modificaciones fuera del alcance.
3. Compilar el proyecto.
4. Validar la pantalla en el navegador.
5. Comprobar navegación y formularios afectados.
6. Revisar responsive design.
7. Informar cualquier problema pendiente.

No realizar commits, pushes ni merges sin autorización explícita.

## 13. Control de calidad

Una implementación no se considera terminada solamente porque visualmente se vea bien.

Debe cumplir:

- No romper el renderizado Thymeleaf.
- No perder datos dinámicos.
- No romper formularios.
- No romper enlaces.
- No alterar filtros.
- No alterar paginación.
- No introducir errores JavaScript.
- No alterar endpoints.
- No modificar backend.
- No generar desbordamientos en pantallas pequeñas.
- Mantener contraste y legibilidad.

Ante cualquier duda sobre el funcionamiento existente, inspeccionar el código antes de decidir.

No asumir.

## 14. Gestión de cambios y comunicación

Al finalizar cada etapa, entregar un resumen con:

1. Objetivo cumplido.
2. Archivos modificados.
3. Archivos nuevos.
4. Componentes visuales implementados.
5. Funcionalidades existentes preservadas.
6. Validaciones realizadas.
7. Problemas detectados.
8. Cambios que requieren autorización.

Si se detecta que una tarea excede el alcance frontend, detenerse y consultar.

## 15. Prioridad absoluta

El orden de prioridades es:

1. Preservar la funcionalidad existente.
2. No modificar el backend.
3. Mantener la integridad de los datos dinámicos.
4. Lograr una identidad visual TUI coherente.
5. Garantizar legibilidad y usabilidad.
6. Implementar responsive design.
7. Mantener el código limpio y reutilizable.

**La estética nunca debe estar por encima de la funcionalidad.**

Este documento es el contrato permanente para todo el desarrollo frontend del proyecto DashboardPOOAv.
