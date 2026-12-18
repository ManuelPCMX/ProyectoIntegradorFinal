---
titulo: Informe de colaboración técnica
indice: secciones
---

## 1. Situación

Al 17/12/2026 están publicadas las cuatro aportaciones, dos en cada proyecto, desde la cuenta del autor. En el proyecto B la compañera integró las dos el mismo día. Las dos del proyecto A esperan la revisión del compañero.

Las aportaciones se prepararon con apoyo de Claude Code, y así lo indica cada una. En el proyecto A, el autor reprodujo los errores y comprobó las soluciones. En el proyecto B, las comprobaciones las ejecutó Claude Code en el equipo del autor. El autor autorizó la publicación de todas.

| Meta | Requerido | Realizado |
|---|---|---|
| Proyectos de compañeros | 2 | 2 |
| Aportaciones técnicas | 4 (2 por proyecto) | 4 |

## 2. Qué cuenta como aportación

Cuentan una corrección con su prueba, la revisión de un pull request con hallazgos concretos, un defecto reproducible, una prueba automatizada o una mejora de seguridad o de diseño justificada. No cuentan los comentarios genéricos, las felicitaciones ni los cambios superficiales.

### Cómo hacer cada una

1. Ejecute el proyecto del compañero y elija un problema verificable.
2. Abra un issue con pasos, resultado obtenido y resultado esperado.
3. Proponga la solución con un pull request, o entregue la revisión con archivo y línea.
4. Guarde una captura en `Evidencias/` y copie el enlace directo.

## 3. Proyecto A

| Dato | Contenido |
|---|---|
| Nombre del proyecto | Berserker, fábrica de prendas en consola |
| Estudiante | [cuh512510685-png](https://github.com/cuh512510685-png) (usuario de GitHub) |
| Repositorio | [Actividades-de-segundo-parcial](https://github.com/cuh512510685-png/Actividades-de-segundo-parcial), rama `berserker-entrega-completa` |

### Aportación 1: una prenda por solicitud

| Campo | Contenido |
|---|---|
| Problema identificado | El SRS pide una prenda por solicitud. Con «camiseta y sudadera» se entregaba la camiseta y la otra se descartaba sin avisar |
| Contribución realizada | Pull request que corrige `AgenteAnalizador`, agrega las pruebas CP14 a CP16 y actualiza el SRS, el manual y el README |
| Justificación técnica | El analizador devolvía la primera coincidencia. Ahora reúne todas y, si hay más de una, usa el error controlado que la aplicación ya maneja |
| Resultado obtenido | Con el código anterior fallan 2 de las 3 pruebas nuevas; con el cambio pasan las 16. En espera de revisión del compañero |
| Enlace directo (issue, PR o commit) | [Pull request #5](https://github.com/cuh512510685-png/Actividades-de-segundo-parcial/pull/5) |

![Pull request 5 en el proyecto Berserker](Evidencias/proyecto-A-aportacion-1.png)

### Aportación 2: «pantalón» en la consola de Windows

| Campo | Contenido |
|---|---|
| Problema identificado | El manual admite `pantalón`, pero la consola de Windows lo rechazaba con «Prenda no disponible» |
| Contribución realizada | Reporte del defecto con pasos, causa y solución propuesta |
| Justificación técnica | `Scanner` leía con la codificación de Java (windows-1252) y no con la de la consola (850), así que la «ó» llegaba como otro carácter |
| Resultado obtenido | El autor reprodujo el error en su equipo y comprobó que la solución lo corrige. En espera de respuesta del compañero |
| Enlace directo (issue, PR o commit) | [Issue #6](https://github.com/cuh512510685-png/Actividades-de-segundo-parcial/issues/6) |

![Issue 6 en el proyecto Berserker](Evidencias/proyecto-A-aportacion-2.png)

## 4. Proyecto B

| Dato | Contenido |
|---|---|
| Nombre del proyecto | The Bear, sistema de cafetería (aplicación web en Java 17) |
| Estudiante | [evelincabrera139-bit](https://github.com/evelincabrera139-bit) (usuario de GitHub) |
| Repositorio | [proyecto_integrador_final](https://github.com/evelincabrera139-bit/proyecto_integrador_final) |

### Aportación 3: compilar en Windows con espacios en la ruta

| Campo | Contenido |
|---|---|
| Problema identificado | En Windows el proyecto no compila si la ruta de la carpeta tiene espacios, y en Git Bash no compila en ninguna carpeta |
| Contribución realizada | Pull request que corrige `compilar.bat`, `compilar.sh` y `comun.sh` |
| Justificación técnica | `javac` separa por espacios las rutas sin comillas de un archivo de argumentos, y Java no entiende rutas como `/c/Users`. Ahora las listas usan rutas relativas y Git Bash convierte la raíz a `C:/` |
| Resultado obtenido | Antes no compilaba; con el cambio compila y pasan las 53 pruebas del proyecto. No se probó en Linux ni macOS. La compañera lo integró el 17/12/2026 |
| Enlace directo (issue, PR o commit) | [Pull request #9](https://github.com/evelincabrera139-bit/proyecto_integrador_final/pull/9) |

![Pull request 9 en el proyecto The Bear](Evidencias/proyecto-B-aportacion-1.png)

### Aportación 4: pipeline detenido por el Javadoc

| Campo | Contenido |
|---|---|
| Problema identificado | El pipeline falla en «Calidad y seguridad», así que nunca llega a empaquetar ni a liberar |
| Contribución realizada | Pull request que documenta los parámetros de 10 constructores compactos, sin cambiar código |
| Justificación técnica | El Javadoc de Java 17, que usa el pipeline, da 59 avisos que las versiones nuevas no muestran. Cambiar la versión en el pipeline dejaría el error a quien use Java 17, la mínima del proyecto |
| Resultado obtenido | Con Java 17, el control de calidad pasa de 59 avisos y un control fallido a 6 de 6. La compañera lo integró el 17/12/2026. En su repositorio, «Calidad y seguridad» fallaba y el empaquetado no se ejecutaba ([ejecución 50123168406](https://github.com/evelincabrera139-bit/proyecto_integrador_final/actions/runs/50123168406)); con el cambio integrado ambos pasan ([ejecución 50124498757](https://github.com/evelincabrera139-bit/proyecto_integrador_final/actions/runs/50124498757)) |
| Enlace directo (issue, PR o commit) | [Pull request #10](https://github.com/evelincabrera139-bit/proyecto_integrador_final/pull/10) |

![Pull request 10 en el proyecto The Bear](Evidencias/proyecto-B-aportacion-2.png)

## 5. Aportaciones recibidas en este proyecto

El 17/12/2026 se recibieron un issue y dos pull requests de [evelincabrera139-bit](https://github.com/evelincabrera139-bit). Se revisaron, se probaron y se publicaron en la versión 1.0.1:

| Aportación | Contenido |
|---|---|
| [Issue #50](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/50) | Los minutos hábiles pierden segundos al cruzar de día y una solicitud vencida puede no marcarse (RN-03) |
| [Pull request #51](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/51) | Cierra las demás sesiones al cambiar o restablecer la contraseña, con una prueba |
| [Pull request #52](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/52) | Corrige el defecto del issue #50 y agrega dos pruebas |

El SRS v0.1, punto de partida de este proyecto, se elaboró con Evelin Cabrera Cabello en la práctica 01. Es un antecedente y no una aportación a este repositorio.

Siguen abiertas estas tareas para los compañeros:

| Issue | Tarea |
|---|---|
| [#38](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/38) | Buscar solicitudes por folio o texto |
| [#39](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/39) | Revisar la accesibilidad |
| [#40](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/40) | Revisar un componente |

### Reconocimiento

| Colaborador | Aportación | Pull request | Efecto en el proyecto |
|---|---|---|---|
| evelincabrera139-bit | Cierre de las demás sesiones al cambiar la contraseña, con CP-60 | [#51](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/51) | Resuelve la limitación MEJ-02 |
| evelincabrera139-bit | Corrección de los minutos hábiles, con CP-61 y CP-62 | [#52](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/52) | Corrige DEF-06: los reportes ya marcan todas las vencidas |

CP-60 y CP-61 fallan con el código anterior y pasan con sus cambios. La revisión y las pruebas se hicieron con apoyo de Claude Code.
