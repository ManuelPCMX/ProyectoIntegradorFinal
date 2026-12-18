#!/usr/bin/env bash
# =====================================================================
#  respaldar.sh — Respalda el directorio de datos de SIGSOP-Lab en un
#  archivo tar.gz con fecha, comprueba que se puede leer, registra su
#  SHA-256 y conserva solo los N respaldos más recientes.
#  Uso:  ./scripts/respaldar.sh [DIR_DATOS] [DIR_RESPALDOS]
#        [--forzar]
#        (por omisión: datos  respaldos; N = SIGSOP_RESPALDOS_CONSERVAR o 10)
#  Detenga SIGSOP-Lab antes de respaldar: la base de datos está en uso
#  mientras funciona (se verifica en /salud; --forzar omite la revisión).
#  Imprime en la última línea la ruta del respaldo creado.
# =====================================================================
set -euo pipefail

FORZAR=0; RUTAS=()
for a in "$@"; do
  case "$a" in --forzar) FORZAR=1 ;; *) RUTAS+=("$a") ;; esac
done
DATOS="${RUTAS[0]:-datos}"
DESTINO="${RUTAS[1]:-respaldos}"
CONSERVAR="${SIGSOP_RESPALDOS_CONSERVAR:-10}"

[ -d "$DATOS" ] || { echo "No existe el directorio de datos: $DATOS" >&2; exit 1; }
[ -f "$DATOS/sigsop.mv.db" ] || [ -f "$DATOS/usuarios.tsv" ] || { echo "$DATOS no contiene datos de SIGSOP-Lab" >&2; exit 1; }
URL="${SIGSOP_URL:-http://127.0.0.1:${SIGSOP_SERVIDOR_PUERTO:-8080}}"
if [ "$FORZAR" = 0 ] && curl -fsS --max-time 2 "$URL/salud" > /dev/null 2>&1; then
  echo "SIGSOP-Lab está en ejecución en $URL: deténgalo antes de respaldar (o use --forzar)." >&2
  exit 1
fi
mkdir -p "$DESTINO"
DESTINO="$(cd "$DESTINO" && pwd)"

NOMBRE="sigsop-datos-$(date +%Y%m%d-%H%M%S)"
ARCHIVO="$DESTINO/$NOMBRE.tar.gz"
n=1
while [ -e "$ARCHIVO" ]; do ARCHIVO="$DESTINO/$NOMBRE-$n.tar.gz"; n=$((n + 1)); done

# Rutas relativas: GNU tar interpreta «C:» como un host remoto en Windows.
(cd "$DATOS" && tar -czf "$ARCHIVO" .)
# La lista se guarda antes de buscar: «tar | grep -q» falla con pipefail si grep termina primero.
LISTA="$(tar -tzf "$ARCHIVO")"
(cd "$DESTINO" && sha256sum "$(basename "$ARCHIVO")" >> SHA256SUMS.txt)
if [[ "$LISTA" == *sigsop.mv.db* ]]; then CONTENIDO="base de datos"; else CONTENIDO="archivos TSV (1.0.x)"; fi
echo "Respaldo verificado: $CONTENIDO · $(wc -c < "$ARCHIVO" | tr -d ' ') bytes"

ls -1t "$DESTINO"/sigsop-datos-*.tar.gz | tail -n +"$((CONSERVAR + 1))" | while read -r viejo; do
  rm -f "$viejo" && echo "Rotación: se eliminó $(basename "$viejo")"
done
echo "$ARCHIVO"
