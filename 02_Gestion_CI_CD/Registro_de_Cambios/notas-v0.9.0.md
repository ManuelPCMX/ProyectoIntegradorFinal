## SIGSOP-Lab 0.9.0 · Primera versión utilizable (Iteración 2)

Versión preliminar para validar con los usuarios en el entorno de pruebas. Incluye todos los requisitos funcionales RF-01 a RF-10 con interfaz web.

### Novedades
- Registro de solicitudes con folio `SOL-AAAA-NNNN`, detección de posibles duplicados y vinculación (RF-01, RF-02).
- Asignación de técnico y prioridad. Las solicitudes de prioridad alta deben asignarse en 30 minutos hábiles o menos (RF-03, RN-03).
- Seguimiento por estados con comentarios, cierre con solución obligatoria e historial completo (RF-04, RF-06, RF-07).
- Avisos en la aplicación y buzón de correo de salida al registrar, asignar y cerrar (RF-05, CC-02).
- Reportes por periodo, laboratorio, técnico y estado, con impresión y exportación CSV (RF-08).
- Administración de usuarios y catálogos con baja lógica (RF-09).
- Inicio de sesión con bloqueo por intentos, sesiones seguras, CSRF y control de acceso por rol (RF-10, RNF-03).
- Diseño responsivo: en pantallas angostas las tablas se muestran como tarjetas (RNF-05).
- Scripts de operación: ejecutar, verificar la salud, prueba de humo, respaldar, restaurar, desplegar y revertir.

### Calidad
- 41 pruebas automatizadas aprobadas (CP-01 a CP-40 y CP-46), sin avisos de lint ni de doclint, sin secretos y sin dependencias externas.
- Defectos corregidos en esta versión: DEF-01 (#22), DEF-02 (#23), DEF-03 (#24), DEF-04 (#27) y DEF-05 (#29, seguridad: redirección abierta).

### Limitaciones conocidas
- No se ha refactorizado a State ni se ha hecho la prueba de carga: ambas se planean para la versión 1.0.0 (#13, #14).
- Los avisos por correo se escriben en un buzón de archivo; no se envían por SMTP.
- No incluye HTTPS: para usarlo en red, publíquelo detrás de un proxy inverso con TLS y `seguridad.cookieSegura=true`.

### Instalación
Descargue el ZIP y `SHA256SUMS.txt`, verifique el paquete con `sha256sum -c SHA256SUMS.txt --ignore-missing`, descomprímalo y ejecute `scripts/ejecutar.sh` (o `scripts\ejecutar.ps1`). Requiere Java 17 o superior.
