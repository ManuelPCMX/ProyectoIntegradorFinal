## SIGSOP-Lab 1.0.1 · Correcciones

Corrige dos defectos y una limitación de seguridad de la 1.0.0. No agrega funciones.

### Cambios desde la 1.0.0
- **Solicitudes vencidas (RN-03):** los minutos hábiles ya no pierden segundos al cruzar de día. Una solicitud Alta asignada a los 31 minutos podía contar como 30 y no marcarse (#50, PR #52).
- **Sesiones (RNF-03):** al cambiar o restablecer la contraseña se cierran las demás sesiones del usuario (#31, PR #51).
- **Conexiones:** las redirecciones avisan que la conexión se cierra, para que el siguiente envío no se pierda (#54).

@evelincabrera139-bit encontró el primer defecto y aportó las dos primeras correcciones.

### Calidad
47 pruebas automatizadas: las 43 anteriores y CP-60 a CP-63.

### Compatibilidad y reversión
El formato de los datos no cambia: se puede actualizar desde la 1.0.0 y regresar sin migrar datos.

### Limitaciones conocidas
- Los avisos por correo se guardan en un buzón de archivo; no se envían por SMTP.
- No incluye HTTPS: en red, publíquelo detrás de un proxy con TLS y `seguridad.cookieSegura=true`.
- Si 50 personas inician sesión en el mismo instante, el acceso puede tardar hasta unos 16 s en un equipo de 4 procesadores, por el costo intencional de PBKDF2.
- Un dato dañado en los archivos TSV se muestra como error 400 en lugar de 500 (#30).
- No se han verificado con usuarios reales la usabilidad (RNF-02) ni la disponibilidad mensual (RNF-04).

### Instalación
Descargue el ZIP y `SHA256SUMS.txt`, verifique el paquete con `sha256sum -c SHA256SUMS.txt --ignore-missing`, descomprímalo y ejecute `scripts/ejecutar.sh` (o `scripts\ejecutar.ps1`). Requiere Java 17 o superior.
