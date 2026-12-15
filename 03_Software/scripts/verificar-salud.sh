#!/usr/bin/env bash
# =====================================================================
#  verificar-salud.sh — Comprueba que SIGSOP-Lab responde en /salud con
#  estado OK y, si se indica, con la versión esperada. Reintenta cada
#  segundo hasta agotar el límite (útil justo después de iniciar).
#  Uso:  ./scripts/verificar-salud.sh [URL_BASE] [VERSION_ESPERADA] [SEGUNDOS]
#        ./scripts/verificar-salud.sh http://127.0.0.1:8080 0.9.0 60
#  Salida: 0 si está sano; 1 si no responde o la versión no coincide.
# =====================================================================
set -uo pipefail

URL="${1:-http://127.0.0.1:8080}"
ESPERADA="${2:-}"
ESPERADA="${ESPERADA#v}"
LIMITE="${3:-30}"
ULTIMA=""

for ((i = 1; i <= LIMITE; i++)); do
  if RESPUESTA="$(curl -fsS --max-time 3 "$URL/salud" 2>/dev/null)"; then
    ULTIMA="$RESPUESTA"
    VERSION="$(sed -n 's/.*"version":"\([^"]*\)".*/\1/p' <<< "$RESPUESTA")"
    if grep -q '"estado":"OK"' <<< "$RESPUESTA" && { [ -z "$ESPERADA" ] || [ "$VERSION" = "$ESPERADA" ]; }; then
      echo "Salud OK · versión $VERSION · $RESPUESTA"
      exit 0
    fi
  fi
  sleep 1
done

echo "Salud NO OK en $URL/salud tras ${LIMITE} s (versión esperada: ${ESPERADA:-cualquiera})." >&2
echo "Última respuesta: ${ULTIMA:-sin respuesta}" >&2
exit 1
