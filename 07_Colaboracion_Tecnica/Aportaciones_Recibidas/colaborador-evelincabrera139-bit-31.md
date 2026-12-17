# Aportación de: Evelin Cabrera Cabello (@evelincabrera139-bit)

| Dato | Contenido |
|---|---|
| Issue | #31 |
| Pull request | #51 |
| Fecha | 17/12/2026 |
| Archivos modificados o revisados | `GestorDeSesiones`, `ControladorSesion`, `ControladorAdministracion`, `Rutas`, `PruebasWeb` |

## Problema encontrado

Cambiar o restablecer la contraseña no cerraba las sesiones abiertas del usuario (RNF-03). Quien hubiera entrado con la contraseña anterior conservaba el acceso hasta 30 minutos después de su última actividad.

## Qué aporté

El método `GestorDeSesiones.cerrarDeUsuario`, su uso en los dos controladores y la prueba CP-60 por HTTP.

## Justificación técnica

El cierre se hace en la capa web porque ahí viven las sesiones; así los servicios no dependen de ella. Se descartó guardar una versión de la contraseña en cada sesión, porque agrega un dato persistente para un gestor que solo trabaja en memoria.

## Resultado

Sin el cambio, CP-60 falla: «la otra sesión del usuario se cerró (esperado: 303, obtenido: 200)». Con el cambio, `./scripts/probar.sh` da 44 ejecutadas y 44 aprobadas, y `./scripts/verificar-calidad.sh` pasa.

## Uso de inteligencia artificial

Se usó Claude Code para el código, la prueba y este texto. Se verificó ejecutando la prueba antes y después del cambio.
