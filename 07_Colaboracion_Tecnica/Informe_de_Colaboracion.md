---
titulo: Informe de colaboración técnica
indice: secciones
---

## 1. Situación

> **Informe incompleto.** Al 17/12/2026 hay dos aportaciones en un proyecto; falta el segundo. Los campos marcados PENDIENTE deben llenarse solo con contribuciones reales, hechas desde la cuenta del estudiante.

Las aportaciones se prepararon con apoyo de Claude Code, y así lo indica cada una. El autor reprodujo los errores, comprobó las soluciones y autorizó su publicación.

| Meta | Requerido | Realizado |
|---|---|---|
| Proyectos de compañeros | 2 | 1 |
| Aportaciones técnicas | 4 (2 por proyecto) | 2 |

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
| Nombre del proyecto | PENDIENTE |
| Estudiante | PENDIENTE |
| Repositorio | PENDIENTE |

### Aportación 3

| Campo | Contenido |
|---|---|
| Problema identificado | PENDIENTE |
| Contribución realizada | PENDIENTE |
| Justificación técnica | PENDIENTE |
| Resultado obtenido | PENDIENTE |
| Enlace directo (issue, PR o commit) | PENDIENTE |
| Captura | PENDIENTE |

### Aportación 4

| Campo | Contenido |
|---|---|
| Problema identificado | PENDIENTE |
| Contribución realizada | PENDIENTE |
| Justificación técnica | PENDIENTE |
| Resultado obtenido | PENDIENTE |
| Enlace directo (issue, PR o commit) | PENDIENTE |
| Captura | PENDIENTE |

## 5. Aportaciones recibidas en este proyecto

No se han recibido aportaciones hasta ahora. El SRS v0.1, punto de partida de este proyecto, se elaboró con Evelin Cabrera Cabello en la práctica 01. Es un antecedente y no una aportación a este repositorio.

Se prepararon estas tareas para los compañeros:

| Issue | Tarea |
|---|---|
| [#36](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/36) | Participar en la prueba de usabilidad |
| [#37](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/37) | Agregar casos de prueba |
| [#38](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/38) | Buscar solicitudes por folio o texto |
| [#39](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/39) | Revisar la accesibilidad |
| [#40](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/40) | Revisar un componente |

### Reconocimiento

| Colaborador | Aportación | Pull request | Efecto en el proyecto |
|---|---|---|---|
| Ninguno todavía | | | |
