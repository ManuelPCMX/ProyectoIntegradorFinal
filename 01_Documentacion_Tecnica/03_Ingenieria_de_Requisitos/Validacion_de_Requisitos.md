---
titulo: Validación de requisitos
indice: secciones
---

## 1. Alcance de esta validación

El autor revisó los requisitos con una lista de control y los contrastó con el producto construido y sus pruebas. **No participó un cliente ni hubo usuarios reales**, así que la validación está incompleta.

| Actividad | Quién | Situación |
|---|---|---|
| Revisión con lista de control | Autor, con apoyo de IA | Hecha |
| Comprobación con prototipo y producto | Autor | Hecha |
| Revisión simulada por papeles | Autor, con apoyo de IA | Hecha (sección 4) |
| Ensayo simulado de usabilidad | Autor | Hecho (sección 4) |
| Pruebas de aceptación automatizadas | Pipeline de CI/CD | Hechas |
| Prueba de usabilidad con 5 personas | Compañeros | Pendiente ([#36](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/36)) |
| Aprobación de un cliente real | Coordinación de laboratorios | Pendiente |

## 2. Lista de control

| Criterio | Pregunta | Resultado |
|---|---|---|
| Correcto | ¿Responde a una necesidad o supuesto? | Sí: los 19 citan su origen |
| No ambiguo | ¿Tiene una sola interpretación? | Se corrigieron 3 (sección 3) |
| Completo | ¿Cubre N-01 a N-06? | Sí; además se agregó RF-10 |
| Consistente | ¿Se contradice con otro? | Se resolvieron 4 conflictos (C-01 a C-04) |
| Verificable | ¿Su criterio se puede medir? | Sí; 2 aún no se han medido |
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

_Datos simulados por el autor. No cuentan como prueba ejecutada: CP-48 sigue pendiente._

Con estos valores cumplirían 4 de 5. En la prueba real se observará sobre todo si la persona encuentra el folio después de registrar.

## 5. Criterios de aceptación comprobados

{{aceptacion}}

## 6. Conclusión

Los requisitos funcionales y las reglas de negocio están implementados y verificados con pruebas. De los cinco no funcionales, dos están verificados, uno es parcial y dos siguen sin medirse. Antes de usar el sistema en una institución hay que confirmar los supuestos con la coordinación y hacer la prueba de usabilidad.
