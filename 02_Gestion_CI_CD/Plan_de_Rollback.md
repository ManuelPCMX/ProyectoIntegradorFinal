---
titulo: Plan de rollback
indice: secciones
---

## 1. Cuándo revertir

| Situación | Acción |
|---|---|
| `/salud` no responde o informa otra versión | Reversión automática durante el despliegue |
| No se puede iniciar sesión o registrar | Revertir de inmediato |
| Aparece un problema de seguridad grave | Revertir, o detener el servicio si la versión anterior también lo tiene |
| Error menor con alternativa | No revertir; registrar el defecto |

La decisión la toma el responsable de TI y la informa a la coordinación.

## 2. Procedimiento

1. Anote el problema y la hora.
2. En `03_Software` del repositorio (el script no viene en el ZIP), ejecute:

```bash
./scripts/revertir.sh --destino /opt/sigsop          # última versión anterior exitosa
./scripts/revertir.sh 0.9.0 --destino /opt/sigsop    # una versión concreta
```

3. Compruebe: `./scripts/verificar-salud.sh http://127.0.0.1:8080 0.9.0`.
4. Entre al sistema y abra una solicitud reciente.
5. Registre el defecto como issue, con la versión y el fragmento del registro.

El script detiene la versión actual, respalda los datos, los adapta si hace falta, inicia la elegida y comprueba su salud.

## 3. Datos

La reversión **conserva** lo capturado.

| Cambio | Qué hace el script con los datos |
|---|---|
| De 1.1.x a 1.0.x | Copia la base a archivos TSV y guarda la base en `compartido/respaldos` |
| De 1.0.x a 1.1.x | Nada; la aplicación copia los TSV a la base al iniciar |
| Entre versiones 1.0.x, o entre versiones 1.1.x | Nada; usan el mismo formato |

> No regrese a la 1.1.0: puede perder datos si el proceso termina de golpe (DEF-08). Desde la 1.1.1, revierta a la 1.0.1.

Si una versión dañara los datos, se puede restaurar un respaldo en el mismo paso:

```bash
./scripts/revertir.sh 0.9.0 --destino /opt/sigsop \
    --respaldo /opt/sigsop/compartido/respaldos/ARCHIVO.tar.gz
```

> Restaurar un respaldo descarta lo capturado después de crearlo. Los datos reemplazados se guardan en una carpeta aparte.

Si una versión futura cambia el formato, sus notas deben indicarlo y agregar el procedimiento de migración.

## 4. Simulacro realizado

| Hora (UTC) | Acción | Versión | Resultado |
|---|---|---|---|
| 15:04:36 | Despliegue | 0.9.0 | Exitoso |
| 15:04:38 | Despliegue | 1.0.0 | Exitoso |
| 15:04:41 | Reversión desde 1.0.0 | 0.9.0 | Exitoso |

Se hizo el 16/12/2026 con las versiones publicadas ([ejecución 49827672476](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827672476)). `/salud` informó la versión 0.9.0 y la prueba de humo pasó.

![Ejecución del simulacro de rollback](Evidencias_de_Ejecucion/04-rollback.png)

El 17/12/2026 se repitió de 1.0.1 a 1.0.0, también correcto ([ejecución 50124722529](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124722529)).

### De base de datos a archivos TSV

El 18/12/2026 se ensayó el regreso de la 1.1.0 a la 1.0.1 con los paquetes publicados ([ejecución 50358144081](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50358144081)).

| Hora (UTC) | Acción | Versión | Resultado |
|---|---|---|---|
| 18:14:36 | Despliegue | 1.0.1 | Exitoso |
| 18:14:39 | Despliegue | 1.1.0 | Exitoso |
| 18:14:41 | Reversión | 1.0.1 | Exitoso |

Antes se probó en un equipo local con datos nuevos: se registró una solicitud en cada versión al pasar de 1.0.1 a 1.1.0, volver a 1.0.1 y subir otra vez. Las cuatro se conservaron, con folios consecutivos ([registro](Evidencias_de_Ejecucion/migracion-v1.1.0-local.txt)).

Con la 1.1.1 se repitió el regreso a la 1.0.1 ([ejecución 50447936507](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447936507)):

| Hora (UTC) | Acción | Versión | Resultado |
|---|---|---|---|
| 05:17:08 | Despliegue | 1.0.1 | Exitoso |
| 05:17:10 | Despliegue | 1.1.1 | Exitoso |
| 05:17:13 | Reversión | 1.0.1 | Exitoso |

### Reversión automática

Se probó el 17/12/2026 en un equipo local con un paquete armado solo para la prueba, antes de publicar la 1.0.1 real: llevaba ese número, pero contenía el JAR 1.0.0. `/salud` no informó la versión esperada, el despliegue terminó con error y la 1.0.0 volvió al servicio.

| Hora local | Acción | Versión | Resultado |
|---|---|---|---|
| 09:12:09 | Despliegue | 1.0.0 | Exitoso |
| 09:13:49 | Despliegue | 1.0.1 de prueba | Fallido |
| 09:14:03 | Reversión automática | 1.0.0 | Exitosa |

Registro completo: [reversion-automatica-local.txt](Evidencias_de_Ejecucion/reversion-automatica-local.txt).

## 5. Después de revertir

1. Escriba una prueba que reproduzca el problema.
2. Corrija y libere un parche, por ejemplo 1.0.1. No reutilice la etiqueta retirada.
3. Anote la causa y la corrección en el registro de cambios.
