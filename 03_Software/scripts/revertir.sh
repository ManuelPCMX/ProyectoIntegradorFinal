#!/usr/bin/env bash
# =====================================================================
#  revertir.sh — Rollback: vuelve a una versión instalada anteriormente.
#  Sin VERSION toma la última versión desplegada con éxito distinta de
#  la actual (según historial.tsv). Detiene la versión actual, respalda
#  los datos, inicia la elegida y comprueba /salud con su versión.
#  Los datos se conservan: si la versión elegida es 1.0.x, la base de
#  datos se copia a los archivos TSV que esa versión entiende;
#  con --respaldo ARCHIVO además se restauran los datos de ese respaldo.
#  Uso:  ./scripts/revertir.sh [VERSION] [--destino DIR] [--puerto N]
#            [--respaldo ARCHIVO.tar.gz]
# =====================================================================
set -euo pipefail
source "$(dirname "$0")/lib-despliegue.sh"

OBJETIVO=""; RESPALDO=""
while [ $# -gt 0 ]; do
  case "$1" in
    --destino) DESTINO="$2"; shift 2 ;;
    --puerto) PUERTO="$2"; shift 2 ;;
    --respaldo) RESPALDO="$2"; shift 2 ;;
    *) OBJETIVO="${1#v}"; shift ;;
  esac
done

[ -d "$DESTINO/versiones" ] || error "no hay despliegues en $DESTINO"
preparar_destino
ACTUAL="$(version_actual)"
if [ -z "$OBJETIVO" ]; then
  OBJETIVO="$(awk -F'\t' -v actual="$ACTUAL" 'NR > 1 && $5 == "EXITOSO" && $3 != actual { v = $3 } END { print v }' "$DESTINO/historial.tsv")"
  [ -n "$OBJETIVO" ] || error "no hay una versión anterior desplegada con éxito"
fi
[ "$OBJETIVO" != "$ACTUAL" ] || error "la versión $OBJETIVO ya está en servicio"
[ -d "$DESTINO/versiones/$OBJETIVO" ] || error "la versión $OBJETIVO no está instalada"

echo "== Rollback de SIGSOP-Lab: ${ACTUAL:-ninguna} → $OBJETIVO =="
detener
asegurar_puerto_libre
respaldar_datos
if [ -n "$RESPALDO" ]; then
  "$SCRIPTS/restaurar.sh" "$RESPALDO" "$DESTINO/compartido/datos" --forzar
fi
adaptar_datos "$OBJETIVO" "$ACTUAL" || { iniciar "$ACTUAL"; error "no se pudieron adaptar los datos; sigue en servicio la versión $ACTUAL"; }
iniciar "$OBJETIVO" || error "no se pudo iniciar la versión $OBJETIVO"
if verificar "$OBJETIVO"; then
  echo "$OBJETIVO" > "$DESTINO/VERSION_ACTUAL"
  registrar REVERSION "$OBJETIVO" "$ACTUAL" EXITOSO
  echo "Rollback exitoso: SIGSOP-Lab $OBJETIVO en $(url_base)"
else
  mostrar_registro
  registrar REVERSION "$OBJETIVO" "$ACTUAL" FALLIDO
  error "la versión $OBJETIVO no superó la verificación de salud"
fi
