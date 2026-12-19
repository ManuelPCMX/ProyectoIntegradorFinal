# Video demostrativo

[Demostracion.mp4](Demostracion.mp4) muestra **SIGSOP-Lab 1.1.1, la versión entregada**, de principio a fin.

| Requisito | Valor |
|---|---|
| Versión | 1.1.1; se lee al pie de las páginas |
| Duración | 2 min 52 s |
| Resolución | 1280 × 720 (720p) |
| Formato | MP4 (H.264 y AAC), 10 MB |
| Contenido | La aplicación real en funcionamiento |

## Escenas

| Tiempo | Escena |
|---|---|
| 0:00 | Una persona solicitante inicia sesión y registra una falla; se crea la solicitud SOL-2026-0006 |
| 0:34 | Una segunda persona reporta la misma falla: el formulario valida los campos, el sistema avisa del posible duplicado y se suma a la solicitud existente |
| 1:23 | La coordinación asigna un técnico; la prioridad Alta es automática |
| 1:49 | El técnico atiende y cierra la solicitud |
| 2:07 | Notificaciones del solicitante y reporte de la coordinación |
| 2:26 | El proceso se termina de golpe y la solicitud se consulta con SQL en la base H2 |
| 2:32 | Al reiniciar, la solicitud y su historial siguen completos |
| 2:42 | GitHub Actions: liberación de la 1.1.1 y prueba en seis versiones de navegador |

## Cómo se hizo

- **Voz:** es la narración del estudiante, tomada de su [grabación original con la 1.0.1](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/blob/v1.1.0/06_Video_Demostrativo/Demostracion.mp4), donde el estudiante usa la aplicación directamente.
- **Imagen:** el mismo recorrido, repetido en la 1.1.1. Lo maneja un programa, [grabar-demostracion.js](../herramientas/grabar-demostracion.js), al ritmo de la narración; el punto naranja marca dónde hace clic. Un rótulo lo indica en pantalla.
- **Final, desde 2:26:** sale del recorrido automático y no tiene voz.

Se editó con apoyo de Claude Code. [Recorrido_v1.1.1.mp4](Recorrido_v1.1.1.mp4) (1 min 10 s) es ese recorrido completo, con rótulos.
