---
titulo: Elicitación y análisis de requisitos
indice: secciones
---

## 1. Cómo se obtuvo la información

Se usaron dos técnicas: el análisis de la problemática planteada en la materia y una entrevista **simulada** con los cuatro papeles que intervienen en el proceso.

> No se entrevistó a un cliente real. La práctica 01, hecha con Evelin Cabrera Cabello, registró diez respuestas simuladas breves. En esta versión el autor, con apoyo de IA, las desarrolló como conversación sin agregar requisitos. Las respuestas son supuestos (S-01 a S-10) y deben confirmarse antes de usar el sistema en una institución.

### Preparación

| Aspecto | Decisión |
|---|---|
| Objetivo | Entender cómo se reportan, asignan, atienden y cierran las fallas |
| Tipo | Semiestructurada: preguntas base y repreguntas |
| Papeles | Coordinador de laboratorios, técnico de soporte, docente y responsable de TI |
| Orden | De lo general a lo concreto: proceso actual, último caso, problemas y expectativas |
| Cuidado | No mencionar la solución hasta el final, para no dirigir las respuestas |

## 2. Entrevista simulada

### Coordinador de laboratorios

**¿Cómo se enteran de que algo falló en un laboratorio?**  
Depende de quién lo note. Unos me escriben, otros me llaman y muchos paran al técnico en el pasillo. No hay un lugar donde quede todo. **(S-01)**

**¿Y qué pasa cuando el aviso llega directo al técnico?**  
Que yo no me entero. A veces mando a alguien y resulta que el otro técnico ya estaba en eso.

**¿Quién decide a quién le toca cada falla?**  
En teoría yo, porque sé quién está libre. En la práctica, los maestros buscan al técnico que ya conocen. **(S-03)**

**Si llegan dos reportes al mismo tiempo, ¿cuál va primero?**  
El que tenga un grupo detenido. Un laboratorio completo sin red no puede esperar; una computadora con el teclado dañado, sí. **(S-04)**

**¿Qué información necesita para supervisar?**  
Cuántas fallas hubo por laboratorio, de qué tipo, quién las atendió y cuánto tardaron. Hoy no lo puedo contestar sin preguntarle a cada quien. **(S-08)**

**¿Sabe cuántos reportes reciben por semana?**  
No. Nadie lleva la cuenta, y ese es parte del problema.

### Técnico de soporte

**Cuando recibe un reporte, ¿qué dato le falta con más frecuencia?**  
El lugar. Me dicen «no sirve la máquina de la esquina» y tengo que regresar a preguntar en qué laboratorio, qué equipo y qué hace exactamente. **(S-02)**

**¿Le ha pasado que varias personas reporten lo mismo?**  
Cuando se cae la red, todos. Me llegan mensajes por la misma falla y los contesto uno por uno.

**¿Dónde anota lo que hizo para resolver una falla?**  
En ningún lado, me acuerdo. Si la falla vuelve y la atiende otro compañero, empieza de cero.

**¿Qué le molestaría de un sistema para esto?**  
Que me haga llenar un formulario largo por cada cosa. Si es marcar que ya empecé y escribir qué hice al terminar, está bien.

### Docente

**Cuénteme la última vez que reportó una falla.**  
El proyector no daba imagen y ya tenía al grupo sentado. Le avisé a un técnico, di la clase sin proyector y después nunca supe si lo arreglaron.

**¿Cuánto suele tardar la atención?**  
No hay un tiempo. A veces llegan pronto y a veces nadie responde. **(S-05)**

**¿Qué le gustaría saber después de reportar?**  
Que sí lo recibieron, quién lo va a ver y cuándo quedó. Con eso decido si cambio de salón. **(S-06)**

**¿Desde dónde haría el reporte?**  
Desde la computadora del laboratorio si funciona; si no, desde el celular. Los alumnos seguro usarían el celular. **(S-07)**

**¿Qué haría que no lo usara?**  
Que tarde más que mandar un mensaje.

### Responsable de TI

**¿Se podrían usar las cuentas institucionales para entrar?**  
Hay correos institucionales, pero no puedo asegurar que se puedan integrar. Yo no contaría con eso al principio. **(S-09)**

**¿Con qué equipo y presupuesto se cuenta?**  
Con un servidor local modesto y sin dinero para licencias. Si pide una base de datos de pago, no va. **(S-10)**

**¿Qué le preocupa de instalar un sistema nuevo?**  
Que quede abierto sin contraseña o que nadie sepa respaldarlo.

### Qué se concluyó

| ID | Supuesto | Necesidad | Requisitos que origina |
|---|---|---|---|
| S-01 | Se reporta por varios canales y no hay registro único | N-01, N-02 | RF-01, RF-02 |
| S-02 | Faltan laboratorio, equipo y una descripción clara | N-01 | RF-01, RNF-02, RN-01 |
| S-03 | Asigna el coordinador, aunque a veces contactan directo al técnico | N-03 | RF-03, RN-02 |
| S-04 | Primero va lo que deja un laboratorio sin servicio o afecta una clase | N-03 | RF-01, RF-03, RN-03 |
| S-05 | No hay tiempo definido y muchas veces no hay respuesta | N-04 | RNF-04 |
| S-06 | Interesa saber si se recibió, quién atiende y cuándo se resolvió | N-04, N-05 | RF-05, RF-06, RN-04 |
| S-07 | Se reportaría desde la computadora del laboratorio y el celular | N-01 | RNF-02, RNF-05 |
| S-08 | Se necesitan solicitudes por laboratorio, falla y técnico, y tiempos | N-06 | RF-08 |
| S-09 | Hay correos institucionales; no se confirma si se pueden integrar | Acceso | RF-09, RF-10, RNF-03 |
| S-10 | Servidor limitado y sin presupuesto para licencias | Restricción | RNF-01 |

Los números de los requisitos, como 3 segundos, 50 usuarios o 30 minutos, son estimaciones del autor: nadie los dijo en la entrevista.

Para hacer la entrevista con personas reales está lista la [guía de entrevista](Guia_de_Entrevista.md).

## 3. Clasificación de los requisitos

| Clase | Requisitos |
|---|---|
| Funcionales del proceso | RF-01 a RF-08 |
| Funcionales de administración y acceso | RF-09 y RF-10 |
| No funcionales del producto | RNF-01 rendimiento, RNF-02 usabilidad, RNF-03 seguridad, RNF-05 compatibilidad |
| No funcionales de operación | RNF-04 disponibilidad |
| Reglas de negocio | RN-01 a RN-04 |

## 4. Prioridad

Se marcaron con prioridad **Alta** los requisitos sin los cuales el problema continúa: registro, duplicados, asignación, seguimiento, consulta, cierre, acceso y seguridad. La usabilidad también es Alta, porque un formulario difícil devolvería a las personas al celular y las llamadas. Los avisos, los reportes y la administración son de prioridad **Media**: mejoran el servicio, pero el proceso funciona sin ellos.

{{requisitos-resumen}}

## 5. Dependencias

| Requisito | Depende de | Motivo |
|---|---|---|
| RF-02 | RF-01, RF-09 | Compara contra solicitudes y catálogos existentes |
| RF-03 | RF-01, RF-09, RN-02, RN-03 | Necesita una solicitud y técnicos activos |
| RF-04 y RF-07 | RF-03, RN-04 | Solo actúa el técnico asignado |
| RF-05 | RF-01, RF-03, RF-07 | Avisa de esos tres eventos |
| RF-06 | RF-01, RF-10 | Muestra solo lo que pertenece al usuario |
| RF-08 | RF-03, RF-07, RN-03 | Usa fechas de asignación y cierre |
| RF-01 a RF-09 | RF-10, RNF-03 | Exigen una sesión con rol |

Este orden guio las iteraciones: primero el dominio y el registro, después la interfaz y los reportes.

## 6. Conflictos y resolución

| ID | Conflicto | Decisión |
|---|---|---|
| C-01 | Los técnicos podrían preferir reportes directos; la coordinación quiere un solo canal | Un técnico puede registrar una falla, pero la asignación pasa por la coordinación (RN-02) |
| C-02 | Los docentes esperan atención inmediata y hay pocos técnicos | El impacto define la prioridad Alta y su límite de 30 minutos (RN-03) |
| C-03 | La coordinación pide control y los técnicos temen carga administrativa | Cambiar de estado es un solo botón y el comentario es opcional; solo la solución es obligatoria |
| C-04 | RF-05 pedía correo, pero no hay servidor SMTP confirmado | CC-02: aviso en la aplicación y buzón de salida |

## 7. Factibilidad de los requisitos

| Requisitos | Análisis |
|---|---|
| RF-01 a RF-04, RF-06, RF-07, RF-09 y RF-10 | Factibles con el JDK y una base de datos embebida gratuita |
| RF-05 | Factible en la aplicación; el correo real depende de la institución |
| RF-08 | CSV factible; el PDF se resuelve con la impresión del navegador (CC-03) |
| RNF-01 y RNF-03 | Factibles y medidos |
| RNF-02 | Factible; medirlo requiere 5 personas |
| RNF-04 | Factible; comprobado con un mes simulado y un ensayo de 60 minutos |
| RNF-05 | Factible y comprobado en dos versiones de cada navegador |

## 8. Preguntas abiertas para un cliente real

- ¿Cuántas solicitudes se reciben por semana?
- ¿Cuántos técnicos, laboratorios y equipos hay?
- ¿Qué tiempos de atención se esperan por tipo de falla?
- ¿Cuál es el horario real del servicio?
- ¿Se pueden usar las cuentas institucionales y un servidor de correo?
