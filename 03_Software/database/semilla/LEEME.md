# Datos semilla (ficticios)

Todos los nombres, correos y solicitudes de esta carpeta son **ficticios** y existen solo
para probar y evaluar SIGSOP-Lab. Se cargan automáticamente la primera vez que la
aplicación arranca con un directorio de datos vacío.

| Usuario | Rol | Contraseña de demostración |
|---|---|---|
| `admin` | Administrador | `Admin2026` |
| `coordinacion` | Coordinador | `Coord2026` |
| `tecnico1`, `tecnico2` | Técnico | `Tecnico2026` |
| `docente1`, `alumno1`, `docente2` | Solicitante | `Usuario2026` |

Las contraseñas **no** se guardan en claro: `usuarios.tsv` contiene hashes PBKDF2-HMAC-SHA256
(600 000 iteraciones, sal aleatoria). Para un uso real, el administrador debe cambiar todas las
contraseñas o iniciar con una semilla propia (`datos.semilla=false`).
