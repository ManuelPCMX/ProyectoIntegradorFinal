---
titulo: Documento integrador
subtitulo: SIGSOP-Lab · Sistema de gestión de solicitudes de soporte técnico de laboratorios
---

## 1. Resumen

SIGSOP-Lab es una aplicación web para registrar, asignar, atender, cerrar y reportar las fallas de los laboratorios de informática. La versión 1.1.1 está publicada, guarda la información en una base de datos relacional, se instala con un paquete verificable y solo requiere Java 17.

| Indicador | Resultado | Meta |
|---|---|---|
| Implementación funcional | 10 de 10 (100 %) | 100 % |
| Cobertura de trazabilidad | 19 de 19 (100 %) | 100 % |
| Ejecución de pruebas | 60 de 60 (100 %) | 95 % |
| Aprobación de pruebas | 60 de 60 (100 %) | 95 % |
| Verificación no funcional | 5 de 5 (100 %), uno por simulación | 80 % |
| Defectos críticos pendientes | 0 | 0 |

**Cómo se verificó la disponibilidad.** Es un proyecto académico sin un servidor institucional, así que el mes que pide el RNF-04 se simuló: 98.21 % con cuatro incidentes supuestos. Además, la aplicación se operó 60 minutos reales con una falla provocada y un mantenimiento: 99.94 % y ninguna solicitud perdida. Al instalarla en la institución conviene medir el primer mes real.

## 2. Problema y propuesta

Las fallas se reportan por mensajes, llamadas o en persona. No hay registro común, se duplican los reportes y quien avisó no sabe qué pasó. SIGSOP-Lab da un folio a cada falla, avisa si ya fue reportada, asigna un responsable y conserva el historial.

El objetivo general es desarrollar y entregar una aplicación web que permita registrar, asignar, dar seguimiento y cerrar las solicitudes, conservando el historial completo de cada una.

![Inicio de la coordinación en la versión 1.0.0](../04_Manual_de_Usuario/capturas/07-panel-coordinacion.png)

## 3. Proceso de ingeniería

| Etapa | Qué se hizo | Documento |
|---|---|---|
| Planeación | Problema, alcance, factibilidad, iteraciones y riesgos | `02_Vision_y_Planeacion` |
| Requisitos | 10 funcionales, 5 no funcionales y 4 reglas de negocio | `03_Ingenieria_de_Requisitos` |
| Diseño | Monolito en capas, 23 diagramas de software, uno por cada caso de uso entre ellos, y diccionario de datos | `04_Diseno_de_Software` |
| Construcción | 75 clases de Java y base de datos H2 embebida | `03_Software` |
| Calidad interna | 4 patrones principales y una refactorización medida | `05_Patrones_y_Calidad_Interna` |
| Pruebas | 53 automatizadas por cada cambio, más carga, responsividad y operación | `05_Pruebas_y_Calidad` |
| Liberación | Pipeline, versiones 1.0.0, 1.0.1, 1.1.0 y 1.1.1, despliegue y rollback | `02_Gestion_CI_CD` |
| Mantenimiento | Respaldo, limitaciones y evolución | `06_Mantenimiento` |

Se trabajó por iteraciones con issues, ramas y pull requests. La construcción se hizo el 15 y 16 de diciembre de 2026 a partir del SRS v0.1 del 12 de noviembre. El 17 se publicó la 1.0.1, con las correcciones de una compañera. El 18, después de una revisión del proyecto, se publicó la 1.1.0 con la base de datos y un diagrama por caso de uso, y después la 1.1.1, que corrige una pérdida de datos encontrada al ensayar la continuidad.

## 4. Requisitos

{{requisitos-resumen}}

Los requisitos se apoyan en los supuestos S-01 a S-10, que deben confirmarse con un cliente real. Su origen está en el documento Elicitación y análisis.

## 5. Diseño

![Arquitectura general](04_Diseno_de_Software/Arquitectura/arquitectura_general.png)

El dominio no depende de otras capas. Los servicios ejecutan los casos de uso, la persistencia usa una base de datos relacional H2 por medio de JDBC y la capa web genera las páginas. Esta arquitectura es fácil de instalar y probar; a cambio, admite una sola instancia.

La base comprueba las referencias y las reglas RN-02, RN-03 y RN-04, y guarda cada solicitud junto con su historial en una transacción. Hasta la 1.0.1 los datos estaban en archivos TSV; la 1.1.0 los copia sola en el primer inicio.

El patrón State concentra las reglas del ciclo de vida. Antes estaban en seis `switch`; la refactorización redujo los puntos de decisión de `ServicioSolicitudes` de 55 a 42 y las 43 pruebas que había pasaron antes y después sin modificarse.

## 6. Pruebas y calidad

{{aceptacion}}

La prueba de carga con 50 usuarios simultáneos de la versión 1.1.1 dio un percentil 95 de 1886 ms en el equipo local y de 447 ms en GitHub Actions, con un límite de 3 s. El mismo día y en el mismo equipo local, la 1.0.1 dio 1241 ms: la base de datos responde más lento que los datos en memoria, pero sigue dentro del límite.

La interfaz se comprobó en las dos versiones más recientes de Chrome, Edge y Firefox, a 360 y 1366 px: 60 de 60 comprobaciones cumplen.

Se encontraron ocho defectos y todos están corregidos. El más grave fue DEF-08: la 1.1.0 perdía solicitudes ya confirmadas si el proceso terminaba de golpe. Lo detectó el ensayo de continuidad. La causa era un error de H2 2.5.252, así que la 1.1.1 usa H2 2.4.240 y el pipeline repite el ensayo antes de liberar. DEF-05 era una redirección abierta que se detectó en la revisión del código. Se reprodujo con una prueba y el pipeline impidió liberar la versión candidata que lo contenía. DEF-06 lo encontró una compañera: una solicitud vencida podía no marcarse si pasaba de un día a otro.

## 7. Entrega y operación

| Hecho | Evidencia |
|---|---|
| Liberación bloqueada por una prueba fallida | [Ejecución 49821232713](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49821232713) |
| Versión 1.0.0 publicada y desplegada en «pruebas» | [Ejecución 49827124020](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827124020) |
| Rollback de 1.0.0 a 0.9.0 | [Ejecución 49827672476](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827672476) |
| Versión 1.0.1 publicada y desplegada en «pruebas» | [Ejecución 50124158939](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124158939) |
| Versión 1.1.0 publicada y desplegada en «pruebas» | [Ejecución 50357328439](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50357328439) |
| Rollback de 1.1.0 a 1.0.1, de base de datos a archivos TSV | [Ejecución 50358144081](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50358144081) |
| Versión 1.1.1 publicada y desplegada en «pruebas» | [Ejecución 50447279868](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447279868) |
| Rollback de 1.1.1 a 1.0.1 | [Ejecución 50447936507](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447936507) |
| Ensayo de continuidad de 60 minutos con la 1.1.1 | [Ejecución 50447933097](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447933097) |
| Simulación de un mes de operación con la 1.1.1 | [Ejecución 50452043825](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50452043825) |
| Comprobación en seis versiones de navegador | [Ejecución 50446663431](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50446663431) |
| Rollback de 1.0.1 a 1.0.0 | [Ejecución 50124722529](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124722529) |

El entorno «pruebas» es temporal. No hay un servidor permanente.

El regreso automático a la versión anterior y el respaldo con restauración se probaron en un equipo local; los registros están en `Evidencias_de_Ejecucion`.

## 8. Riesgos

{{riesgos}}

## 9. Colaboración

El repositorio acepta aportaciones externas mediante pull request. Hay cuatro tareas abiertas y un espacio para que cada compañero documente la suya. evelincabrera139-bit reportó DEF-06 y aportó dos pull requests con sus pruebas; los dos están integrados en la 1.0.1. El autor hizo cuatro aportaciones: una corrección y un reporte de defecto en Berserker, y dos correcciones en The Bear.

## 10. Conclusiones individuales

**José Manuel Carpio Peña**

### Conclusiones del proyecto

El proyecto muestra que un requisito solo sirve si se puede comprobar. Varios criterios iniciales parecían claros, pero al construir el sistema surgieron dudas: si los 30 minutos para asignar incluían la noche, o cómo se probaría un correo sin tener un servidor. Precisarlos cambió el diseño y las pruebas.

La refactorización dejó una lección parecida. El código creció 65 líneas, pero las reglas de estado pasaron de seis lugares a uno. Fue posible hacerlo con confianza porque las pruebas describían el comportamiento antes de empezar.

También quedó claro que un pipeline no reemplaza la revisión. Las pruebas pasaban cuando existía la redirección abierta; se descubrió al leer el código. Después, la prueba agregada evitó que esa versión se publicara.

La prueba con personas cambió lo que se esperaba. Cuatro de cinco registraron una falla en menos de 2 minutos, pero a una le costó encontrar dónde reportar y buscaba «internet» en lugar de «red». Ninguna prueba automática habría encontrado eso.

### Reflexión personal

Al empezar SIGSOP-Lab pensé que lo difícil sería programar, pero me costó más entender bien el problema. Que falle una computadora en un laboratorio parece algo simple, hasta que te preguntas quién la reporta, quién la atiende, qué pasa si tres personas avisan lo mismo y cómo se entera el docente de que ya quedó. De ahí salieron casi todas las reglas del sistema.

Lo que mejor entendí fue para qué sirven los patrones de diseño. Antes los veía como definiciones para un examen. Aquí las reglas de los estados estaban repetidas en seis lugares, y con State quedaron en uno solo. Que las 43 pruebas pasaran antes y después me hizo ver que refactorizar es mejorar el código sin romper lo que ya funciona.

También aprendí que un programa que funciona no siempre está bien hecho. Uno de los defectos permitía mandar al usuario a otro sitio después de iniciar sesión, algo que a simple vista no se nota.

Usé Claude Code como apoyo en el código, las pruebas, los diagramas y los documentos. Me ayudó a avanzar, pero también me obligó a revisar y entender lo que entregaba, porque soy yo quien tiene que explicarlo.

Reconozco que el proyecto tiene límites: por el poco tiempo de entrega, la entrevista fue simulada, pero sí lo probé con cinco personas reales. Si lo volviera a hacer, hablaría con usuarios desde el principio. Me quedo con que la ingeniería de software también es entender a la gente, decidir y poder justificar por qué.

## 11. Uso de inteligencia artificial

Se usó Claude Code (Anthropic) como apoyo para programar, escribir pruebas, revisar el código, elaborar diagramas y redactar documentos. Los commits con ese apoyo incluyen la línea `Co-Authored-By`.

| Uso | Cómo se verificó |
|---|---|
| Código y pruebas | Compilación sin avisos, 53 pruebas, CodeQL y ejecución en GitHub Actions |
| Revisión del código | Los hallazgos se reprodujeron antes de corregirlos |
| Documentos | Los datos se tomaron de ejecuciones, archivos y commits del repositorio |
| Entrevista, revisión por papeles y ensayo de usabilidad | Son simulados y así se indica; se tratan como supuestos |
| Mes de operación del RNF-04 | Es una simulación y así se indica: el calendario y los incidentes son supuestos; la aplicación, las consultas y los paros son reales |
| Prueba de usabilidad | Con 5 personas el 17/12/2026; los tiempos salen de los archivos de datos |
| Capturas y mediciones | Se obtuvieron de la aplicación en ejecución |
| Edición del video | La voz es del estudiante. Su recorrido, grabado con la 1.0.1, se repitió en la 1.1.1 con un programa; se indica en pantalla |

No hubo entrevistas con clientes reales, y no se reportan como realizadas. El autor es responsable de comprender y defender el contenido.

## 12. Referencias

- Anthropic. (2026). *Claude Code* [Software]. https://claude.com/claude-code
- Cockburn, A. (2000). *Writing effective use cases*. Addison-Wesley.
- Fowler, M. (2002). *Patterns of enterprise application architecture*. Addison-Wesley.
- Fowler, M. (2018). *Refactoring: Improving the design of existing code* (2.ª ed.). Addison-Wesley.
- Gamma, E., Helm, R., Johnson, R., y Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.
- H2 Group. (2026). *H2 Database Engine* (versión 2.4.240) [Software]. https://h2database.com
- Humble, J., y Farley, D. (2010). *Continuous delivery: Reliable software releases through build, test, and deployment automation*. Addison-Wesley.
- International Organization for Standardization. (2018). *Systems and software engineering: Life cycle processes: Requirements engineering* (ISO/IEC/IEEE 29148:2018).
- Oracle. (2021). *Java Platform, Standard Edition 17 API specification*. https://docs.oracle.com/en/java/javase/17/docs/api/
- OWASP Foundation. (s. f.). *OWASP cheat sheet series*. https://cheatsheetseries.owasp.org/
- Pressman, R. S., y Maxim, B. R. (2020). *Software engineering: A practitioner's approach* (9.ª ed.). McGraw-Hill.
- Sommerville, I. (2016). *Software engineering* (10.ª ed.). Pearson.
