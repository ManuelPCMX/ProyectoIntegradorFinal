# Aportación de: Evelin Cabrera Cabello (@evelincabrera139-bit)

| Dato | Contenido |
|---|---|
| Issue | #37 y #50 |
| Pull request | #52 |
| Fecha | 17/12/2026 |
| Archivos modificados o revisados | `HorarioAtencion`, `PruebasDeCompaneros`; revisado: `ServicioReportes` |

## Problema encontrado

`HorarioAtencion.minutosHabilesEntre` descartaba los segundos de cada día. Una solicitud Alta asignada a los 31 minutos hábiles, pero al día siguiente, contaba como 30 y no se marcaba vencida (RN-03, RF-08). Además, ninguna prueba combinaba los seis filtros del reporte.

## Qué aporté

Las pruebas CP-61 (segundos al cruzar la noche y un domingo) y CP-62 (seis filtros a la vez), y la corrección del cálculo.

## Justificación técnica

La duración se acumula completa y se convierte a minutos una sola vez, al final. Se descartó guardar las fechas sin segundos, porque cambiaría los datos registrados y movería el límite de RN-03.

## Resultado

Sin la corrección, CP-61 falla: «lunes a martes: 9:30 + 21:30 (esperado: 31, obtenido: 30)». CP-62 pasó desde el inicio. Con la corrección, `./scripts/probar.sh` da 45 ejecutadas y 45 aprobadas, y `./scripts/verificar-calidad.sh` pasa.

## Uso de inteligencia artificial

Se usó Claude Code para el código, las pruebas y este texto. Se verificó ejecutando las pruebas antes y después del cambio.
