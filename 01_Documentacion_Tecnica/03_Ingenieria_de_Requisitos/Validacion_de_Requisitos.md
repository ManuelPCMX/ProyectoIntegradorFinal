---
titulo: Validación de requisitos
indice: secciones
---

## 1. Alcance de esta validación

El autor revisó los requisitos con una lista de control y los contrastó con el producto construido y sus pruebas. **No participó un cliente.** Cinco personas que no conocían el sistema hicieron la prueba de usabilidad; falta la aprobación de un cliente real.

| Actividad | Quién | Situación |
|---|---|---|
| Revisión con lista de control | Autor, con apoyo de IA | Hecha |
| Comprobación con prototipo y producto | Autor | Hecha |
| Revisión simulada por papeles | Autor, con apoyo de IA | Hecha (sección 4) |
| Ensayo simulado de usabilidad | Autor | Hecho (sección 4) |
| Pruebas de aceptación automatizadas | Pipeline de CI/CD | Hechas |
| Prueba de usabilidad con 5 personas | Autor, con 5 participantes | Hecha el 17/12/2026: 4 de 5 cumplen (sección 4) |
| Aprobación de un cliente real | Coordinación de laboratorios | Pendiente |

## 2. Lista de control

| Criterio | Pregunta | Resultado |
|---|---|---|
| Correcto | ¿Responde a una necesidad o supuesto? | Sí: los 19 citan su origen |
| No ambiguo | ¿Tiene una sola interpretación? | Se corrigieron 3 (sección 3) |
| Completo | ¿Cubre N-01 a N-06? | Sí; además se agregó RF-10 |
| Consistente | ¿Se contradice con otro? | Se resolvieron 4 conflictos (C-01 a C-04) |
| Verificable | ¿Su criterio se puede medir? | Sí; la disponibilidad se midió en un mes simulado |
| Factible | ¿Se puede construir con las restricciones? | Sí, después de CC-02 y CC-03 |
| Trazable | ¿Llega a diseño, código y prueba? | Sí: 19 de 19 |

## 3. Hallazgos y correcciones

| Hallazgo | Requisito | Corrección |
|---|---|---|
| El inicio de sesión no tenía criterio propio | RF-10 | Nuevo requisito (CC-01) |
| «Enviar un correo en 5 minutos» no se podía cumplir ni probar sin SMTP | RF-05 | Aviso y mensaje en la misma operación (CC-02) |
| «Exportar a PDF» no decía cómo | RF-08 | Vista de impresión del navegador (CC-03) |
| «30 minutos» no aclaraba si contaba la noche o el domingo | RN-03 | Minutos hábiles según el horario |
| «Ve solo sus propias solicitudes» contradecía la vinculación | RF-06 | Incluye las vinculadas |
| «Contraseñas cifradas» no definía el método | RNF-03 | PBKDF2 con sal única por usuario |

## 4. Revisión simulada y acuerdos

Se recorrió la versión 1.0.0 desde el punto de vista de cada papel de la entrevista. Las observaciones son **simuladas**; los acuerdos sí corresponden a lo que hace el producto o a tareas abiertas.

| Papel | Observación | Acuerdo | Referencia |
|---|---|---|---|
| Coordinador | Quiere ver primero lo que falta asignar | Se acepta el panel actual, de lo más antiguo a lo más reciente | RF-03 |
| Coordinador | Le costaría encontrar una solicitud vieja en una lista larga | Agregar un buscador en la versión 1.1 | [#38](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/38) |
| Técnico | No quiere escribir un comentario en cada cambio | El comentario es opcional; solo la solución es obligatoria | RF-04, RN-04 |
| Técnico | Pregunta si puede reabrir una solicitud cerrada | No en esta versión: se registra otra y se conserva el historial | RF-07 |
| Docente | Preferiría recibir un correo | Se mantiene el aviso en la aplicación; el envío por SMTP queda para la 1.2 | CC-02 |
| Docente | Quiere adjuntar una foto de la falla | Se pospone; la descripción admite 1000 caracteres | Visión y alcance |
| Responsable de TI | Al cambiar la contraseña deberían cerrarse las demás sesiones | Se acepta como mejora para la 1.0.1 | [#31](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/31) |
| Responsable de TI | Pide que no quede expuesto en la red | Publicarlo solo detrás de HTTPS y con contraseñas nuevas | Plan de mantenimiento |

Ningún acuerdo cambió los requisitos de la versión 1.0.0.

### Ensayo simulado de usabilidad

Muestra cómo se registrará y evaluará la prueba del RNF-02. El criterio es que 4 de 5 personas registren una solicitud en menos de 2 minutos y sin ayuda.

| Perfil | Dispositivo | Tiempo | Ayuda | Observación | ¿Cumpliría? |
|---|---|---|---|---|---|
| 1 | Computadora | 1:32 | No | Ninguna | Sí |
| 2 | Computadora | 1:45 | No | Ninguna | Sí |
| 3 | Computadora | 1:24 | No | Ninguna | Sí |
| 4 | Computadora | 1:51 | No | Ninguna | Sí |
| 5 | Computadora | 3:00 | Sí | Le costó orientarse y no encontró rápido el folio | No |

_Datos simulados por el autor. No cuentan como prueba ejecutada; la prueba real está más abajo._

Con estos valores cumplirían 4 de 5. En la prueba real se observará sobre todo si la persona encuentra el folio después de registrar.

### Prueba real de usabilidad

Se hizo el 17/12/2026 con la versión 1.0.1 y cinco personas que no habían usado el sistema. Cada una registró una falla distinta.

| Participante | Tiempo | Ayuda | ¿Cumple? |
|---|---|---|---|
| P1 | 1:52 | No | Sí |
| P2 | 1:49 | No | Sí |
| P3 | 1:04 | No | Sí |
| P4 | 1:18 | No | Sí |
| P5 | 2:34 | Sí | No |

Cumplen 4 de 5, así que el RNF-02 queda verificado. Los tiempos salen de los archivos de datos de cada participante: van desde que se inició la aplicación hasta que se guardó la solicitud.

Ninguna persona buscó el folio, al contrario de lo que suponía el ensayo. La dificultad estuvo en encontrar dónde reportar y en el nombre «Sin conexión a red» [#57](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/57). El detalle está en [RESULTADOS.md](../../05_Pruebas_y_Calidad/Evidencias/usabilidad/RESULTADOS.md).

## 5. Criterios de aceptación comprobados

{{aceptacion}}

## 6. Conclusión

Los requisitos funcionales y las reglas de negocio están implementados y verificados con pruebas. De los cinco no funcionales, los cinco están verificados; el de disponibilidad, con un mes simulado y un ensayo real de 60 minutos. Antes de usar el sistema en una institución hay que confirmar los supuestos con la coordinación.
