#!/usr/bin/env bash
# =====================================================================
#  prueba-humo.sh — Prueba de humo posterior al despliegue: verifica por
#  HTTP que la aplicación instalada responde y que su flujo crítico
#  funciona (salud, inicio de sesión con CSRF, panel, solicitudes,
#  reportes, recursos estáticos y cierre de sesión).
#  Uso:  ./scripts/prueba-humo.sh [URL_BASE]
#  Cuenta: SIGSOP_HUMO_USUARIO / SIGSOP_HUMO_CONTRASENA; por omisión la
#  cuenta FICTICIA de coordinación de los datos semilla de demostración.
# =====================================================================
set -uo pipefail

URL="${1:-http://127.0.0.1:8080}"
USUARIO="${SIGSOP_HUMO_USUARIO:-coordinacion}"
CONTRASENA="${SIGSOP_HUMO_CONTRASENA:-Coord2026}"
TEMPORAL="$(mktemp -d)"
trap 'rm -rf "$TEMPORAL"' EXIT
COOKIES="$TEMPORAL/cookies.txt"
CUERPO="$TEMPORAL/cuerpo.html"

fallar() { echo "  [FALLO] $1" >&2; echo "Prueba de humo: FALLIDA" >&2; exit 1; }
paso()   { echo "  [OK]    $1"; }
codigo() { curl -sS --max-time 10 -o "$CUERPO" -w '%{http_code}' -b "$COOKIES" -c "$COOKIES" "$@"; }
token()  { sed -n 's/.*name="_csrf" value="\([^"]*\)".*/\1/p' "$CUERPO" | head -n 1; }

echo "== Prueba de humo de SIGSOP-Lab en $URL =="
"$(dirname "$0")/verificar-salud.sh" "$URL" "" 30 > /dev/null || fallar "/salud no responde OK"
paso "/salud responde con estado OK"

[ "$(codigo "$URL/login")" = 200 ] || fallar "GET /login"
TOKEN="$(token)"
[ -n "$TOKEN" ] || fallar "la página de inicio de sesión no incluye token CSRF"
paso "La página de inicio de sesión carga con token CSRF"

[ "$(codigo "$URL/recursos/estilos.css")" = 200 ] || fallar "hoja de estilos"
paso "Recursos estáticos disponibles"

ESTADO="$(codigo --data-urlencode "_csrf=$TOKEN" --data-urlencode "usuario=$USUARIO" \
  --data-urlencode "contrasena=$CONTRASENA" "$URL/login")"
[ "$ESTADO" = 303 ] || fallar "inicio de sesión de $USUARIO (HTTP $ESTADO)"
paso "Inicio de sesión de $USUARIO"

[ "$(codigo "$URL/")" = 200 ] && grep -q 'action="/logout"' "$CUERPO" || fallar "panel principal"
paso "Panel principal con sesión activa"

[ "$(codigo "$URL/solicitudes")" = 200 ] || fallar "lista de solicitudes"
paso "Lista de solicitudes"

if [ "$(codigo "$URL/reportes")" = 200 ]; then paso "Reportes"; else echo "  [--]    Reportes no disponibles para el rol de $USUARIO"; fi

TOKEN="$(token)"
[ "$(codigo --data-urlencode "_csrf=$TOKEN" "$URL/logout")" = 303 ] || fallar "cierre de sesión"
[ "$(codigo "$URL/")" = 303 ] || fallar "la sesión sigue activa después de salir"
paso "Cierre de sesión"

echo "Prueba de humo: EXITOSA"
