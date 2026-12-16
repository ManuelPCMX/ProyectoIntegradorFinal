#!/usr/bin/env bash
# =====================================================================
#  construir.sh — Compila SIGSOP-Lab y genera el JAR ejecutable.
#  Requiere únicamente un JDK 17 o superior (javac, jar).
#
#  Resultado:
#    build/clases/            clases de la aplicación + recursos + semilla
#    build/pruebas/           clases de las pruebas automatizadas
#    dist/sigsop-lab-<v>.jar  JAR ejecutable (java -jar)
#
#  Uso:  ./scripts/construir.sh
#  Código de salida distinto de 0 si hay errores o avisos del compilador
#  (-Werror): un aviso también bloquea el pipeline.
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

VERSION="$(tr -d ' \r\n' < VERSION)"
JAR="dist/sigsop-lab-${VERSION}.jar"
OPCIONES=(-encoding UTF-8 --release 17 -Xlint:all -Werror)

echo "== SIGSOP-Lab ${VERSION} · construcción =="
java -version 2>&1 | head -1

# 1) Limpiar compilaciones anteriores.
rm -rf build dist
mkdir -p build/clases build/pruebas dist

FUENTES="$(mktemp)"; PRUEBAS="$(mktemp)"
trap 'rm -f "$FUENTES" "$PRUEBAS"' EXIT

# 2) Compilar el código fuente de la aplicación.
find src/main/java -name "*.java" | sort > "$FUENTES"
echo "Compilando $(wc -l < "$FUENTES" | tr -d ' ') archivos de la aplicación..."
javac "${OPCIONES[@]}" -d build/clases "@$FUENTES"

# 3) Copiar recursos (interfaz web) y datos semilla dentro del classpath.
[ -d src/main/resources ] && cp -R src/main/resources/. build/clases/
mkdir -p build/clases/semilla
cp database/semilla/*.tsv build/clases/semilla/ 2>/dev/null || true
printf 'version=%s\n' "$VERSION" > build/clases/sigsop-version.properties

# 4) Compilar las pruebas con la aplicación en el classpath.
find tests/java -name "*.java" | sort > "$PRUEBAS"
echo "Compilando $(wc -l < "$PRUEBAS" | tr -d ' ') archivos de pruebas..."
javac "${OPCIONES[@]}" -cp build/clases -d build/pruebas "@$PRUEBAS"

# 5) Empaquetar el JAR ejecutable.
# En Windows la herramienta jar falla con AccessDeniedException al mover su archivo
# temporal desde %TEMP% (DEF-04); se usa un directorio temporal dentro de build/.
mkdir -p build/tmp
jar -J-Djava.io.tmpdir=build/tmp --create --file "$JAR" --main-class sigsop.Aplicacion -C build/clases .
echo "JAR generado: $JAR ($(wc -c < "$JAR" | tr -d ' ') bytes)"
echo "Construcción exitosa."
