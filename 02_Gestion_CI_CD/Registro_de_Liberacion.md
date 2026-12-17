---
titulo: Registro de liberación
indice: secciones
---

## 1. Versión 1.0.0

| Dato | Valor |
|---|---|
| Etiqueta y commit | `v1.0.0`, `20adecb` |
| Publicación | 16/12/2026, 15:03:58 UTC |
| Autor | José Manuel Carpio Peña |
| Release | [github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.0.0](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.0.0) |
| Pipeline | [Ejecución 49827124020](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827124020) |
| Cambios | Patrón State, prueba de carga y verificación responsiva |
| Compatibilidad | Mismo formato de datos que la 0.9.0 |

### Artefactos

| Archivo | SHA-256 |
|---|---|
| `sigsop-lab-1.0.0.zip` | `fef1f34f031b239010b9e1ed86e88a1c2df5dc53acc54318ecb905d1ba78b583` |
| `sigsop-lab-1.0.0.jar` | `d123bf1c9b864cff14606c8ac02c94f079e01e63bb1d58f1f8505a4656168437` |

### Lista de salida

| Control | Resultado |
|---|---|
| Compila en JDK 17 y 21 sin avisos | Cumple |
| Pruebas automatizadas | 43 de 43 |
| Prueba de carga en CI | p95 = 186 ms, 0 errores |
| Secretos y dependencias externas | Ninguno |
| Defectos críticos abiertos | 0 |
| Etiqueta igual a `VERSION` | Cumple |
| Despliegue en «pruebas» | Salud y prueba de humo correctas |
| Rollback | Probado |
| Usabilidad con 5 personas | **Pendiente** |
| Compatibilidad con Firefox | **Pendiente** al liberar; comprobada el 17/12/2026 en Firefox 162 |

**Decisión.** Se liberó con dos comprobaciones pendientes porque no hay defectos críticos y el uso previsto es académico. Antes de un uso institucional deben completarse.

## 2. Versión 0.9.0

| Dato | Valor |
|---|---|
| Etiqueta y commit | `v0.9.0`, `eac09f3` |
| Publicación | 16/12/2026, 14:41:32 UTC |
| Pipeline | [Ejecución 49822298617](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49822298617) |
| Contenido | Primera versión con todas las funciones |

## 3. Versión candidata rechazada

`v0.9.0-rc.1` (commit `576bbf1`) **no se publicó**. CP-46 detectó DEF-05 y el pipeline se detuvo ([ejecución 49821232713](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49821232713)).

## 4. Documentos posteriores

Los documentos del repositorio se terminaron después de publicar la versión 1.0.0 para poder citar resultados reales. Están en la rama `main` y no cambian el producto liberado.
