---
titulo: Visión y planeación
---

## 1. Problema

En los laboratorios de informática, las fallas se reportan por mensajes, llamadas o hablando directamente con un técnico. No existe un registro central ni un identificador por reporte, y el seguimiento depende de la memoria de cada técnico. Por eso se pierden solicitudes, se atiende dos veces la misma falla y quien reportó no sabe qué pasó.

![Árbol de problemas: causas, problema central y consecuencias](imagenes/Arbol_de_problemas.jpeg)

El problema se tomó de la práctica 01 de la materia (SRS v0.1, elaborada con Evelin Cabrera Cabello). Se apoya en los supuestos S-01 a S-10, cuyo origen se explica en Elicitación y análisis.

## 2. Propuesta y justificación

SIGSOP-Lab es una aplicación web que concentra el proceso en un solo lugar: registrar la falla, asignarla, darle seguimiento, cerrarla con su solución y generar reportes.

| Causa del problema | Respuesta de SIGSOP-Lab |
|---|---|
| Muchos canales sin registro común | Un formulario único con datos mínimos obligatorios |
| Solicitudes sin identificador ni estado | Folio único y cinco estados visibles |
| Varias personas reportan la misma falla | Aviso de posibles duplicados y vinculación a la solicitud existente |
| Sin criterio de asignación | Asignación por la coordinación, con prioridad Alta cuando hay impacto |
| Sin historial de atenciones | Historial por solicitud, reportes y exportación |

Se eligió desarrollar un sistema propio porque el supuesto S-10 excluye gastar en licencias y pide funcionar en un servidor de recursos limitados. SIGSOP-Lab solo necesita Java 17: la base de datos H2 es gratuita y va incluida en la aplicación.

## 3. Objetivos

**Objetivo general.** Desarrollar y entregar una aplicación web que permita registrar, asignar, dar seguimiento y cerrar las solicitudes de soporte técnico de los laboratorios, conservando el historial completo de cada una.

| ID | Objetivo específico | Cómo se comprueba | Situación en la 1.1.1 |
|---|---|---|---|
| OE-1 | Ofrecer un único canal de registro | RF-01 con CP-01, CP-02 y CP-35 | Cumplido en el sistema |
| OE-2 | Evitar solicitudes duplicadas | RF-02 con CP-05 y CP-06 | Cumplido |
| OE-3 | Dar visibilidad del estado a quien reportó | RF-05 y RF-06 con CP-15, CP-16 y CP-35 | Cumplido |
| OE-4 | Distribuir el trabajo y supervisarlo con reportes | RF-03 y RF-08 con CP-07, CP-18 y CP-40 | Cumplido |

## 4. Usuarios e interesados

| Interesado | Qué necesita | Poder / interés | Uso del sistema |
|---|---|---|---|
| Coordinador de laboratorios | Asignar, supervisar y obtener reportes | Alto / alto | Rol Coordinador |
| Técnicos de soporte | Solicitudes claras y sin duplicados | Medio / alto | Rol Técnico |
| Docentes | Reportar y saber cuándo se resuelve | Medio / alto | Rol Solicitante |
| Estudiantes | Reportar y consultar | Bajo / medio | Rol Solicitante |
| Dirección del centro | Información de gestión sin costo de licencias | Alto / medio | Recibe reportes |
| Responsable de TI | Que no comprometa la red ni la seguridad | Alto / bajo | Instala y respalda |
| Administrador del sistema | Mantener usuarios y catálogos | Medio / medio | Rol Administrador |

![Mapa de interesados según su poder y su interés](imagenes/MapaInteresados.jpeg)

## 5. Alcance, límites y restricciones

**Incluido en la versión 1.0.0:** registro, detección de duplicados, asignación, seguimiento, cierre, avisos dentro de la aplicación, consulta de estado, reportes con CSV e impresión a PDF, usuarios, catálogos e inicio de sesión.

**Fuera de alcance:** inventario de equipos, refacciones, mantenimiento preventivo, aplicación móvil nativa y sistemas académicos.

**Pospuesto para otra versión:** envío de correos por SMTP, cuentas institucionales, fotografías de la falla y registro por WhatsApp (SC-01).

**Límites:** una sola instancia del servidor; los correos se depositan en un archivo y no se envían; no hay integración con cuentas institucionales.

**Restricciones:** sin presupuesto para licencias, servidor local limitado y uso dentro de la red institucional (S-10); proyecto individual con fecha de entrega fija.

## 6. Factibilidad

| Dimensión | Análisis | Conclusión |
|---|---|---|
| Técnica | El JDK incluye servidor HTTP, criptografía y acceso a bases de datos. La prueba de carga con 50 usuarios dio un percentil 95 de 1886 ms en un equipo de 4 procesadores. | Factible, comprobado |
| Operativa | Cuatro roles con pantallas propias y uso desde celular. En la prueba con 5 personas, 4 registraron una falla en menos de 2 minutos sin ayuda. | Factible |
| Económica | Java, GitHub y las herramientas usadas no tienen costo para este proyecto. | Factible |
| Legal y de datos | Solo se guardan nombre, correo institucional y rol. El repositorio usa datos ficticios. | Factible; para uso real se requiere un aviso de privacidad |
| Tiempo | El alcance se dividió en iteraciones con prioridad para los requisitos Alta. | Factible |

## 7. Metodología

Se usó un proceso **iterativo e incremental con prácticas ágiles**: backlog priorizado, historias de usuario, un tablero de issues por iteración, ramas cortas, pull requests e integración continua.

**Por qué.** Los requisitos nacieron de supuestos y era probable que cambiaran, como ocurrió con CC-01, CC-02 y CC-03. Un proceso en cascada habría retrasado esa corrección. Scrum completo no aplica: es un proyecto individual y no hay equipo con roles ni reuniones que sostener.

| Práctica | Evidencia en el repositorio |
|---|---|
| Backlog priorizado | [Issues](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues?q=is%3Aissue) y `Backlog.xlsx` |
| Iteraciones | [5 milestones](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/milestones?state=all) |
| Cambios pequeños y revisables | [Pull requests](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pulls?q=is%3Apr+is%3Amerged) |
| Integración continua | [Ejecuciones de GitHub Actions](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions) |
| Entregas incrementales | [Releases 0.9.0, 1.0.0, 1.0.1, 1.1.0 y 1.1.1](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases) |

## 8. Plan de trabajo y cronograma

Las fechas son las que registra el repositorio. La construcción se concentró en dos días, por lo que las iteraciones duraron horas y no semanas.

| Iteración | Contenido | Fecha | Resultado |
|---|---|---|---|
| Previa | SRS v0.1 (práctica 01) | 12/11/2026 | Requisitos, casos de uso y supuestos |
| 0 · Planeación y CI | Backlog y pipeline | 15/12/2026 | PR #21 |
| 1 · Dominio y persistencia | Reglas, servicios, TSV, CP-01 a CP-29 | 15/12/2026 | PR #26 |
| 2 · Interfaz web y seguridad | Pantallas, sesiones, reportes, operación | 15 y 16/12/2026 | PR #28 y versión 0.9.0 |
| 3 · Refactorización y calidad | State, carga y responsividad | 16/12/2026 | PR #32 y PR #33 |
| 4 · Liberación y operación | Versión 1.0.0, rollback y documentos | 16/12/2026 | PR #34 y versión 1.0.0 |
| Mantenimiento | Aportaciones recibidas y correcciones | 17/12/2026 | PR #51, #52 y #55, y versión 1.0.1 |
| Revisión | Base de datos relacional y un diagrama por caso de uso | 18/12/2026 | PR #65 y versión 1.1.0 |
| Verificación no funcional | Navegadores, continuidad y corrección de DEF-08 | 18/12/2026 | PR #69 y versión 1.1.1 |

Siguen abiertas las tareas reservadas para quienes quieran aportar a este proyecto.

### Tablero

El seguimiento se hizo con issues agrupados por milestone. Las etiquetas indican tipo (`historia-de-usuario`, `tarea`, `defecto`, `cambio`) y prioridad.

{{historias}}

## 9. Tecnologías y justificación

| Tecnología | Uso | Por qué se eligió | Alternativa descartada |
|---|---|---|---|
| Java 17 | Aplicación completa | Versión con soporte extendido; el código solo usa el JDK | Spring Boot: más funciones, pero más memoria y complejidad de la necesaria |
| `com.sun.net.httpserver` | Servidor HTTP | Incluido en el JDK | Tomcat o Jetty |
| H2 2.5 embebida, por JDBC | Base de datos relacional | Gratuita, sin servidor que instalar y con SQL común, lo que facilita pasar a otro motor | PostgreSQL: exige administrar un servidor; conviene si crecen los datos o las instancias. Archivos TSV, usados hasta la 1.0.1: sin transacciones ni claves foráneas |
| HTML, CSS y poco JavaScript | Interfaz | Funciona en equipos modestos y celulares | React: exige construir y mantener otra aplicación |
| GitHub Actions y CodeQL | CI/CD y análisis | Integrado al repositorio | Jenkins: requiere un servidor |
| PlantUML | Diagramas | Se versionan como texto | Editores gráficos |

## 10. Riesgos del proyecto

{{riesgos}}
