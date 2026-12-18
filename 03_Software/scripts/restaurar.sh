#!/usr/bin/env bash
# =====================================================================
#  restaurar.sh — Restaura un respaldo tar.gz en el directorio de datos.
#  El contenido actual NO se borra: se conserva como
#  <datos>.antes-de-restaurar-<fecha> para poder deshacer la operación.
#  Detenga SIGSOP-Lab antes de restaurar (se verifica en /salud).
#  Acepta respaldos de la versión 1.1.0 (base de datos) y de las 1.0.x
#  (TSV); estos últimos se copian a la base al iniciar la aplicación.
#  Uso:  ./scripts/restaurar.sh ARCHIVO.tar.gz [DIR_DATOS] [--forzar]
# =====================================================================
set -euo pipefail

ARCHIVO=""; DATOS="datos"; FORZAR=0
for a in "$@"; do
  case "$a" in
    --forzar) FORZAR=1 ;;
    *.tar.gz) ARCHIVO="$a" ;;
    *) DATOS="$a" ;;
  esac
done
[ -f "$ARCHIVO" ] || { echo "Uso: $0 ARCHIVO.tar.gz [DIR_DATOS] [--forzar]" >&2; exit 1; }

SUMAS="$(dirname "$ARCHIVO")/SHA256SUMS.txt"
if [ -f "$SUMAS" ] && grep -qE "[ *]$(basename "$ARCHIVO")\$" "$SUMAS"; then
  (cd "$(dirname "$ARCHIVO")" && grep -E "[ *]$(basename "$ARCHIVO")\$" SHA256SUMS.txt | tail -n 1 | sha256sum -c -)
fi
LISTA="$(tar -tzf "$ARCHIVO")"
[[ "$LISTA" == *sigsop.mv.db* || "$LISTA" == *usuarios.tsv* ]] || { echo "El respaldo no contiene datos de SIGSOP-Lab" >&2; exit 1; }

URL="${SIGSOP_URL:-http://127.0.0.1:${SIGSOP_SERVIDOR_PUERTO:-8080}}"
if [ "$FORZAR" = 0 ] && curl -fsS --max-time 2 "$URL/salud" > /dev/null 2>&1; then
  echo "SIGSOP-Lab está en ejecución en $URL: deténgalo antes de restaurar (o use --forzar)." >&2
  exit 1
fi

ABSOLUTO="$(cd "$(dirname "$ARCHIVO")" && pwd)/$(basename "$ARCHIVO")"
if [ -d "$DATOS" ]; then
  PREVIO="${DATOS%/}.antes-de-restaurar-$(date +%Y%m%d-%H%M%S)"
  mv "$DATOS" "$PREVIO"
  echo "Datos actuales conservados en $PREVIO"
fi
mkdir -p "$DATOS"
(cd "$DATOS" && tar -xzf "$ABSOLUTO")
echo "Restaurado $(basename "$ARCHIVO") en $DATOS."
