# Base de datos de SIGSOP-Lab

SIGSOP-Lab guarda su información en una base de datos relacional **H2**, dentro del archivo
`sigsop.mv.db` del directorio de datos (`datos.directorio`, por omisión `datos/`). H2 está incluido
en la aplicación: no hay que instalar ni administrar un servidor.

| Archivo | Contenido |
|---|---|
| `esquema.sql` | Ocho tablas con claves primarias y foráneas, restricciones e índices |
| `semilla.sql` | Datos **ficticios** de demostración |

La aplicación ejecuta `esquema.sql` en cada inicio y solo crea lo que falta. Si la base no tiene
usuarios, hace lo siguiente:

1. Si en el directorio hay archivos TSV de una versión 1.0.x, los copia a la base en una sola
   transacción y los deja sin cambios.
2. Si no los hay y `datos.semilla=true`, carga `semilla.sql`.

Para empezar sin datos de demostración use `scripts/inicializar-datos.sh`, que solo crea la cuenta
`admin`.

## Cuentas de demostración

Todos los nombres, correos y solicitudes de `semilla.sql` son ficticios.

| Usuario | Rol | Contraseña de demostración |
|---|---|---|
| `admin` | Administrador | `Admin2026` |
| `coordinacion` | Coordinador | `Coord2026` |
| `tecnico1`, `tecnico2` | Técnico | `Tecnico2026` |
| `docente1`, `alumno1`, `docente2` | Solicitante | `Usuario2026` |

La base guarda hashes PBKDF2-HMAC-SHA256 (600 000 iteraciones, sal aleatoria), no contraseñas en
claro. En un uso real hay que cambiarlas todas o empezar con una base limpia.

## Consultar la base

Detenga SIGSOP-Lab (la base solo admite un programa a la vez) y, desde la carpeta que contiene
`datos/`, ejecute el intérprete de SQL que trae H2. El ejemplo usa el JAR construido en `dist/`:

```bash
java -cp dist/sigsop-lab-1.1.1.jar org.h2.tools.Shell -url "jdbc:h2:./datos/sigsop;IFEXISTS=TRUE" -user sigsop -sql "SELECT folio, estado, prioridad FROM solicitudes"
```

## Migrar

| Para | Qué hacer |
|---|---|
| Pasar la información a otro equipo | Detener la aplicación y usar `scripts/respaldar.sh` y `scripts/restaurar.sh` |
| Subir de la versión 1.0.x a la 1.1.1 | Nada: los TSV se copian solos en el primer inicio |
| Volver a la versión 1.0.1 | `scripts/revertir.sh` copia la base a TSV. A mano: `java -jar sigsop-lab-1.1.1.jar --exportar-tsv=datos` |
| Cambiar a otro motor | Ver la lista de abajo |

El código solo usa la interfaz estándar `java.sql` y SQL común. Para usar otro motor (por ejemplo,
PostgreSQL) hay que:

1. Añadir su controlador JDBC a `lib/` y a `construir.sh`.
2. Indicar la URL, el usuario y la contraseña en `bd.url`, `bd.usuario` y `SIGSOP_BD_CONTRASENA`.
3. Ejecutar las pruebas contra ese motor. **Hasta ahora solo se ha probado con H2**, así que puede
   hacer falta algún ajuste en `esquema.sql`.
4. Pasar los datos con `--exportar-tsv` y dejar que la aplicación los copie a la base nueva.

El modelo y el diccionario de datos están en
[Modelos de Datos](../../01_Documentacion_Tecnica/04_Diseno_de_Software/Modelos_de_Datos/Diccionario_de_Datos.md).
