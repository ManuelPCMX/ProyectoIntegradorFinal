# SIGSOP-Lab · Software

Aplicación web para registrar, asignar, atender, cerrar y reportar solicitudes de soporte técnico
de los laboratorios de informática. Está escrita en Java 17, sin frameworks. Los datos se guardan en
una base de datos relacional **H2** incluida en la aplicación, la única biblioteca externa
([licencia y origen](lib/LEEME.md)). No hay que instalar ningún servidor de base de datos.

## Requisitos

| Para | Necesita |
|---|---|
| Ejecutar el paquete liberado | Java 17 o superior (JRE o JDK) |
| Construir y probar desde el código | JDK 17 o superior (`javac`, `jar`) y Bash (en Windows, Git Bash) |
| Prueba de humo, despliegue y respaldos | `curl`, `tar` y `sha256sum` (incluidos en Linux y en Git Bash) |

## Inicio rápido (paquete de una release)

1. Descargue `sigsop-lab-X.Y.Z.zip` y `SHA256SUMS.txt` de la página de *Releases* y verifique el
   paquete: `sha256sum -c SHA256SUMS.txt --ignore-missing`.
2. Descomprímalo y, dentro de la carpeta, ejecute:
   - Linux o Git Bash: `./scripts/ejecutar.sh`
   - Windows PowerShell: `powershell -ExecutionPolicy Bypass -File scripts\ejecutar.ps1`
3. Abra <http://127.0.0.1:8080>. La primera vez se cargan **datos de demostración ficticios**
   (véase [database/README.md](database/README.md)).

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin2026` | Administrador |
| `coordinacion` | `Coord2026` | Coordinador de laboratorios |
| `tecnico1`, `tecnico2` | `Tecnico2026` | Técnico |
| `docente1`, `alumno1`, `docente2` | `Usuario2026` | Solicitante |

> Estas cuentas son de demostración. **Para un uso real** prepare un directorio de datos limpio
> con `./scripts/inicializar-datos.sh datos`. El script pide la contraseña del administrador y
> guarda solo su hash PBKDF2. Después capture los laboratorios, equipos, tipos de falla y usuarios
> desde *Administración*.

## Construir, probar y verificar la calidad (desde el código)

```bash
cd 03_Software
./scripts/construir.sh          # compila con -Xlint:all -Werror y genera dist/sigsop-lab-<v>.jar
./scripts/probar.sh             # pruebas automatizadas; registro en build/reportes/
./scripts/prueba-carga.sh       # RNF-01: 50 usuarios concurrentes, p95 <= 3 s
./scripts/verificar-calidad.sh  # lint + doclint, búsqueda de secretos, dependencias y métricas
./scripts/empaquetar.sh         # dist/sigsop-lab-<v>.zip + SHA256SUMS.txt
./scripts/ejecutar.sh           # inicia la versión construida
```

Estos son los mismos comandos que ejecuta el pipeline
[`.github/workflows/ci-cd.yml`](../.github/workflows/ci-cd.yml). Si una prueba o un control de
calidad falla, el script termina con código 1 y el pipeline no empaqueta ni libera esa versión.

## Configuración

Copie `config/sigsop.properties.ejemplo` como `config/sigsop.properties`; `ejecutar.sh` lo hace
automáticamente si el archivo no existe. Cada clave se puede sustituir con una variable de entorno:
se escribe en mayúsculas, se cambian los puntos por guiones bajos y se agrega el prefijo `SIGSOP_`.
Por ejemplo, `servidor.puerto` se convierte en `SIGSOP_SERVIDOR_PUERTO=9090`.

| Clave | Omisión | Descripción |
|---|---|---|
| `servidor.host` / `servidor.puerto` | `127.0.0.1` / `8080` | Interfaz y puerto de escucha. Para la red local use `0.0.0.0` detrás de un proxy con HTTPS. |
| `persistencia.tipo` | `bd` | `bd` (base de datos) o `memoria` (sin persistencia, para pruebas). `archivo`, de las versiones 1.0.x, equivale a `bd` |
| `datos.directorio` | `datos` | Carpeta de la base de datos (`sigsop.mv.db`) |
| `datos.semilla` | `true` | Carga los datos ficticios si la base está vacía |
| `bd.url` | vacío | URL de JDBC; vacío usa la base H2 de `datos.directorio` |
| `bd.usuario` / `bd.contrasena` | `sigsop` / vacío | Cuenta de la base. Indique la contraseña en la variable `SIGSOP_BD_CONTRASENA`, no en el archivo |
| `sesion.minutosInactividad` | `30` | Expiración de la sesión |
| `seguridad.intentosMaximos` / `seguridad.minutosBloqueo` | `5` / `15` | Bloqueo por intentos fallidos |
| `seguridad.cookieSegura` | `false` | Ponga `true` cuando se sirva por HTTPS |
| `horario.dias`, `horario.inicio`, `horario.fin` | lunes a sábado, 07:00 a 21:00 | Horario hábil para la regla RN-03 |
| `reglas.minutosAsignacionAlta` | `30` | Minutos hábiles máximos para asignar una solicitud de prioridad alta |
| `notificaciones.buzon` | `correos-salientes.txt` | Buzón de salida de los avisos por correo (no se usa SMTP) |

## Operación

| Script | Uso |
|---|---|
| `verificar-salud.sh [URL] [VERSION] [SEG]` / `.ps1` | Comprueba que `/salud` responda `OK`, con la versión esperada si se indica |
| `prueba-humo.sh [URL]` | Recorre el flujo crítico por HTTP: salud, inicio de sesión con CSRF, panel, solicitudes, reportes y cierre de sesión |
| `inicializar-datos.sh [datos] [correo]` | Crea una base limpia, solo con la cuenta `admin` |
| `respaldar.sh [datos] [respaldos]` / `.ps1` | Con la aplicación detenida, crea un respaldo `tar.gz` verificado, registra su SHA-256 y conserva los 10 más recientes |
| `restaurar.sh ARCHIVO [datos]` / `.ps1` | Restaura un respaldo y guarda los datos actuales como `datos.antes-de-restaurar-<fecha>` |
| `desplegar.sh PAQUETE.zip [--humo]` | Verifica el SHA-256 e instala la versión, respalda los datos, arranca la versión y comprueba su salud; si la comprobación falla, **revierte automáticamente** |
| `revertir.sh [VERSION]` | Rollback a la versión anterior desplegada con éxito, o a la indicada. Si es una 1.0.x, copia la base a los archivos TSV que esa versión entiende |
| `detener.sh` | Detiene la instancia administrada por `desplegar.sh` |

`desplegar.sh`, `revertir.sh` y `detener.sh` se usan desde el repositorio; el ZIP de la release no los
incluye.

Los procedimientos completos están en el plan de despliegue y el plan de rollback, ambos en
`02_Gestion_CI_CD/`.

## Base de datos

Las tablas, las cuentas de demostración, cómo consultar la base y cómo migrarla están en
[database/README.md](database/README.md). Los datos TSV de una versión 1.0.x se copian solos a la base
en el primer inicio; los archivos originales no se modifican.

## Estructura

```text
03_Software/
├── src/main/java/sigsop/
│   ├── Aplicacion.java      punto de entrada (--version, --hash, --config=, --inicializar=, --exportar-tsv=)
│   ├── config/              configuración, versión, preparación de la base y raíz de composición (Contenedor)
│   ├── dominio/             entidades, enumeraciones, horario hábil y excepciones de negocio
│   ├── persistencia/        repositorios JDBC y en memoria (Repository + Factory), transacciones y migración
│   ├── notificaciones/      eventos de solicitud y notificadores (Observer)
│   ├── servicios/           casos de uso, autenticación y reportes
│   └── web/                 servidor HTTP, sesiones, filtros (Decorator), controladores y vistas
├── src/main/resources/web/  estilos.css y app.js
├── tests/java/sigsop/pruebas/  ejecutor de pruebas propio y casos de prueba CP-NN
├── tests/recursos/          datos de la versión 1.0.1 para probar la migración
├── lib/                     motor H2, su licencia y su SHA-256
├── config/                  sigsop.properties.ejemplo
├── database/                esquema SQL, datos ficticios y guía de migración
└── scripts/                 construcción, pruebas, calidad, empaquetado y operación
```

## Seguridad

- Las contraseñas se guardan con PBKDF2-HMAC-SHA256 (600 000 iteraciones) y una sal única por
  usuario. La cuenta se bloquea tras 5 intentos fallidos y el mensaje de error es genérico.
- La sesión usa un identificador aleatorio de 256 bits en una cookie `HttpOnly; SameSite=Lax`. El
  identificador se renueva al iniciar sesión y la sesión expira tras 30 minutos de inactividad.
- Todos los formularios llevan un token CSRF. Toda la salida HTML se escapa y se envían las
  cabeceras CSP, `X-Frame-Options: DENY` y `nosniff`.
- La exportación CSV neutraliza fórmulas para evitar la inyección CSV. El cuerpo de las peticiones
  se limita a 64 KiB y las páginas de error no muestran trazas internas.
- El repositorio no contiene credenciales reales. El archivo `config/sigsop.properties` y las
  carpetas `datos/` y `respaldos/` están excluidos por `.gitignore`.
