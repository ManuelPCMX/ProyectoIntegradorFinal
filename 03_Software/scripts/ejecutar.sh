#!/usr/bin/env bash
# =====================================================================
#  ejecutar.sh — Inicia SIGSOP-Lab (desde el paquete descomprimido o
#  desde 03_Software después de ./scripts/construir.sh).
#  Si no existe config/sigsop.properties lo crea a partir del ejemplo.
#  Uso:  ./scripts/ejecutar.sh        (Ctrl+C para detener)
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"
command -v java > /dev/null || { echo "Se requiere Java 17 o superior (java no está en el PATH)." >&2; exit 1; }

VERSION="$(tr -d ' \r\n' < VERSION)"
JAR=""
for candidato in "sigsop-lab-$VERSION.jar" "dist/sigsop-lab-$VERSION.jar"; do
  [ -f "$candidato" ] && JAR="$candidato" && break
done
[ -n "$JAR" ] || { echo "No se encontró sigsop-lab-$VERSION.jar (¿ejecutó ./scripts/construir.sh?)." >&2; exit 1; }

if [ ! -f config/sigsop.properties ]; then
  cp config/sigsop.properties.ejemplo config/sigsop.properties
  echo "Se creó config/sigsop.properties a partir del ejemplo (revíselo antes de usarlo en producción)."
fi
exec java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar "$JAR" --config=config/sigsop.properties "$@"
