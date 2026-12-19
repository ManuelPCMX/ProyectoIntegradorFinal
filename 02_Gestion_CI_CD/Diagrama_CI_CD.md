---
titulo: Diagrama y descripción de CI/CD
indice: secciones
---

## 1. Diagrama

![Pipeline de integración, entrega y despliegue](Diagrama_CI_CD.png)

## 2. Cuándo se ejecuta

| Evento | Etapas |
|---|---|
| Pull request a `main` y cambio en `main` | Construcción, pruebas, calidad, CodeQL y empaquetado |
| Etiqueta `vX.Y.Z` | Lo anterior, más liberación y despliegue en «pruebas» |
| A petición (`desplegar.yml`) | Despliegue de una versión y simulacro de rollback |
| Pull request que cambia el producto (`compatibilidad.yml`) | Dos versiones de Chrome, Edge y Firefox (CP-42) |
| A petición (`disponibilidad.yml`) | Ensayo de continuidad de hasta 5 horas (CP-70) o mes simulado (CP-49) |

## 3. Etapas

| Etapa | Qué hace | Qué la detiene |
|---|---|---|
| Construcción | Compila con JDK 17 y 21 | Cualquier aviso de `javac` |
| Pruebas | 53 casos automatizados y prueba de carga | Una prueba fallida o un p95 mayor a 3 s |
| Calidad | Lint, documentación del código, búsqueda de secretos y dependencias | Cualquier incumplimiento |
| CodeQL | Análisis estático de seguridad | Un error del análisis |
| Empaquetado | JAR, ZIP, sumas SHA-256 y ensayo de continuidad de 3 minutos | Que falle una etapa anterior o se pierda una solicitud |
| Liberación | Publica la release | Que la etiqueta no coincida con `VERSION` |
| Despliegue | Instala el paquete publicado, revisa `/salud` y corre la prueba de humo | Versión incorrecta o prueba fallida |

Cada etapa necesita que las anteriores terminen bien. Por eso una versión con una prueba fallida no se puede empaquetar ni publicar.

Los avisos de CodeQL se publican en la pestaña de seguridad del repositorio; no bloquean la fusión por sí solos.

## 4. Entorno «pruebas»

Es temporal: GitHub Actions crea el equipo, instala la versión publicada, la verifica y lo elimina. Usa los mismos scripts que un servidor real. No hay un entorno de producción permanente.

## 5. Permisos y secretos

- El pipeline solo tiene permiso de lectura; la liberación agrega escritura únicamente en su trabajo.
- No se usan secretos propios, solo el token temporal de GitHub Actions.
- Los pull requests de personas externas se prueban sin permisos de escritura. La primera vez, el dueño del repositorio puede tener que aprobar la ejecución.

## 6. Retroalimentación

El resultado aparece en el pull request y en el resumen de cada ejecución. Los reportes de pruebas se conservan 30 días y la evidencia de despliegue 90; las copias relevantes están en `Evidencias_de_Ejecucion`. Si el despliegue falla, el flujo abre un issue.
