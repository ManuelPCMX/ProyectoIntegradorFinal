---
titulo: Registro de cambios relevantes
indice: secciones
---

## 1. Resumen

Este registro explica los cambios que más afectaron al producto. El historial por versión está en [CHANGELOG.md](CHANGELOG.md).

{{cambios}}

## 2. CC-01 · Inicio de sesión como requisito

| Aspecto | Detalle |
|---|---|
| Situación anterior | El SRS v0.1 mencionaba el inicio de sesión solo como caso auxiliar |
| Cambio | Nuevo requisito RF-10 con criterio de aceptación |
| Impacto | Historia HU-10, `ServicioAutenticacion`, `GestorDeSesiones` y 4 casos de prueba |
| Riesgo | Aumentar el alcance; se aceptó porque RNF-03 ya lo exigía |
| Referencia | [#41](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/41), [#11](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/11), PR #28 |

## 3. CC-02 · Avisos sin SMTP

| Aspecto | Detalle |
|---|---|
| Situación anterior | RF-05 pedía enviar un correo en 5 minutos |
| Cambio | Aviso dentro de la aplicación y mensaje en un buzón de salida |
| Impacto | `NotificadorEnAplicacion`, pantalla de notificaciones, criterio de RF-05 y CP-15 |
| Riesgo | Quien no entra a la aplicación no se entera; se documentó como limitación |
| Referencia | [#25](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/25), PR #26 y PR #28 |

## 4. CC-03 · PDF mediante impresión

| Aspecto | Detalle |
|---|---|
| Situación anterior | RF-08 pedía exportar a PDF sin indicar cómo |
| Cambio | Botón «Imprimir / Guardar como PDF» con una hoja de estilos para impresión |
| Impacto | Vista del reporte y manual; el producto sigue sin dependencias |
| Riesgo | El resultado puede variar un poco entre navegadores |
| Referencia | [#42](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/42), PR #28 |

## 5. CC-04 · Estados con el patrón State

| Aspecto | Detalle |
|---|---|
| Situación anterior | Las reglas de estado estaban en 6 `switch` de 2 clases |
| Cambio | Jerarquía `EstadoDeSolicitud` |
| Impacto | 6 archivos; `ServicioSolicitudes` baja de 55 a 42 puntos de decisión |
| Riesgo | Cambiar el comportamiento sin notarlo; se cubrió con CP-43 y CP-47 antes de empezar |
| Referencia | [#13](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/13), [PR #32](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/32) |

## 6. Corrección de seguridad DEF-05

| Aspecto | Detalle |
|---|---|
| Situación anterior | Después de iniciar sesión, `destino=/\sitio` llevaba a un sitio externo |
| Cambio | `Respuesta.esRutaLocal` acepta solo rutas locales |
| Impacto | Inicio de sesión; ninguna versión publicada contenía el defecto |
| Verificación | CP-46 falló antes y pasó después de corregir |
| Referencia | [#29](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/29), commits `576bbf1` y `f5b1b8b` |

## 7. Correcciones de la versión 1.0.1

| Aspecto | Detalle |
|---|---|
| Situación anterior | Una solicitud vencida podía no marcarse, las demás sesiones seguían abiertas al cambiar la contraseña y un envío podía perderse después de una redirección |
| Cambio | Duración acumulada en `HorarioAtencion`, `GestorDeSesiones.cerrarDeUsuario` y `Connection: close` en `ServidorWeb` |
| Impacto | Reportes y sesiones; los reportes pueden mostrar más solicitudes vencidas que antes |
| Verificación | CP-60, CP-61 y CP-63 fallan con el código anterior y pasan con el nuevo |
| Referencia | [#50](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/50), [#31](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/31), [#54](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/54); PR #51, #52 y #55 |

## 8. CC-05 · Base de datos relacional

| Aspecto | Detalle |
|---|---|
| Origen | Observación de la revisión del proyecto del 18/12/2026 |
| Situación anterior | Los datos estaban en archivos TSV, sin transacciones ni comprobación de referencias |
| Cambio | Base H2 embebida con 8 tablas; nuevos repositorios por JDBC, transacciones y migración en ambos sentidos |
| Impacto | Paquetes `persistencia` y `config`, scripts de operación y pruebas. Las pantallas y las reglas del dominio no cambian |
| Riesgo | Perder datos al actualizar o revertir; se cubrió con CP-64, CP-65 y un ensayo local de tres cambios de versión |
| Costo | Una dependencia externa y respuestas más lentas: medidas el mismo día en el mismo equipo, la 1.0.1 dio un p95 de 1241 ms y la 1.1.0 de 1842 ms (límite: 3000 ms) |
| Referencia | [#63](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/63), PR #65, versión 1.1.0 |
| Corrección posterior | La 1.1.1 cambia H2 2.5.252 por 2.4.240, porque la primera perdía datos tras un corte ([#68](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/68)) |

## 9. CC-06 · Un diagrama por caso de uso

| Aspecto | Detalle |
|---|---|
| Origen | Observación de la revisión del proyecto del 18/12/2026 |
| Situación anterior | El documento solo tenía un diagrama general para los ocho casos |
| Cambio | Ocho diagramas, de CU-01 a CU-08, junto a la especificación de cada caso |
| Impacto | `Casos_de_Uso.pdf` y el catálogo de diagramas; el producto no cambia |
| Referencia | [#64](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/64), PR #65 |
