## SIGSOP-Lab 1.0.0 · Versión final del proyecto integrador

Tiene las mismas funciones que la 0.9.0, con el diseño interno mejorado y los requisitos de rendimiento y compatibilidad medidos.

### Cambios desde la 0.9.0
- **Refactorización:** las reglas del ciclo de vida de una solicitud pasan al patrón State (#13, PR #32). El comportamiento no cambia.
- **Rendimiento (RNF-01):** prueba de carga con 50 usuarios concurrentes incluida en el pipeline. En la medición local, el percentil 95 de registro y consulta fue de 862 ms, con 0 errores (límite: 3 s).
- **Compatibilidad (RNF-05):** sin desplazamiento horizontal a 360 y 1366 px en Chrome y Edge. Falta comprobarlo en Firefox.

### Calidad
43 pruebas automatizadas aprobadas, sin avisos de lint ni de doclint, sin secretos y sin dependencias externas.

### Compatibilidad y reversión
El formato de los datos es el mismo que en la 0.9.0: se puede actualizar y revertir sin migrar datos.

### Limitaciones conocidas
- Los avisos por correo se guardan en un buzón de archivo; no se envían por SMTP.
- No incluye HTTPS: en red, publíquelo detrás de un proxy con TLS y `seguridad.cookieSegura=true`.
- Si 50 personas inician sesión en el mismo instante, el acceso puede tardar hasta unos 16 s en un equipo de 4 procesadores, por el costo intencional de PBKDF2.
- Cambiar la contraseña no cierra las otras sesiones abiertas del usuario (#31).
- Un dato dañado en los archivos TSV se muestra como error 400 en lugar de 500 (#30).
- No se han verificado con usuarios reales la usabilidad (RNF-02) ni la disponibilidad mensual (RNF-04).

### Instalación
Descargue el ZIP y `SHA256SUMS.txt`, verifique el paquete con `sha256sum -c SHA256SUMS.txt --ignore-missing`, descomprímalo y ejecute `scripts/ejecutar.sh` (o `scripts\ejecutar.ps1`). Requiere Java 17 o superior.
