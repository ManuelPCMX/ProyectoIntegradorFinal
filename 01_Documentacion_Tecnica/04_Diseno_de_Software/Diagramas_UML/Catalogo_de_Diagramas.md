---
titulo: Catálogo de diagramas
indice: secciones
---

## 1. Cómo usar este catálogo

Cada diagrama indica qué muestra, para qué sirve y con qué requisitos y componentes se relaciona. Las fuentes son archivos PlantUML (`.puml`) y se regeneran con `herramientas/generar-diagramas.sh`.

## 2. Casos de uso

![Casos de uso de SIGSOP-Lab](01_casos_de_uso.png)

**Descripción.** Actores y funciones del sistema. **Propósito.** Acordar qué puede hacer cada rol. **Relación.** RF-01 a RF-10; controladores de `sigsop.web`.

## 3. Clases del dominio

![Clases del dominio](02_clases_dominio.png "apaisada")

**Descripción.** Entidades y enumeraciones, con sus relaciones y multiplicidades. **Propósito.** Mostrar los datos y las reglas sin detalles técnicos. **Relación.** RF-01 a RF-07 y RN-01 a RN-04; paquete `sigsop.dominio`.

## 4. Patrón State

![Patrón State en el ciclo de vida de la solicitud](11_patron_state.png)

**Descripción.** El contexto, el estado abstracto y los estados concretos. **Propósito.** Mostrar dónde vive cada regla del ciclo de vida. **Relación.** RF-03, RF-04, RF-07 y RN-04; `EstadoDeSolicitud` y `Solicitud`.

## 5. Clases de servicios

![Servicios, notificaciones y repositorios](03_clases_servicios.png "apaisada")

**Descripción.** Casos de uso y las interfaces que utilizan. **Propósito.** Ver cómo se separan las reglas de la persistencia y de los avisos. **Relación.** RF-05, RF-08 y RF-09; `sigsop.servicios`, `sigsop.notificaciones` y `sigsop.persistencia`.

## 6. Actividades del proceso de atención

![Proceso de atención de una solicitud](04_actividades_atencion.png)

**Descripción.** Flujo completo con un carril por participante. **Propósito.** Validar el proceso con quienes lo usan. **Relación.** CU-01, CU-03, CU-04 y CU-05; `ServicioSolicitudes`.

## 7. Secuencia de registro

![Registrar una solicitud](05_secuencia_registrar.png "apaisada")

**Descripción.** Mensajes entre el navegador, el controlador, el servicio y los repositorios. **Propósito.** Mostrar cuándo se validan los datos y cuándo se buscan duplicados. **Relación.** CU-01, RF-01, RF-02 y RN-01; `ControladorSolicitudes`, `ServicioSolicitudes`.

## 8. Comunicación en la asignación

![Asignar una solicitud](06_comunicacion_asignar.png)

**Descripción.** Objetos que colaboran al asignar y orden de sus mensajes. **Propósito.** Mostrar cómo participan State y Observer. **Relación.** CU-03, RF-03, RN-02 y RN-03; `EstadoDeSolicitud`, `PublicadorDeEventos`.

## 9. Estados de la solicitud

![Estados de una solicitud](07_estados_solicitud.png)

**Descripción.** Cinco estados y los cambios permitidos. **Propósito.** Es la especificación que comprueba CP-43. **Relación.** RF-03, RF-04, RF-07 y RN-04; `EstadoDeSolicitud`.

## 10. Componentes

![Componentes](08_componentes.png)

**Descripción.** Partes de la aplicación y sus interfaces. **Propósito.** Ubicar responsabilidades y dependencias. **Relación.** Todos los requisitos; todos los paquetes.

## 11. Despliegue

![Despliegue](09_despliegue.png)

**Descripción.** Dónde se ejecuta el sistema y dónde quedan los datos. **Propósito.** Guiar la instalación y la operación. **Relación.** RNF-01, RNF-03 y RNF-04; `scripts/desplegar.sh`.

## 12. Paquetes

![Paquetes](10_paquetes.png)

**Descripción.** Dependencias entre paquetes. **Propósito.** Comprobar que no hay ciclos y que el dominio es independiente. **Relación.** Calidad interna; estructura de `src/main/java/sigsop`.

## 13. Arquitectura general

![Arquitectura general](../Arquitectura/arquitectura_general.png)

**Descripción.** Las cuatro capas y su recorrido. **Propósito.** Explicar el estilo de arquitectura. **Relación.** RNF-01, RNF-03; sección 1 del SDD.

## 14. Modelo de datos

![Modelo entidad-relación](../Modelos_de_Datos/entidad_relacion.png)

**Descripción.** Entidades y relaciones con su cardinalidad. **Propósito.** Base del diccionario de datos. **Relación.** RF-01 a RF-09; `sigsop.persistencia`.

![Modelo lógico](../Modelos_de_Datos/modelo_logico.png)

**Descripción.** Tablas relacionales con claves primarias y foráneas, sin tipos ni formato de archivo. **Propósito.** Servir de base para otro medio de almacenamiento, por ejemplo una base de datos relacional. **Relación.** RF-01 a RF-09; `sigsop.dominio`.

![Modelo físico](../Modelos_de_Datos/modelo_fisico.png)

**Descripción.** Las tablas TSV con sus columnas y claves. **Propósito.** Consultar, respaldar o migrar los datos. **Relación.** Archivos de `database/semilla` y de la carpeta de datos.
