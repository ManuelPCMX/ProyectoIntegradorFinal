#!/usr/bin/env bash
# =====================================================================
#  detener.sh — Detiene la instancia administrada por desplegar.sh.
#  Uso:  ./scripts/detener.sh [--destino DIR]
# =====================================================================
set -euo pipefail
source "$(dirname "$0")/lib-despliegue.sh"
[ "${1:-}" = "--destino" ] && DESTINO="$2"
[ -d "$DESTINO" ] || error "no existe el destino $DESTINO"
DESTINO="$(cd "$DESTINO" && pwd)"
detener
echo "SIGSOP-Lab detenido (destino $DESTINO)."
