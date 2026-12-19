#!/usr/bin/env bash
# =====================================================================
#  ensayo-continuidad.sh — CP-70: operación continua con dos paros.
#  Despliega un paquete liberado y consulta /salud durante MINUTOS. A un
#  tercio del tiempo mata el proceso (kill -9) y lo reinicia; a dos tercios
#  hace un mantenimiento: detener, respaldar e iniciar. Comprueba que una
#  solicitud registrada antes de cada paro siga ahí después. Use 3 minutos
#  o más: el error #68 solo aparece tras unos 45 segundos encendida.
#  Uso:  ./scripts/ensayo-continuidad.sh RUTA/sigsop-lab-X.Y.Z.zip SALIDA [MINUTOS]
# =====================================================================
set -euo pipefail
ZIP="${1:?falta el paquete}"; SALIDA="${2:?falta la carpeta de salida}"; MINUTOS="${3:-60}"
INTERVALO=1
export SIGSOP_DESTINO="${SIGSOP_DESTINO:-$PWD/ensayo-continuidad}"
mkdir -p "$SALIDA"; SALIDA="$(cd "$SALIDA" && pwd)"
AQUI="$(cd "$(dirname "$0")" && pwd)"

"$AQUI/desplegar.sh" "$ZIP" --humo
source "$AQUI/lib-despliegue.sh"
preparar_destino
VERSION="$(version_actual)"
URL="$(url_base)"
BITACORA="$SALIDA/bitacora.txt"
: > "$BITACORA"
source "$AQUI/lib-ensayo.sh"

rm -f "$SALIDA/muestras.tsv"
"$AQUI/medir-disponibilidad.sh" medir "$URL" "$SALIDA/muestras.tsv" "$MINUTOS" "$INTERVALO" &
MEDIDOR=$!
trap 'kill "$MEDIDOR" 2> /dev/null || true; detener' EXIT
anotar "Inicia la medición de SIGSOP-Lab $VERSION: $MINUTOS min, una consulta cada $INTERVALO s."
sleep $(( MINUTOS * 20 ))

entrar; FOLIO="$(registrar_solicitud 1)"
anotar "Se registra $FOLIO."
INICIO=$SECONDS
kill -9 "$(cat "$DESTINO/sigsop.pid")"
anotar "Falla provocada: kill -9 al proceso."
rm -f "$DESTINO/sigsop.pid"
iniciar "$VERSION"; verificar "$VERSION"
anotar "Servicio recuperado en $(( SECONDS - INICIO )) s."
comprobar "$FOLIO"
sleep $(( MINUTOS * 20 ))

entrar; FOLIO="$(registrar_solicitud 2)"
anotar "Se registra $FOLIO."
INICIO=$SECONDS
anotar "Mantenimiento: detener, respaldar e iniciar."
detener; respaldar_datos; iniciar "$VERSION"; verificar "$VERSION"
anotar "Servicio recuperado en $(( SECONDS - INICIO )) s."
comprobar "$FOLIO"

wait "$MEDIDOR"
anotar "Termina la medición."
{ echo "CP-70 · Ensayo de continuidad · SIGSOP-Lab $VERSION"
  "$AQUI/medir-disponibilidad.sh" resumen "$SALIDA/muestras.tsv" --ensayo; } | tee "$SALIDA/resumen.txt"
