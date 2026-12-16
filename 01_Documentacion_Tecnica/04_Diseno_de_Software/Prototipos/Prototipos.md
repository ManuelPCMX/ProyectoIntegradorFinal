---
titulo: Prototipos de interfaz
indice: secciones
---

## 1. Origen de estos prototipos

> Estos esquemas se elaboraron **después** de construir la interfaz, a partir de las pantallas finales. Documentan la estructura que se decidió y sirven para discutir cambios. No son bocetos previos al desarrollo.

Las fuentes están en PlantUML Salt, por lo que se pueden editar como texto.

## 2. Registrar una solicitud

![Esquema del formulario de registro](01_nueva_solicitud.png)

**Requisitos.** RF-01, RN-01 y RNF-02. **Decisión.** Un solo paso y seis datos. «Sin equipo específico» evita inventar un equipo cuando la falla es del laboratorio.

## 3. Posibles duplicados

![Esquema del aviso de duplicados](02_posibles_duplicados.png)

**Requisitos.** RF-02. **Decisión.** El aviso aparece antes de guardar y ofrece dos salidas claras, sin obligar a capturar de nuevo.

## 4. Panel de la coordinación

![Esquema del panel de coordinación](03_panel_coordinacion.png)

**Requisitos.** RF-03 y RN-03. **Decisión.** Primero lo que falta asignar, de lo más antiguo a lo más reciente, y el número de vencidas siempre visible.

## 5. Detalle para el técnico

![Esquema del detalle con acciones](04_detalle_tecnico.png)

**Requisitos.** RF-04, RF-07 y RN-04. **Decisión.** Solo aparecen las acciones válidas para el estado actual (CP-47).

## 6. Resultado final

![Detalle de una solicitud en la versión 1.0.0](../../../04_Manual_de_Usuario/capturas/10-atender-y-cerrar.png)

Todas las pantallas reales están en el Manual de usuario.
