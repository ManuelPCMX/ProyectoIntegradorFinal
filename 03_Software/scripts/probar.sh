#!/usr/bin/env bash
# =====================================================================
#  probar.sh — Construye SIGSOP-Lab y ejecuta las pruebas automatizadas
#  (unitarias, de integración, funcionales HTTP, de seguridad y de
#  regresión). Guarda el registro en build/reportes/.
#
#  Uso:  ./scripts/probar.sh [--sin-construir]
#  Código de salida: 0 = todas las pruebas pasaron · 1 = hubo fallos.
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

if [[ "${1:-}" != "--sin-construir" ]]; then
  ./scripts/construir.sh
fi

# Separador del classpath: ";" en Windows (Git Bash), ":" en Linux/macOS.
SEP=":"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";" ;; esac

mkdir -p build/reportes
REPORTE="build/reportes/resultados-pruebas.txt"

set +e
java -Dstdout.encoding=UTF-8 -Dsigsop.reporte=build/reportes/resultados-pruebas.tsv \
     -cp "build/clases${SEP}build/pruebas${SEP}$(echo lib/h2-*.jar)" sigsop.pruebas.EjecutorDePruebas | tee "$REPORTE"
ESTADO=${PIPESTATUS[0]}
set -e

echo "Registro de pruebas: $REPORTE"
exit "$ESTADO"
