#!/usr/bin/env bash
# =====================================================================
#  simular-mes.sh — CP-49: SIMULACIÓN de un mes de operación (RNF-04).
#
#  Qué es real:     la aplicación en marcha, cada consulta a /salud, cada
#                   paro y reinicio, y las solicitudes que se registran.
#  Qué es simulado: el calendario (un mes pasa en minutos) y los
#                   incidentes: su fecha y duración son supuestos.
#  Por eso el porcentaje depende de los incidentes supuestos. No sustituye
#  la medición en un servidor real, que hace medir-disponibilidad.sh.
#
#  Uso:  ./scripts/simular-mes.sh RUTA/sigsop-lab-X.Y.Z.zip SALIDA [INICIO] [DIAS]
# =====================================================================
set -euo pipefail
ZIP="${1:?falta el paquete}"; SALIDA="${2:?falta la carpeta de salida}"
INICIO="${3:-2027-01-04}"; DIAS="${4:-30}"
INTERVALO=300                      # segundos simulados entre consultas
PAUSA="${SIGSOP_PAUSA:-0.2}"       # segundos reales entre consultas

# Supuestos: día del mes simulado, hora, minutos sin servicio, tipo y causa.
INCIDENTES=(
  "4|10:00|60|falla|El proceso termina de golpe y el personal tarda una hora en reiniciarlo"
  "10|12:00|180|falla|Corte de electricidad de tres horas"
  "16|08:00|120|falla|Falla del equipo servidor, dos horas"
  "25|07:00|30|mantenimiento|Actualización dentro del horario de atención"
)

export SIGSOP_DESTINO="${SIGSOP_DESTINO:-$PWD/simulacion-mes}"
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
trap detener EXIT

MUESTRAS="$SALIDA/muestras.tsv"
printf 'fecha\tdia_semana\testado\tintervalo_s\n' > "$MUESTRAS"
anotar "SIMULACIÓN de $DIAS días desde $INICIO con SIGSOP-Lab $VERSION. Las fechas entre corchetes son simuladas."
COMIENZO=$SECONDS
FOLIOS=()
TIPO=0

parar() { # $1 tipo de paro · $2 causa · $3 fecha simulada · $4 minutos
  entrar; TIPO=$(( TIPO % 5 + 1 ))
  FOLIOS+=("$(registrar_solicitud "$TIPO")")
  anotar "[$3] Se registra ${FOLIOS[-1]}. $2: $4 min sin servicio."
  if [ "$1" = falla ]; then
    kill -9 "$(cat "$DESTINO/sigsop.pid")"; rm -f "$DESTINO/sigsop.pid"
  else
    detener; respaldar_datos
  fi
}
reanudar() { # $1 fecha simulada
  iniciar "$VERSION"; verificar "$VERSION"
  anotar "[$1] El servicio vuelve."
  comprobar "${FOLIOS[-1]}"
}

for (( d = 1; d <= DIAS; d++ )); do
  fecha="$(date -d "$INICIO + $(( d - 1 )) days" +%F)"; semana="$(date -d "$fecha" +%u)"
  if [ "$semana" = 7 ]; then # domingo, fuera del horario que pide el requisito
    detener; respaldar_datos; iniciar "$VERSION"; verificar "$VERSION"
    anotar "[$fecha] Domingo: respaldo y reinicio semanal, fuera de horario."
    continue
  fi
  hasta=0
  for (( m = 420; m < 1260; m += INTERVALO / 60 )); do # de 7:00 a 21:00
    printf -v hora '%02d:%02d' $(( m / 60 )) $(( m % 60 ))
    if [ "$hasta" -gt 0 ] && [ "$m" -ge "$hasta" ]; then reanudar "$fecha $hora"; hasta=0; fi
    for i in "${INCIDENTES[@]}"; do
      IFS='|' read -r dia inicio minutos tipo causa <<< "$i"
      if [ "$d" = "$dia" ] && [ "$hora" = "$inicio" ]; then
        parar "$tipo" "$causa" "$fecha $hora" "$minutos"; hasta=$(( m + minutos ))
      fi
    done
    estado=FALLA
    if curl -fsS --connect-timeout 1 --max-time 5 "$URL/salud" 2> /dev/null | grep -q '"estado":"OK"'; then estado=OK; fi
    printf '%s %s:00\t%s\t%s\t%s\n' "$fecha" "$hora" "$semana" "$estado" "$INTERVALO" >> "$MUESTRAS"
    sleep "$PAUSA"
  done
done

for f in "${FOLIOS[@]}"; do comprobar "$f"; done
anotar "Termina la simulación: $(( (SECONDS - COMIENZO) / 60 )) minutos reales."

{ echo "CP-49 · SIMULACIÓN de un mes de operación · SIGSOP-Lab $VERSION"
  echo "Calendario e incidentes simulados; aplicación, consultas y paros reales."
  echo "Incidentes supuestos en horario hábil:"
  for i in "${INCIDENTES[@]}"; do
    IFS='|' read -r dia inicio minutos _ causa <<< "$i"
    echo "  día $dia, $inicio, $minutos min: $causa"
  done
} > "$SALIDA/resumen.txt"
codigo=0
"$AQUI/medir-disponibilidad.sh" resumen "$MUESTRAS" >> "$SALIDA/resumen.txt" || codigo=$?
cat "$SALIDA/resumen.txt"
exit "$codigo"
