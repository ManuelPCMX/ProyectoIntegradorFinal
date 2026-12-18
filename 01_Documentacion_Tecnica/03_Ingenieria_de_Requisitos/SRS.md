---
titulo: Especificación de requisitos de software (SRS)
subtitulo: SIGSOP-Lab · SRS versión 1.0
---

## 1. Introducción

### Propósito

Este documento define lo que debe hacer SIGSOP-Lab y cómo se comprueba. Lo usan quien desarrolla, quien prueba y quien evalúa el sistema. Su estructura toma como guía ISO/IEC/IEEE 29148:2018.

### Alcance

SIGSOP-Lab registra, asigna, da seguimiento, cierra y reporta las solicitudes de soporte técnico de los laboratorios de informática. El alcance detallado está en el documento Visión y alcance.

### Control de versiones

| Versión | Fecha | Autores | Cambio |
|---|---|---|---|
| 0.1 | 12/11/2026 | José Manuel Carpio Peña y Evelin Cabrera Cabello | [Primera versión](https://github.com/ManuelPCMX/Practica01_EquipoEM_SRS_v0.1), práctica 01 |
| 1.0 | 16/12/2026 | José Manuel Carpio Peña | RF-10 (CC-01), RF-05 (CC-02) y RF-08 (CC-03) actualizados; criterios precisados; estado de implementación y pruebas |

### Definiciones

| Término | Significado |
|---|---|
| Folio | Identificador único de una solicitud, con el formato `SOL-AAAA-NNNN` |
| Impacto | La falla afecta una clase en curso o deja el laboratorio completo sin servicio |
| Minuto hábil | Minuto dentro del horario de atención: lunes a sábado de 7:00 a 21:00 |
| Vencida | Solicitud de prioridad Alta que tardó más de 30 minutos hábiles en asignarse |
| Vinculación | Relación de un usuario con una solicitud que otra persona registró por la misma falla |

## 2. Descripción general

### Perspectiva del producto

Es una aplicación web independiente. Se ejecuta en un equipo con Java 17 y se usa desde el navegador. Guarda sus datos en una base de datos relacional H2, incluida en la aplicación, dentro de una carpeta configurable.

### Roles

Solicitante, Técnico, Coordinador y Administrador. Todos los roles pueden registrar fallas y consultar las propias.

### Restricciones

- Sin licencias de pago y con un servidor de recursos limitados (S-10).
- Uso dentro de la red institucional; si se publica en la red, debe hacerse con HTTPS.
- Una sola instancia en ejecución por carpeta de datos.

### Supuestos

Los requisitos se basan en los supuestos S-01 a S-10. Su origen y su situación están en el documento Elicitación y análisis.

### Cómo leer el estado

**Implementado** significa que la función está en la versión 1.1.0. **Verificado** exige además una prueba aprobada que cubra todo el criterio. **Parcial** y **No verificado** indican lo que falta.

## 3. Requisitos funcionales

{{requisitos-funcionales}}

## 4. Requisitos no funcionales

{{requisitos-no-funcionales}}

## 5. Reglas de negocio

{{reglas-de-negocio}}

## 6. Interfaces externas

| Interfaz | Descripción |
|---|---|
| Usuario | Páginas HTML en español, utilizables con teclado y desde 360 px de ancho |
| HTTP | Puerto configurable, 8080 por omisión; `/salud` informa estado y versión |
| Base de datos | JDBC con SQL común, sobre H2 embebida |
| Archivos | Buzón de salida de correos en texto; importación y exportación TSV de las versiones 1.0.x |
| Exportación | CSV con las filas del reporte filtrado |

## 7. Trazabilidad

{{trazabilidad}}

La matriz con issues, pull requests y resultados está en `Registro_de_Calidad.xlsx`.

## 8. Gestión de cambios

Cada cambio se registra como issue, se analiza su impacto en requisitos, tiempo y riesgos, se decide y se actualizan el SRS, la trazabilidad y las pruebas.

{{cambios}}

## 9. Referencias

- Cockburn, A. (2000). *Writing effective use cases*. Addison-Wesley.
- International Organization for Standardization. (2018). *Systems and software engineering: Life cycle processes: Requirements engineering* (ISO/IEC/IEEE 29148:2018).
- Pressman, R. S., y Maxim, B. R. (2020). *Software engineering: A practitioner's approach* (9.ª ed.). McGraw-Hill.
- Sommerville, I. (2016). *Software engineering* (10.ª ed.). Pearson.
