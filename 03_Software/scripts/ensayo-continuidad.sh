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
GALLETAS="$(mktemp)"
BITACORA="$SALIDA/bitacora.txt"
: > "$BITACORA"
anotar() { echo "$(date '+%Y-%m-%d %H:%M:%S')  $*" | tee -a "$BITACORA"; }

pagina() { curl -fsS -c "$GALLETAS" -b "$GALLETAS" "$URL$1"; }
token() { sed -n 's/.*name="_csrf" value="\([^"]*\)".*/\1/p' | head -n 1; }
entrar() {
  : > "$GALLETAS"
  local t; t="$(pagina /login | token)"
  curl -fsS -o /dev/null -c "$GALLETAS" -b "$GALLETAS" --data-urlencode "_csrf=$t" \
    -d usuario=docente1 -d contrasena=Usuario2026 "$URL/login"
}
registrar_solicitud() { # $1 tipo de falla; escribe el folio
  local t; t="$(pagina /solicitudes/nueva | token)"
  curl -fsS -o /dev/null -w '%{redirect_url}' -c "$GALLETAS" -b "$GALLETAS" --data-urlencode "_csrf=$t" \
    -d laboratorio=2 -d equipo=sin-equipo -d tipoFalla="$1" -d impacto=no -d decision=distinta \
    --data-urlencode "descripcion=Solicitud del ensayo de continuidad" "$URL/solicitudes" | grep -oE 'SOL-[0-9]{4}-[0-9]{4}'
}
comprobar() { # la solicitud $1 sigue en la base
  entrar
  local lista; lista="$(pagina /solicitudes)"
  if grep -q "$1" <<< "$lista"; then anotar "La solicitud $1 se conserva."; else anotar "ERROR: falta la solicitud $1."; exit 1; fi
}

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
