# Disponibilidad y continuidad (RNF-04)

El RNF-04 pide 95 % de disponibilidad mensual, de lunes a sábado de 7:00 a 21:00. **Está verificado por simulación**: no hay un servidor institucional donde operar el sistema un mes, así que se simuló. Lo respalda un ensayo real de 60 minutos.

| Prueba | Tipo | Resultado |
|---|---|---|
| CP-49 · Mes de operación | Simulación | 98.21 % |
| CP-70 · Continuidad durante 60 minutos | Real | 99.94 %, sin pérdida de datos |

## Mes simulado (CP-49)

Se ejecutó el 19/12/2026 con el paquete publicado de la 1.1.1, en GitHub Actions ([ejecución 50452043825](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50452043825)).

| Real | Simulado |
|---|---|
| La aplicación en marcha | El calendario: 30 días, del 4/01/2027 al 2/02/2027, pasan en minutos |
| Las 4368 consultas a `/salud` | Los incidentes: su fecha, causa y duración son supuestos |
| Cada paro y reinicio, y las solicitudes registradas | |

Incidentes supuestos en horario hábil:

| Día | Hora | Sin servicio | Causa supuesta |
|---|---|---|---|
| 4 | 10:00 | 1 h | El proceso termina de golpe y el personal tarda en reiniciarlo |
| 10 | 12:00 | 3 h | Corte de electricidad |
| 16 | 8:00 | 2 h | Falla del equipo servidor |
| 25 | 7:00 | 30 min | Actualización dentro del horario |

| Medición | Resultado |
|---|---|
| Consultas, una cada 5 minutos simulados | 4368, con 78 fallidas en 4 cortes |
| Disponibilidad | **98.21 %** (mínimo 95 %) |
| Solicitudes registradas antes de cada paro | Las cuatro se conservan |
| Margen | El requisito admite 18.2 horas sin servicio en las 364 horas hábiles; se supusieron 6.5 |

Archivos: [resumen](mes-simulado-resumen.txt), [bitácora](mes-simulado-bitacora.txt) y [muestras](mes-simulado-muestras.tsv).

**Alcance.** El porcentaje depende de los incidentes supuestos: con más de 18.2 horas de paro no cumpliría. La simulación comprueba que la aplicación vuelve y conserva los datos después de cada incidente, y que el cálculo funciona. No predice la red, la electricidad ni el equipo de una institución.

```bash
cd 03_Software
./scripts/simular-mes.sh dist/sigsop-lab-1.1.1.zip simulacion
```

## Ensayo de continuidad (CP-70)

Se ejecutó la noche del 18/12/2026 con el mismo paquete ([ejecución 50447933097](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447933097)). Se consultó `/salud` cada segundo mientras se provocaban dos paros.

| Medición | Resultado |
|---|---|
| Consultas | 3600, con 2 fallidas, todas durante el mantenimiento |
| Disponibilidad | 99.94 % |
| Recuperación después de matar el proceso | 1 s; la solicitud SOL-2026-0006 se conserva |
| Recuperación después de detener, respaldar e iniciar | 2 s; la solicitud SOL-2026-0007 se conserva |

La falla provocada duró tan poco que ninguna consulta cayó en ella: el script reinicia el servicio enseguida. En una operación normal alguien tendría que notar la falla y reiniciarlo, y eso es lo que añade el mes simulado.

Archivos: [resumen](v1.1.1-60min-resumen.txt), [bitácora](v1.1.1-60min-bitacora.txt) y [muestras](v1.1.1-60min-muestras.tsv).

El ensayo también encontró un defecto: la 1.1.0 [no lo pasó](v1.1.0-local-fallida.txt), porque perdía solicitudes confirmadas ([#68](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/68)). La 1.1.1 lo corrige, y el pipeline repite un ensayo de 3 minutos antes de liberar cada versión.

## Medición en un servidor real

Al instalar el sistema en la institución, el responsable de TI puede medir el primer mes desde otro equipo de la red. Con menos de 28 días, o si falta más del 5 % de las consultas previstas, el script responde «SIN VEREDICTO».

```bash
./scripts/medir-disponibilidad.sh medir http://SERVIDOR:8080 disponibilidad.tsv 0 60
./scripts/medir-disponibilidad.sh resumen disponibilidad.tsv
```
