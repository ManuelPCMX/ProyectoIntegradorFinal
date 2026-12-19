---
titulo: Visión y alcance
indice: secciones
---

## 1. Declaración de visión

Para la coordinación, los técnicos y las personas que usan los laboratorios de informática, SIGSOP-Lab es una aplicación web que reúne las solicitudes de soporte en un solo lugar. A diferencia de los mensajes y las llamadas, da un folio a cada falla, muestra quién la atiende y conserva su historial.

## 2. Necesidades y objetivos

| Necesidad | Descripción | Objetivo | Requisitos |
|---|---|---|---|
| N-01 | Contar con un registro único y estructurado | OE-1 | RF-01, RN-01 |
| N-02 | Evitar reportes duplicados | OE-2 | RF-02 |
| N-03 | Asignar el trabajo de forma controlada | OE-4 | RF-03, RN-02, RN-03 |
| N-04 | Dar seguimiento al estado | OE-3 | RF-04, RF-06, RF-07, RN-04 |
| N-05 | Informar a los solicitantes | OE-3 | RF-05 |
| N-06 | Obtener información para supervisar | OE-4 | RF-08 |

## 3. Roles

| Rol | Puede |
|---|---|
| Solicitante | Registrar fallas, vincularse a una existente y consultar las suyas |
| Técnico | Lo anterior, y atender, comentar y cerrar las solicitudes que tiene asignadas |
| Coordinador | Ver todas, asignar, reasignar, comentar, cerrar y generar reportes |
| Administrador | Gestionar usuarios, laboratorios, equipos y tipos de falla |

## 4. Alcance de la versión 1.0.0

| Incluido | Excluido | Pospuesto |
|---|---|---|
| Registro con datos mínimos | Inventario y licencias | Envío real de correos por SMTP |
| Detección de duplicados | Compra de refacciones | Cuentas institucionales |
| Asignación y prioridad | Mantenimiento preventivo | Registro por WhatsApp (SC-01) |
| Seguimiento, historial y cierre | Aplicación móvil nativa | Fotografías de la falla |
| Avisos en la aplicación | Sistemas académicos | Encuesta de satisfacción |
| Reportes, CSV e impresión a PDF | | Tiempos límite por tipo de falla |
| Usuarios, roles y catálogos | | |

## 5. Límites y restricciones

- Se ejecuta en una sola instancia y guarda los datos en una base de datos incluida en la aplicación.
- No se dispone de presupuesto para licencias y el servidor es limitado (S-10).
- Debe publicarse dentro de la red institucional y detrás de HTTPS.

## 6. Supuestos

Los supuestos S-01 a S-10 se describen en Elicitación y análisis. Si uno resulta falso, cambian los requisitos que lo citan en su campo «Origen». Los más sensibles son S-04 (qué es prioritario), S-07 (uso desde el celular) y S-10 (capacidad del servidor).

## 7. Criterios de éxito

| Criterio | Medición | Situación |
|---|---|---|
| Las funciones acordadas están disponibles | 10 de 10 requisitos funcionales | Cumplido |
| Responde bien con 50 usuarios | Percentil 95 de 3 s o menos | Cumplido en la 1.1.1: 1886 ms en Windows y 447 ms en CI |
| Se aprende sin capacitación | 4 de 5 personas registran en menos de 2 minutos | Cumplido: 4 de 5 el 17/12/2026 |
| Está disponible en horario hábil | 95 % mensual | Cumplido por simulación: 98.21 % en un mes simulado; 99.94 % en un ensayo real de 60 minutos |
