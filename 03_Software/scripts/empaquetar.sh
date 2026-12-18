#!/usr/bin/env bash
# =====================================================================
#  empaquetar.sh — Genera el paquete de distribución reproducible de
#  SIGSOP-Lab a partir del JAR construido:
#    dist/sigsop-lab-<v>.zip   JAR + configuración de ejemplo + SQL
#                              + scripts de operación
#    dist/SHA256SUMS.txt       sumas de verificación de los artefactos
#  Uso:  ./scripts/empaquetar.sh   (requiere ./scripts/construir.sh antes)
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

VERSION="$(tr -d ' \r\n' < VERSION)"
NOMBRE="sigsop-lab-${VERSION}"
JAR="dist/${NOMBRE}.jar"
[ -f "$JAR" ] || { echo "No existe $JAR: ejecute primero ./scripts/construir.sh"; exit 1; }

ETAPA="build/paquete/${NOMBRE}"
rm -rf build/paquete && mkdir -p "$ETAPA"/{config,database,scripts}

cp "$JAR" "$ETAPA/"
cp config/*.ejemplo "$ETAPA/config/" 2>/dev/null || true
[ -d database ] && cp -R database/. "$ETAPA/database/"
for s in ejecutar inicializar-datos respaldar restaurar verificar-salud prueba-humo; do
  for ext in sh ps1; do
    [ -f "scripts/$s.$ext" ] && cp "scripts/$s.$ext" "$ETAPA/scripts/"
  done
done
cp README.md "$ETAPA/LEEME.md" 2>/dev/null || true
cp ../LICENSE "$ETAPA/LICENSE" 2>/dev/null || true
cp lib/LEEME.md "$ETAPA/LICENCIA-H2.md"
echo "$VERSION" > "$ETAPA/VERSION"

# Un ZIP se crea con la herramienta jar del JDK (-M: sin manifiesto) para no
# depender de utilidades externas en Windows.
(cd build/paquete && jar --create --no-manifest --file "../../dist/${NOMBRE}.zip" "${NOMBRE}")

(cd dist && sha256sum "${NOMBRE}.jar" "${NOMBRE}.zip" > SHA256SUMS.txt)
echo "Paquete generado: dist/${NOMBRE}.zip"
cat dist/SHA256SUMS.txt
