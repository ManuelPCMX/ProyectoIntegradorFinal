---
titulo: Manual de usuario
subtitulo: SIGSOP-Lab 1.1.1
---

## 1. Para qué sirve

SIGSOP-Lab reúne los reportes de fallas de los laboratorios de informática. Con él puede registrar una falla, saber quién la atiende y consultar cómo se resolvió.

| Si usted es… | Puede… | Vaya a |
|---|---|---|
| Docente, estudiante o personal | Registrar fallas y consultar las suyas | Sección 4 |
| Técnico | Atender y cerrar lo que tiene asignado | Sección 5 |
| Coordinador | Asignar, supervisar y generar reportes | Sección 6 |
| Administrador | Mantener usuarios y catálogos | Sección 7 |

Las capturas son de la versión 1.0.0 con datos ficticios; en la 1.1.1 las pantallas son iguales.

## 2. Requisitos y acceso

### Qué necesita

- Un navegador actualizado. Se comprobó en Chrome y Edge 158 y 159, y en Firefox 161 y 162.
- Computadora o celular, desde 360 px de ancho.
- La dirección del sistema y una cuenta. En una instalación local la dirección es `http://127.0.0.1:8080`.

### Iniciar sesión

1. Abra la dirección del sistema.
2. Escriba su usuario y su contraseña.
3. Presione **Iniciar sesión**.

![Pantalla de inicio de sesión](capturas/01-inicio-de-sesion.png)

Después de 5 intentos fallidos la cuenta se bloquea 15 minutos. Si olvidó su contraseña, pida al administrador que la restablezca.

### Cuentas de demostración

| Usuario | Contraseña | Rol |
|---|---|---|
| `docente1`, `alumno1` | `Usuario2026` | Solicitante |
| `tecnico1`, `tecnico2` | `Tecnico2026` | Técnico |
| `coordinacion` | `Coord2026` | Coordinador |
| `admin` | `Admin2026` | Administrador |

Son públicas y solo sirven para probar el sistema.

## 3. La pantalla

![Inicio de un solicitante](capturas/02-panel-solicitante.png)

| Elemento | Uso |
|---|---|
| Menú superior | Cambia según su rol |
| Número junto a «Notificaciones» | Avisos sin leer |
| **Mi cuenta** | Datos personales y cambio de contraseña |
| **Salir** | Cierra la sesión; también se cierra tras 30 minutos sin actividad |
| Folio, por ejemplo `SOL-2026-0004` | Abre el detalle de la solicitud |

### Estados de una solicitud

| Estado | Significa |
|---|---|
| Registrada | Se recibió y falta asignar un técnico |
| Asignada | Ya tiene un técnico responsable |
| En atención | El técnico está trabajando en ella |
| En espera | Está detenida, por ejemplo, por una pieza |
| Cerrada | Se resolvió y tiene su solución registrada |

En el celular, las listas aparecen como tarjetas:

![Mis solicitudes en un celular](capturas/17-celular.png)

## 4. Registrar y consultar una falla

### Registrar

1. Elija **Nueva solicitud**.
2. Seleccione laboratorio, equipo y tipo de falla. Si la falla no es de un equipo, elija «Sin equipo específico».
3. Describa qué ocurre, en 10 a 1000 caracteres.
4. Indique si afecta una clase en curso o deja todo el laboratorio sin servicio. Si responde **Sí**, la prioridad será Alta.
5. Presione **Registrar solicitud**.

![Formulario con un ejemplo](capturas/03-nueva-solicitud.png)

> **Ejemplo de buena descripción:** «El equipo LR-PC05 no abre el simulador de redes; muestra un error al iniciar». Evite «no sirve».

El sistema muestra el folio. Guárdelo para dar seguimiento.

![Solicitud registrada con su folio](capturas/05-solicitud-registrada.png)

### Si alguien ya reportó la falla

Verá **Posibles duplicados**. Elija una opción:

- **Es la misma falla: vincularme.** No se crea otra solicitud y usted recibirá los avisos de la existente.
- **Es distinta: registrar de todos modos.** Se crea una nueva y se conserva lo que escribió.

![Aviso de posibles duplicados](capturas/06-posible-duplicado.png)

### Consultar el avance

1. Elija **Mis solicitudes**. Puede filtrar por estado.
2. Abra el folio. A la derecha aparece el historial con fechas, personas y comentarios.

![Solicitud cerrada con su historial y solución](capturas/11-solicitud-cerrada.png)

### Notificaciones

Recibirá un aviso cuando su solicitud se registre, se asigne y se cierre. **Marcar todas como leídas** quita el contador.

![Lista de notificaciones](capturas/12-notificaciones.png)

### Cambiar la contraseña

En **Mi cuenta**, escriba la contraseña actual y dos veces la nueva. Debe tener de 8 a 64 caracteres, con letras y números. Al guardarla se cierran sus sesiones en otros equipos.

![Mi cuenta](capturas/16-mi-cuenta.png)

## 5. Técnico: atender y cerrar

Al entrar verá cuántas solicitudes tiene por iniciar, en atención y en espera.

![Inicio del técnico](capturas/09-panel-tecnico.png)

1. Abra una solicitud desde la lista.
2. Presione **Iniciar / reanudar atención**. El comentario es opcional.
3. Si debe detenerse, use **Poner en espera** y explique el motivo.
4. Para informar un avance sin cambiar el estado, use **Agregar comentario**.
5. Al terminar, describa la **Solución aplicada** y presione **Cerrar solicitud**.

![Acciones del técnico](capturas/10-atender-y-cerrar.png)

La solución es obligatoria y una solicitud cerrada no se puede reabrir. Si la falla vuelve, registre otra.

## 6. Coordinador: asignar y supervisar

El inicio muestra lo pendiente de asignar, de lo más antiguo a lo más reciente.

![Inicio de la coordinación](capturas/07-panel-coordinacion.png)

### Asignar

1. Abra una solicitud pendiente.
2. Elija el técnico responsable.
3. Elija prioridad Media o Baja. Si la falla tiene impacto, la prioridad es Alta y no se puede cambiar.
4. Presione **Guardar asignación**.

![Asignar una solicitud](capturas/08-asignar.png)

Para reasignar, repita los pasos con otro técnico. El cambio queda en el historial.

> Una solicitud Alta debe asignarse en 30 minutos hábiles (lunes a sábado de 7:00 a 21:00). Si tarda más, aparece como **vencida**.

### Reportes

1. Elija **Reportes**.
2. Seleccione fechas, laboratorio, tipo de falla, técnico o estado y presione **Aplicar filtros**.
3. Use **Exportar CSV** para abrirlo en una hoja de cálculo o **Imprimir / Guardar como PDF** y elija «Guardar como PDF» en el navegador.

![Reporte con una solicitud vencida resaltada](capturas/13-reportes.png)

## 7. Administrador: usuarios y catálogos

### Usuarios

1. Elija **Usuarios**.
2. En **Nuevo usuario**, capture usuario, nombre, correo, rol y una contraseña temporal. Presione **Crear usuario**.
3. Con **Editar** puede cambiar los datos y el rol, dar de baja la cuenta o restablecer la contraseña. Restablecerla también desbloquea la cuenta y cierra las sesiones de ese usuario.

![Administración de usuarios](capturas/14-usuarios.png)

Una cuenta dada de baja no puede entrar, pero su historial se conserva.

### Catálogos

En **Catálogos** se mantienen laboratorios, equipos y tipos de falla. Cambie el texto y presione **Guardar**, o use **Agregar** para un registro nuevo. **Dar de baja** deja de ofrecerlo en el formulario sin afectar las solicitudes anteriores.

![Catálogos](capturas/15-catalogos.png)

## 8. Errores frecuentes

| Mensaje o situación | Causa | Qué hacer |
|---|---|---|
| «Revise los campos marcados: la solicitud no se guardó» | Falta un dato | Corrija los campos en rojo; lo demás se conserva |
| Usuario o contraseña incorrectos | Error al escribir o cuenta dada de baja | Revise mayúsculas; si continúa, pida ayuda al administrador |
| Cuenta bloqueada | 5 intentos fallidos | Espere 15 minutos o pida restablecer la contraseña |
| «Acceso denegado» | La función es de otro rol o la solicitud no es suya | Vuelva al inicio |
| «El formulario caducó» | La página estuvo abierta demasiado tiempo | Recargue y vuelva a enviar |
| «Describa la solución aplicada» | Se intentó cerrar sin solución | Escriba al menos 10 caracteres |
| «Código de incidente» | Error inesperado | Anote el código y avise al responsable de TI |
| La página no abre | El servicio está detenido | Avise al responsable de TI |

![Campos con errores](capturas/04-errores-de-captura.png)

![Acceso denegado](capturas/18-acceso-denegado.png)

## 9. Limitaciones

- Los avisos aparecen dentro del sistema; no se envían correos.
- No se pueden adjuntar fotografías ni reabrir solicitudes.
- La lista se filtra por estado, pero no tiene buscador.
- Si muchas personas entran al mismo tiempo, el acceso puede tardar varios segundos.
