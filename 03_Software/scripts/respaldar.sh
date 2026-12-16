#!/usr/bin/env bash
# =====================================================================
#  respaldar.sh — Respalda el directorio de datos de SIGSOP-Lab en un
#  archivo tar.gz con fecha, comprueba que se puede leer, registra su
#  SHA-256 y conserva solo los N respaldos más recientes.
#  Uso:  ./scripts/respaldar.sh [DIR_DATOS] [DIR_RESPALDOS]
#        (por omisión: datos  respaldos; N = SIGSOP_RESPALDOS_CONSERVAR o 10)
#  Imprime en la última línea la ruta del respaldo creado.
# =====================================================================
set -euo pipefail

DATOS="${1:-datos}"
DESTINO="${2:-respaldos}"
CONSERVAR="${SIGSOP_RESPALDOS_CONSERVAR:-10}"

[ -d "$DATOS" ] || { echo "No existe el directorio de datos: $DATOS" >&2; exit 1; }
mkdir -p "$DESTINO"
DESTINO="$(cd "$DESTINO" && pwd)"

NOMBRE="sigsop-datos-$(date +%Y%m%d-%H%M%S)"
ARCHIVO="$DESTINO/$NOMBRE.tar.gz"
n=1
while [ -e "$ARCHIVO" ]; do ARCHIVO="$DESTINO/$NOMBRE-$n.tar.gz"; n=$((n + 1)); done

# Rutas relativas: GNU tar interpreta «C:» como un host remoto en Windows.
(cd "$DATOS" && tar -czf "$ARCHIVO" .)
tar -tzf "$ARCHIVO" > /dev/null
(cd "$DESTINO" && sha256sum "$(basename "$ARCHIVO")" >> SHA256SUMS.txt)
TABLAS="$(tar -tzf "$ARCHIVO" | grep -c '\.tsv$' || true)"
echo "Respaldo verificado: $TABLAS tablas · $(wc -c < "$ARCHIVO" | tr -d ' ') bytes"

ls -1t "$DESTINO"/sigsop-datos-*.tar.gz | tail -n +"$((CONSERVAR + 1))" | while read -r viejo; do
  rm -f "$viejo" && echo "Rotación: se eliminó $(basename "$viejo")"
done
echo "$ARCHIVO"
