---
titulo: Elicitación y análisis de requisitos
indice: secciones
---

## 1. Cómo se obtuvo la información

Se usaron dos técnicas: el análisis de la problemática planteada en la materia y una entrevista **simulada** de diez preguntas, hecha en la práctica 01 junto con Evelin Cabrera Cabello.

> No se entrevistó a un cliente real. Las respuestas fueron escritas por el equipo, están identificadas como supuestos (S-01 a S-10) y deben validarse antes de usar el sistema en una institución.

## 2. Entrevista simulada

| ID | Pregunta | Rol simulado | Supuesto |
|---|---|---|---|
| S-01 | ¿Cómo se reportan hoy las fallas? | Coordinador | Por mensajes, llamadas y en persona; no hay registro único |
| S-02 | ¿Qué datos faltan en un reporte? | Técnico | Laboratorio, equipo y una descripción clara |
| S-03 | ¿Quién asigna cada falla? | Coordinador | El coordinador, aunque a veces contactan directo al técnico |
| S-04 | ¿Qué se atiende primero? | Coordinador | Lo que deja un laboratorio sin servicio o afecta una clase |
| S-05 | ¿Cuánto tarda la atención? | Docente | No hay un tiempo definido y muchas veces no hay respuesta |
| S-06 | ¿Qué desea saber después de reportar? | Docente | Si se recibió, quién atiende y cuándo se resolvió |
| S-07 | ¿Desde qué dispositivo reportaría? | Docente y estudiante | Computadora del laboratorio y celular |
| S-08 | ¿Qué información se necesita para supervisar? | Coordinador | Solicitudes por laboratorio, falla y técnico, y tiempos |
| S-09 | ¿Hay cuentas institucionales? | Responsable de TI | Hay correos; no se confirma si se pueden integrar |
| S-10 | ¿Qué restricciones hay? | Responsable de TI | Servidor limitado y sin presupuesto para licencias |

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
| RF-01 a RF-04, RF-06, RF-07, RF-09 y RF-10 | Factibles con el JDK y archivos; sin dependencias |
| RF-05 | Factible en la aplicación; el correo real depende de la institución |
| RF-08 | CSV factible; el PDF se resuelve con la impresión del navegador (CC-03) |
| RNF-01 y RNF-03 | Factibles y medidos |
| RNF-02 | Factible; medirlo requiere 5 personas |
| RNF-04 | Factible; medirlo requiere un mes de operación |
| RNF-05 | Factible; falta Firefox y las versiones anteriores |

## 8. Preguntas abiertas para un cliente real

- ¿Cuántas solicitudes se reciben por semana?
- ¿Cuántos técnicos, laboratorios y equipos hay?
- ¿Qué tiempos de atención se esperan por tipo de falla?
- ¿Cuál es el horario real del servicio?
- ¿Se pueden usar las cuentas institucionales y un servidor de correo?
