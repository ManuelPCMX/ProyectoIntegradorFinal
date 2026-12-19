# Video demostrativo

[Demostracion.mp4](Demostracion.mp4) muestra SIGSOP-Lab en uso y termina con la versión entregada, la 1.1.1.

| Requisito | Valor |
|---|---|
| Duración | 2 min 57 s |
| Resolución | 1280 × 720 (720p) |
| Formato | MP4 (H.264 y AAC), 15 MB |
| Contenido | La aplicación real: versión 1.0.1 narrada y versión 1.1.1 al final |

## Escenas

| Tiempo | Versión | Escena |
|---|---|---|
| 0:00 | 1.0.1 | Una persona solicitante inicia sesión y registra una falla; se crea la solicitud SOL-2026-0006 |
| 0:40 | 1.0.1 | Una segunda persona intenta registrar la misma falla: el sistema avisa del posible duplicado y se suma a la solicitud existente |
| 1:30 | 1.0.1 | La coordinación asigna un técnico y la prioridad |
| 1:50 | 1.0.1 | El técnico atiende y cierra la solicitud |
| 2:10 | 1.0.1 | Notificaciones del solicitante y reporte de la coordinación |
| 2:26 | 1.1.1 | Inicio de sesión en la versión entregada |
| 2:31 | 1.1.1 | El proceso se termina de golpe y la solicitud se consulta con SQL en la base H2 |
| 2:37 | 1.1.1 | Al reiniciar, la solicitud y su historial siguen completos |
| 2:47 | 1.1.1 | GitHub Actions: liberación de la 1.1.1 y prueba en seis versiones de navegador |

## Qué parte corresponde a cada versión

- **De 0:00 a 2:26:** la usó y narró el estudiante con la versión 1.0.1, antes de agregar la base de datos. Un rótulo lo indica en pantalla. Las pantallas y funciones son las mismas en la 1.1.1; en la interfaz solo cambió cómo se informan los errores internos.
- **De 2:26 al final:** es la versión 1.1.1. La grabó un programa, [grabar-recorrido.js](../herramientas/grabar-recorrido.js), que maneja la aplicación con el paquete publicado en la release. Lleva rótulos y no tiene voz.

[Recorrido_v1.1.1.mp4](Recorrido_v1.1.1.mp4) (1 min 10 s) es el recorrido completo de la 1.1.1. Repite todo el flujo en la versión entregada: registro, duplicado, asignación, cierre, reportes y base de datos.

## Edición

La grabación original duraba 4 min 46 s y medía 1348 × 680. Se editó con apoyo de Claude Code, usando Chrome:

- Se quitaron los tramos en los que la pantalla no cambiaba y no había voz.
- Los tramos sin narración (clics y escritura) se aceleraron 1.5 veces. Las partes narradas quedaron a velocidad normal.
- La imagen se llevó a 1280 × 720 sin recortarla. Las franjas sobrantes quedan arriba y abajo.
- El final mostraba el pipeline de la 1.0.1; se cambió por las escenas de la 1.1.1.
