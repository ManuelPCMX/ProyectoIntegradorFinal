---
titulo: Casos de uso
---

## 1. Diagrama general

El diagrama resume qué puede hacer cada rol. CU-06 (notificar) se incluye en CU-01, CU-03 y CU-05. Todos los casos requieren haber iniciado sesión (RF-10).

![Casos de uso de SIGSOP-Lab por actor](../04_Diseno_de_Software/Diagramas_UML/01_casos_de_uso.png)

## 2. Actores

| Actor | Tipo | Objetivo |
|---|---|---|
| Solicitante | Principal | Reportar una falla y conocer su avance |
| Técnico | Principal | Atender y cerrar lo que tiene asignado |
| Coordinador | Principal | Repartir el trabajo y supervisarlo |
| Administrador | Principal | Mantener usuarios y catálogos |

## 3. Diagrama y especificación de cada caso

Cada caso tiene su propio diagrama y su especificación. En los diagramas, el caso principal está en azul, `<<include>>` indica un paso que siempre ocurre y `<<extend>>`, en amarillo, uno que solo ocurre con la condición entre corchetes. A1, A2, etc. son los flujos alternos de la tabla.

{{casos-de-uso}}

## 4. Escenarios de aceptación

{{aceptacion}}
