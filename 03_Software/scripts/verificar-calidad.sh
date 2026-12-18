#!/usr/bin/env bash
# =====================================================================
#  verificar-calidad.sh — Controles automatizados de calidad y seguridad
#  que ejecuta la etapa «calidad» del pipeline:
#    1. Análisis estático del compilador: -Xlint:all y -Xdoclint (Javadoc
#       con sintaxis, HTML y referencias válidas) tratados como errores.
#    2. Búsqueda de secretos (tokens, llaves privadas, contraseñas) en los
#       archivos versionados.
#    3. Control de dependencias: el código solo importa paquetes del JDK y el
#       único JAR de terceros es el motor H2 autorizado en lib/SHA256SUMS.txt.
#    4. Métricas de tamaño y complejidad por clase (build/reportes/metricas.tsv).
#  Uso:  ./scripts/verificar-calidad.sh
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
REPO="$(cd "$RAIZ/.." && pwd)"
cd "$RAIZ"
mkdir -p build/reportes build/calidad
FALLOS=0

echo "== 1. Análisis estático del compilador (lint + doclint) =="
FUENTES="$(mktemp)"; trap 'rm -f "$FUENTES"' EXIT
find src/main/java -name "*.java" | sort > "$FUENTES"
if javac -encoding UTF-8 --release 17 -Xlint:all -Xdoclint:all,-missing -Werror \
        -d build/calidad "@$FUENTES"; then
  echo "   OK: sin avisos de lint ni de Javadoc."
else
  echo "   ERROR: el análisis estático encontró problemas."; FALLOS=$((FALLOS+1))
fi

echo "== 2. Búsqueda de secretos en archivos versionados =="
PATRONES='(AKIA[0-9A-Z]{16}|gh[pousr]_[A-Za-z0-9]{30,}|-----BEGIN [A-Z ]*PRIVATE KEY-----|xox[baprs]-[A-Za-z0-9-]{10,}|AIza[0-9A-Za-z_-]{35})'
if (cd "$REPO" && git ls-files -z 2>/dev/null | xargs -0 grep -I -n -E "$PATRONES" -- 2>/dev/null); then
  echo "   ERROR: se encontraron posibles secretos."; FALLOS=$((FALLOS+1))
else
  echo "   OK: no se encontraron tokens ni llaves privadas."
fi
if [ -f config/sigsop.properties ] && (cd "$REPO" && git ls-files --error-unmatch 03_Software/config/sigsop.properties >/dev/null 2>&1); then
  echo "   ERROR: config/sigsop.properties (configuración real) está versionado."; FALLOS=$((FALLOS+1))
fi

echo "== 3. Control de dependencias =="
MOTOR="$(awk '{print $2}' lib/SHA256SUMS.txt | tr -d '*\r')"
JARS="$(cd "$REPO" && git ls-files '*.jar' 2>/dev/null | grep -vxF "03_Software/lib/$MOTOR" || true)"
(cd lib && sha256sum -c SHA256SUMS.txt) || { echo "   ERROR: la suma SHA-256 del motor no coincide."; FALLOS=$((FALLOS+1)); }
EXTERNOS="$(grep -rhoE '^import (static )?[a-zA-Z0-9_.]+' src/main/java | awk '{print $NF}' \
            | grep -vE '^(java|javax|jdk|com\.sun\.net\.httpserver|sigsop)\.' | sort -u || true)"
if [ -n "$JARS" ] || [ -n "$EXTERNOS" ]; then
  echo "   ERROR: dependencias externas no autorizadas:"; echo "$JARS"; echo "$EXTERNOS"; FALLOS=$((FALLOS+1))
else
  echo "   OK: el código solo usa el JDK; único JAR externo: $MOTOR."
fi

echo "== 4. Métricas por clase =="
METRICAS="build/reportes/metricas.tsv"
printf 'clase\tlineas_codigo\tmetodos\tpuntos_de_decision\timportaciones_internas\n' > "$METRICAS"
while IFS= read -r archivo; do
  clase="$(echo "$archivo" | sed -e 's#src/main/java/##' -e 's#\.java$##' -e 's#/#.#g')"
  loc="$(grep -cvE '^\s*($|//|\*|/\*)' "$archivo" || true)"
  metodos="$(grep -cE '^\s*(public|private|protected|static|final|synchronized|default)[^=;]*\([^;]*\)\s*(throws [A-Za-z., ]+)?\s*\{' "$archivo" || true)"
  decisiones="$( (grep -oE '\b(if|for|while|case|catch)\b|&&|\|\||\?' "$archivo" || true) | wc -l | tr -d ' ')"
  internas="$(grep -cE '^import sigsop\.' "$archivo" || true)"
  printf '%s\t%s\t%s\t%s\t%s\n' "$clase" "$loc" "$metodos" "$decisiones" "$internas" >> "$METRICAS"
done < "$FUENTES"
TOTAL_LOC="$(awk -F'\t' 'NR>1{s+=$2} END{print s+0}' "$METRICAS")"
echo "   Clases: $(($(wc -l < "$METRICAS")-1)) · líneas de código: $TOTAL_LOC · detalle en $METRICAS"
echo "   Clases con más puntos de decisión:"
awk -F'\t' 'NR>1{print $4"\t"$1}' "$METRICAS" | sort -rn | head -5 | sed 's/^/     /'

echo
if [ "$FALLOS" -gt 0 ]; then
  echo "Calidad: $FALLOS control(es) fallaron."; exit 1
fi
echo "Calidad: todos los controles pasaron."
