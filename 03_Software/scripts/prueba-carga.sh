#!/usr/bin/env bash
# =====================================================================
#  prueba-carga.sh — CP-41: prueba de carga del RNF-01 (50 usuarios
#  concurrentes, p95 de registro y consulta <= 3 s, 0 errores).
#  Uso:  ./scripts/prueba-carga.sh [USUARIOS] [CICLOS] [LIMITE_P95_MS]
#        (requiere ./scripts/construir.sh antes)
# =====================================================================
set -euo pipefail
cd "$(dirname "$0")/.."
[ -d build/pruebas ] || { echo "Ejecute primero ./scripts/construir.sh" >&2; exit 1; }
SEP=":"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";" ;; esac
mkdir -p build/reportes
java -Dstdout.encoding=UTF-8 -cp "build/clases${SEP}build/pruebas${SEP}$(echo lib/h2-*.jar)" sigsop.pruebas.PruebaDeCarga "${@:-50}" \
  | tee build/reportes/prueba-carga.txt
