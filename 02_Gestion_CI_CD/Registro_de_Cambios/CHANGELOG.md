# Registro de cambios de SIGSOP-Lab

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). La numeración sigue [Versionado Semántico](https://semver.org/lang/es/).
Cada versión enlaza sus issues y pull requests en GitHub.

## Sin publicar (no cambia el programa)
### Agregado
- CP-49: `simular-mes.sh` simula un mes de operación con incidentes supuestos, para verificar el RNF-04. Se ejecuta con el flujo `disponibilidad.yml`.
- El video demostrativo muestra la versión 1.1.1 de principio a fin.

## [1.1.1] · 2026-12-18
### Corregido
- DEF-08 (#68): si el proceso terminaba de golpe se perdían solicitudes ya confirmadas. Era un error de H2 2.5.252; ahora se usa H2 2.4.240, que abre las bases de la 1.1.0 sin conversión.
### Agregado
- CP-70: ensayo de continuidad con una falla provocada y un mantenimiento. El pipeline lo ejecuta antes de liberar.
- `medir-disponibilidad.sh`, para la medición mensual del RNF-04.
- CP-42 revisa las dos versiones más recientes de Chrome, Edge y Firefox, y registra una solicitud en cada una.

## [1.1.0] · 2026-12-18
### Cambiado
- CC-05 (#63): la información se guarda en una base de datos relacional H2 incluida en la aplicación, en lugar de archivos TSV.
- La solicitud y su historial se guardan en una sola transacción.
- La búsqueda de duplicados y el contador de avisos consultan la base con índices en vez de leer todo.
- `respaldar` exige detener la aplicación, como ya lo hacía `restaurar`.
### Agregado
- Copia automática de los datos TSV de las versiones 1.0.x en el primer inicio, y exportación a TSV para volver a ellas.
- Claves `bd.url`, `bd.usuario` y `bd.contrasena`.
- Pruebas CP-64 a CP-69. CP-26 a CP-28 ahora comprueban la base de datos.
- CC-06 (#64): un diagrama por cada caso de uso, CU-01 a CU-08.
### Corregido
- MEJ-01 (#30): un dato dañado o un error interno responde 500 con código de incidente, no 400.

## [1.0.1] · 2026-12-17
### Corregido
- DEF-06 (#50): los minutos hábiles perdían segundos al cruzar de día y una solicitud vencida podía no marcarse (PR #52).
- DEF-07 (#54): un envío podía fallar si llegaba justo después de una redirección.
- MEJ-02 (#31): cambiar o restablecer la contraseña cierra las demás sesiones del usuario (PR #51).
### Agregado
- Pruebas CP-60 a CP-63.

## [1.0.0] · 2026-12-16
### Cambiado
- El ciclo de vida de la solicitud usa el patrón State: `ServicioSolicitudes` baja de 55 a 42 puntos de decisión (#13, PR #32).
### Agregado
- Prueba de carga CP-41 para RNF-01, también en el pipeline, y verificación responsiva CP-42 para RNF-05 (#14, PR #33).
- Pruebas de regresión CP-43 (matriz de estados) y CP-47 (acciones por estado y rol).
- Diagramas UML y modelos de datos con sus fuentes PlantUML, y capturas de la versión final.

## [0.9.0] · 2026-12-16
### Agregado
- Interfaz web por rol: registro, duplicados, seguimiento, cierre, historial, avisos, reportes con CSV y administración (#2 a #11, PR #28).
- Seguridad web: sesiones rotadas y con expiración, CSRF, CSP, escape de HTML, límite de cuerpo y control de acceso por rol (RNF-03).
- Scripts de operación (.sh y .ps1): ejecutar, verificar la salud, prueba de humo, respaldar, restaurar, inicializar datos limpios, desplegar con reversión automática, revertir y detener.
- Despliegue continuo en el entorno «pruebas» (`desplegar.yml`) con simulacro de rollback.
- Pruebas CP-30 a CP-40 y CP-46 por HTTP real.
### Cambiado
- RF-05: los avisos se entregan en la aplicación y en un buzón de salida, sin SMTP (CC-02, #25).
### Corregido
- DEF-04 (#27): la construcción local en Windows fallaba al generar el JAR.
- DEF-05 (#29): la página de inicio de sesión aceptaba destinos como `/\sitio`, que llevaban a un sitio externo (redirección abierta).

## [0.1.0] · 2026-12-15 (sin liberar)
### Agregado
- Pipeline CI/CD inicial con construcción en JDK 17/21, pruebas, calidad, CodeQL, empaquetado y liberación por etiqueta (#1, PR #21).
- Dominio, servicios, notificaciones (Observer) y persistencia TSV con datos semilla ficticios (#12, PR #26).
- Pruebas CP-01 a CP-29.
### Corregido
- DEF-01 (#22): permisos de ejecución de los scripts en CI.
- DEF-02 (#23): la construcción fallaba si no existía `src/main/resources` o `database/`.
- DEF-03 (#24): el orden de «Mis solicitudes» era incorrecto cuando coincidían la fecha y la hora.
