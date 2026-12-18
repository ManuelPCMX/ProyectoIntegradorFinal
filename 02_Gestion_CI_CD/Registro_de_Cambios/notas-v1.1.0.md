## SIGSOP-Lab 1.1.0 · Base de datos

La información se guarda ahora en una base de datos relacional. Las pantallas y las funciones no cambian.

### Cambios desde la 1.0.1
- **Base de datos (#63):** H2 2.5.252 sustituye a los archivos TSV. Está incluida en la aplicación: no hay que instalar un servidor.
- **Integridad:** hay claves foráneas y restricciones para las reglas RN-02, RN-03 y RN-04. La solicitud y su historial se guardan juntos o no se guardan.
- **Errores internos (#30):** un dato dañado responde 500 con código de incidente; antes se mostraba como error del usuario.

### Actualizar desde la 1.0.x
No hay que migrar a mano. En el primer inicio, los datos TSV de la carpeta `datos` se copian a `datos/sigsop.mv.db`. Los archivos originales no se modifican.

### Volver a la 1.0.1
`scripts/revertir.sh` copia la base a archivos TSV antes de iniciar la versión anterior, así que se conserva lo capturado. Sin ese script:

1. Detenga la aplicación y ejecute `java -jar sigsop-lab-1.1.0.jar --exportar-tsv=datos`.
2. Saque `sigsop.mv.db` de la carpeta `datos`.
3. Inicie la 1.0.1 con `persistencia.tipo=archivo`.

### Calidad
53 pruebas automatizadas: 44 de la 1.0.1 sin cambios, CP-26 a CP-28 adaptadas a la base de datos y CP-64 a CP-69 nuevas.

### Limitaciones conocidas
- Solo se ha probado con H2. El código usa JDBC y SQL común, pero otro motor necesita su controlador y sus pruebas.
- La base admite un solo programa a la vez: hay que detener la aplicación para respaldarla o consultarla.
- Los avisos por correo se guardan en un buzón de archivo; no se envían por SMTP.
- No incluye HTTPS: en red, publíquelo detrás de un proxy con TLS y `seguridad.cookieSegura=true`.
- No se ha medido la disponibilidad mensual (RNF-04).

### Instalación
Descargue el ZIP y `SHA256SUMS.txt`, verifique el paquete con `sha256sum -c SHA256SUMS.txt --ignore-missing`, descomprímalo y ejecute `scripts/ejecutar.sh` (o `scripts\ejecutar.ps1`). Requiere Java 17 o superior.
