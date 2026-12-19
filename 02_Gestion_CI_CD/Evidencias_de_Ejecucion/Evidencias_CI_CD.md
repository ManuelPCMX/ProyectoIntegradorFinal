---
titulo: Evidencias de ejecución de CI/CD
indice: secciones
---

## 1. Resumen

| Evidencia | Ejecución | Resultado |
|---|---|---|
| Liberación bloqueada por una prueba | [49821232713](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49821232713) | Fallida, como se esperaba |
| Corrección del defecto | [49821747220](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49821747220) | Correcta |
| Liberación y despliegue de 1.0.0 | [49827124020](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827124020) | Correcta, 8 trabajos |
| Rollback de 1.0.0 a 0.9.0 | [49827672476](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827672476) | Correcta |
| Liberación y despliegue de 1.0.1 | [50124158939](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124158939) | Correcta, 8 trabajos |
| Rollback de 1.0.1 a 1.0.0 | [50124722529](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124722529) | Correcta |
| Liberación y despliegue de 1.1.0 | [50357328439](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50357328439) | Correcta, 8 trabajos |
| Rollback de 1.1.0 a 1.0.1 | [50358144081](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50358144081) | Correcta |

La lista hasta la versión 1.0.0 está en [ejecuciones.tsv](ejecuciones.tsv): incluye también los tres primeros intentos, que fallaron por DEF-01 y DEF-02.

## 2. Una versión defectuosa no se libera

Al revisar el PR #28 se encontró una redirección abierta (DEF-05). Primero se escribió la prueba CP-46, que la reproduce, y se publicó la etiqueta candidata `v0.9.0-rc.1` **sin corregir el defecto**. La prueba falló y el pipeline omitió el empaquetado, la liberación y el despliegue.

![Ejecución fallida controlada de la versión candidata](01-liberacion-bloqueada.png)

```text
Pruebas ejecutadas: 41 · aprobadas: 40 · fallidas: 1
FALLÓ CP-46 · destino externo /\evil.example
```

El detalle está en [liberacion-bloqueada.txt](liberacion-bloqueada.txt).

## 3. Corrección

El commit `f5b1b8b` limita la redirección a rutas locales. La misma suite pasó completa.

![Ejecución correcta después de corregir DEF-05](02-correccion-exitosa.png)

## 4. Liberación de la versión 1.0.0

![Ejecución de la etiqueta v1.0.0](03-liberacion-v1.0.0.png)

![Release 1.0.0 con sus artefactos](05-release-v1.0.0.png)

## 5. Rollback

El flujo desplegó 0.9.0, actualizó a 1.0.0 y regresó a 0.9.0. Después de cada paso comprobó la versión en `/salud`.

| Hora (UTC) | Acción | Versión | Desde | Resultado |
|---|---|---|---|---|
| 15:04:36 | Despliegue | 0.9.0 | Ninguna | Exitoso |
| 15:04:38 | Despliegue | 1.0.0 | 0.9.0 | Exitoso |
| 15:04:41 | Reversión | 0.9.0 | 1.0.0 | Exitoso |

![Ejecución del simulacro de rollback](04-rollback.png)

### Pruebas locales de operación

| Prueba (17/12/2026) | Resultado | Registro |
|---|---|---|
| Un paquete defectuoso provoca la reversión automática | Volvió a 1.0.0 | [reversion-automatica-local.txt](reversion-automatica-local.txt) |
| Respaldo, daño intencional y restauración | Datos idénticos | [respaldo-y-restauracion-local.txt](respaldo-y-restauracion-local.txt) |

## 6. Versión 1.0.1

La etiqueta `v1.0.1` pasó los 8 trabajos y se desplegó en «pruebas». Después se ensayó el regreso a la 1.0.0.

![Ejecución de la etiqueta v1.0.1](07-liberacion-v1.0.1.png)

![Release 1.0.1 con sus artefactos](08-release-v1.0.1.png)

| Hora (UTC) | Acción | Versión | Desde | Resultado |
|---|---|---|---|---|
| 18:20:22 | Despliegue | 1.0.0 | Ninguna | Exitoso |
| 18:20:25 | Despliegue | 1.0.1 | 1.0.0 | Exitoso |
| 18:20:27 | Reversión | 1.0.0 | 1.0.1 | Exitoso |

![Ejecución del rollback de 1.0.1 a 1.0.0](09-rollback-v1.0.1.png)

## 7. Versión 1.1.0

La etiqueta `v1.1.0` pasó los 8 trabajos y se desplegó en «pruebas». Es la primera versión con base de datos, así que el rollback también comprueba el paso de la base a los archivos TSV de la 1.0.1.

![Ejecución de la etiqueta v1.1.0](10-liberacion-v1.1.0.png)

![Release 1.1.0 con sus artefactos](11-release-v1.1.0.png)

| Hora (UTC) | Acción | Versión | Desde | Resultado |
|---|---|---|---|---|
| 18:14:36 | Despliegue | 1.0.1 | Ninguna | Exitoso |
| 18:14:39 | Despliegue | 1.1.0 | 1.0.1 | Exitoso |
| 18:14:41 | Reversión | 1.0.1 | 1.1.0 | Exitoso |

![Ejecución del rollback de 1.1.0 a 1.0.1](12-rollback-v1.1.0.png)

En un equipo local se instaló la 1.0.1 y se hicieron tres cambios de versión seguidos, con una solicitud nueva en cada paso, y se conservaron todas: [migracion-v1.1.0-local.txt](migracion-v1.1.0-local.txt).

## 8. Versión 1.1.1

El ensayo de continuidad (CP-70) mostró que la 1.1.0 perdía solicitudes si el proceso terminaba de golpe: [registro del fallo](../../05_Pruebas_y_Calidad/Evidencias/continuidad/v1.1.0-local-fallida.txt). La 1.1.1 lo corrige y ahora el pipeline ejecuta ese ensayo antes de liberar.

![Ejecución de la etiqueta v1.1.1](13-liberacion-v1.1.1.png)

![Release 1.1.1 con sus artefactos](14-release-v1.1.1.png)

| Hora (UTC) | Acción | Versión | Desde | Resultado |
|---|---|---|---|---|
| 05:17:08 | Despliegue | 1.0.1 | Ninguna | Exitoso |
| 05:17:10 | Despliegue | 1.1.1 | 1.0.1 | Exitoso |
| 05:17:13 | Reversión | 1.0.1 | 1.1.1 | Exitoso |

![Ejecución del rollback de 1.1.1 a 1.0.1](15-rollback-v1.1.1.png)

La interfaz se comprobó en seis versiones de navegador:

![Ejecución en Chrome, Edge y Firefox](16-navegadores-v1.1.1.png)

El ensayo de 60 minutos terminó con 99.94 % de disponibilidad:

![Ensayo de continuidad de 60 minutos](17-continuidad-v1.1.1.png)

La simulación de un mes, con incidentes supuestos, dio 98.21 %:

![Simulación de un mes de operación](18-mes-simulado-v1.1.1.png)

## 9. Revisión técnica

El PR #28 incluye una revisión con tres hallazgos: DEF-05, MEJ-01 y MEJ-02. Es una autorrevisión con apoyo de IA y no sustituye la de un compañero.

![Pull request 28](06-revision-pr-28.png)
