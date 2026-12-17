# Verificación en Firefox (COL-01, issue #35)

CP-42 se ejecutó el 17/12/2026 en Firefox 162.0 sobre Ubuntu, en GitHub Actions: [ejecución 50092402162](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50092402162). Las mediciones están en [resultado.txt](resultado.txt).

| Pantalla | 360 px | 1366 px |
|---|---|---|
| Inicio de sesión | [Cumple](firefox-360-login.png) | [Cumple](firefox-1366-login.png) |
| Nueva solicitud | [Cumple](firefox-360-solicitudes-nueva.png) | [Cumple](firefox-1366-solicitudes-nueva.png) |
| Mis solicitudes | [Cumple](firefox-360-solicitudes.png) | [Cumple](firefox-1366-solicitudes.png) |
| Detalle de `SOL-2026-0001` | [Cumple](firefox-360-solicitudes-sol-2026-0001.png) | [Cumple](firefox-1366-solicitudes-sol-2026-0001.png) |

«Cumple» significa que no hay desplazamiento horizontal. Firefox no permite emular un teléfono, así que a 360 px solo se ajustó el ancho de la ventana.

La prueba se repite con el flujo [compatibilidad.yml](../../../../.github/workflows/compatibilidad.yml).
