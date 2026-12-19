---
titulo: Registro de liberación
indice: secciones
---

## 1. Versión 1.1.1

| Dato | Valor |
|---|---|
| Etiqueta y commit | `v1.1.1`, `77359f5` |
| Publicación | 19/12/2026, 05:15:25 UTC (18/12, 23:15 hora del centro de México) |
| Autor | José Manuel Carpio Peña |
| Release | [github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.1.1](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.1.1) |
| Pipeline | [Ejecución 50447279868](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447279868) |
| Cambios | DEF-08, pérdida de datos tras un corte; CP-70 en el pipeline |
| Compatibilidad | Abre la base de la 1.1.0 sin conversión; copia sola los datos de las 1.0.x |

| Archivo | SHA-256 |
|---|---|
| `sigsop-lab-1.1.1.zip` | `d8b1494446948f465d552b919cbda5d2b17c02c36bf47c821837f7b1011d0cce` |
| `sigsop-lab-1.1.1.jar` | `1ab58dbbbd8571140ba2efba6ae540bc225052fd5c71f87b5f802e87129e8a90` |

| Control | Resultado |
|---|---|
| Compila en JDK 17 y 21 sin avisos | Cumple |
| Pruebas automatizadas | 53 de 53 |
| Prueba de carga en CI | p95 = 447 ms, 0 errores |
| Ensayo de continuidad | 60 minutos, 99.94 %, sin pérdida de datos ([ejecución 50447933097](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447933097)) |
| Navegadores | Dos versiones de Chrome, Edge y Firefox ([ejecución 50446663431](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50446663431)) |
| Dependencias externas | Solo H2 2.4.240, verificada con SHA-256 |
| Defectos críticos abiertos | 0 |
| Despliegue en «pruebas» | Salud y prueba de humo correctas |
| Rollback a la 1.0.1 | Probado ([ejecución 50447936507](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447936507)) |
| Disponibilidad mensual | 98.21 % en un mes **simulado** ([ejecución 50452043825](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50452043825)) |

## 2. Versión 1.1.0

> Retirada: use la 1.1.1. Puede perder solicitudes confirmadas si el proceso termina de golpe (DEF-08, [#68](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/68)).

| Dato | Valor |
|---|---|
| Etiqueta y commit | `v1.1.0`, `656000f` |
| Publicación | 18/12/2026, 18:12:06 UTC |
| Autor | José Manuel Carpio Peña |
| Release | [github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.1.0](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.1.0) |
| Pipeline | [Ejecución 50357328439](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50357328439) |
| Cambios | CC-05, base de datos relacional; CC-06, un diagrama por caso de uso; MEJ-01 |
| Compatibilidad | Copia sola los datos de las 1.0.x; se exportan a TSV para volver |

| Archivo | SHA-256 |
|---|---|
| `sigsop-lab-1.1.0.zip` | `baf235c0fdf70ec4ffc9e4bda1f3d2e6ea623810ba1e9c60b0d139bc3d46f392` |
| `sigsop-lab-1.1.0.jar` | `2cd0d44b937fb2bd0460660a057df540f36d76832707d79409625494fd261df4` |

| Control | Resultado |
|---|---|
| Compila en JDK 17 y 21 sin avisos | Cumple |
| Pruebas automatizadas | 53 de 53 |
| Prueba de carga en CI | p95 = 444 ms, 0 errores |
| Dependencias externas | Solo H2 2.5.252, verificada con SHA-256 |
| Defectos críticos abiertos | 0 |
| Despliegue en «pruebas» | Salud y prueba de humo correctas |
| Rollback a la 1.0.1 | Probado ([ejecución 50358144081](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50358144081)) |

## 3. Versión 1.0.1

| Dato | Valor |
|---|---|
| Etiqueta y commit | `v1.0.1`, `0820d0d` |
| Publicación | 17/12/2026, 18:19:36 UTC |
| Autor | José Manuel Carpio Peña, con aportaciones de evelincabrera139-bit |
| Release | [github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.0.1](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.0.1) |
| Pipeline | [Ejecución 50124158939](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124158939) |
| Cambios | DEF-06, DEF-07 y cierre de sesiones al cambiar la contraseña |
| Compatibilidad | Mismo formato de datos que la 1.0.0 |

| Archivo | SHA-256 |
|---|---|
| `sigsop-lab-1.0.1.zip` | `6b49fd6566fea8babd6e3a11e837ca9a72d5a7792002e6445fecd64aa11a709c` |
| `sigsop-lab-1.0.1.jar` | `e14041277d5644488385a3337600fd6e2ce0cda35b108380526420a499c1157c` |

| Control | Resultado |
|---|---|
| Compila en JDK 17 y 21 sin avisos | Cumple |
| Pruebas automatizadas | 47 de 47 |
| Prueba de carga en CI | p95 = 232 ms, 0 errores |
| Defectos críticos abiertos | 0 |
| Despliegue en «pruebas» | Salud y prueba de humo correctas |
| Rollback a la 1.0.0 | Probado ([ejecución 50124722529](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124722529)) |
| Usabilidad con 5 personas | Hecha después de liberar: 4 de 5 cumplen |

## 4. Versión 1.0.0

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

## 5. Versión 0.9.0

| Dato | Valor |
|---|---|
| Etiqueta y commit | `v0.9.0`, `eac09f3` |
| Publicación | 16/12/2026, 14:41:32 UTC |
| Pipeline | [Ejecución 49822298617](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49822298617) |
| Contenido | Primera versión con todas las funciones |

## 6. Versión candidata rechazada

`v0.9.0-rc.1` (commit `576bbf1`) **no se publicó**. CP-46 detectó DEF-05 y el pipeline se detuvo ([ejecución 49821232713](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49821232713)).

## 7. Documentos posteriores

Los documentos del repositorio se terminaron después de publicar cada versión para poder citar resultados reales. Están en la rama `main` y no cambian el producto liberado.
