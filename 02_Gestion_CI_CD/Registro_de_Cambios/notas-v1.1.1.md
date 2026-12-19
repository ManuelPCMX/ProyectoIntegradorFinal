## SIGSOP-Lab 1.1.1 · Corrección de pérdida de datos

**Si usa la 1.1.0, actualice.** Las pantallas y las funciones no cambian.

### Corregido
- **Pérdida de datos tras un corte (#68):** en la 1.1.0, si el proceso terminaba de golpe después de un minuto encendido, se perdían solicitudes ya confirmadas. La causa es un error del motor H2 2.5.252. Esta versión usa H2 2.4.240. Con un cierre normal no se perdía nada.

### Verificación
- 53 pruebas automatizadas.
- **Ensayo de continuidad (CP-70), nuevo en el pipeline:** registra una solicitud, mata el proceso, lo reinicia y comprueba que la solicitud siga ahí. Con la 1.1.0 falla.
- **Compatibilidad (CP-42):** se comprueba en las dos versiones más recientes de Chrome, Edge y Firefox.

### Actualizar
Desde la 1.1.0 no hay que migrar nada: la base se abre tal como está. Desde la 1.0.x, los datos TSV se copian solos en el primer inicio. Para volver a la 1.0.1 siga las [notas de la 1.1.0](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.1.0).

### Limitaciones conocidas
- La base admite un solo programa a la vez: hay que detener la aplicación para respaldarla.
- Solo se ha probado con H2.
- Los avisos por correo se guardan en un buzón de archivo; no se envían por SMTP.
- No incluye HTTPS: en red, publíquelo detrás de un proxy con TLS y `seguridad.cookieSegura=true`.
- La disponibilidad mensual (RNF-04) solo se puede medir en el servidor de la institución. `medir-disponibilidad.sh`, en el repositorio, la calcula.

### Instalación
Descargue el ZIP y `SHA256SUMS.txt`, verifique el paquete con `sha256sum -c SHA256SUMS.txt --ignore-missing`, descomprímalo y ejecute `scripts/ejecutar.sh` (o `scripts\ejecutar.ps1`). Requiere Java 17 o superior.
