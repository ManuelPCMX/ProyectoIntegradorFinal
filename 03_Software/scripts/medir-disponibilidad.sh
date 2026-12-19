#!/usr/bin/env bash
# =====================================================================
#  medir-disponibilidad.sh — Mide la disponibilidad de SIGSOP-Lab (RNF-04).
#
#  Tomar muestras: consulta /salud cada INTERVALO segundos y agrega una
#  línea por consulta a ARCHIVO.tsv. Con MINUTOS = 0 mide hasta detenerlo.
#    ./scripts/medir-disponibilidad.sh medir URL ARCHIVO.tsv [MINUTOS] [INTERVALO]
#
#  Calcular el resultado con las muestras de lunes a sábado, 7:00 a 21:00.
#  Solo da un veredicto si abarcan 28 días y no faltan más del 5 %.
#    ./scripts/medir-disponibilidad.sh resumen ARCHIVO.tsv
#
#  Calcular con todas las muestras, para un ensayo corto. No da veredicto.
#    ./scripts/medir-disponibilidad.sh resumen ARCHIVO.tsv --ensayo
#
#  Salida: 0 si cumple o es un ensayo; 1 si no cumple; 3 si faltan datos.
# =====================================================================
set -euo pipefail

uso() { sed -n '3,17p' "$0" | sed 's/^# \{0,2\}//' >&2; exit 2; }

medir() {
  local url="${1:-}" archivo="${2:-}" minutos="${3:-0}" intervalo="${4:-60}"
  [ -n "$url" ] && [ -n "$archivo" ] || uso
  [ -s "$archivo" ] || printf 'fecha\tdia_semana\testado\tintervalo_s\n' > "$archivo"
  local fin=$(( $(date +%s) + minutos * 60 )) siguiente estado espera momento
  siguiente="$(date +%s)"
  while [ "$minutos" = 0 ] || [ "$(date +%s)" -lt "$fin" ]; do
    momento="$(date $'+%Y-%m-%d %H:%M:%S\t%u')"
    estado=FALLA
    if curl -fsS --connect-timeout 1 --max-time 5 "$url/salud" 2> /dev/null | grep -q '"estado":"OK"'; then estado=OK; fi
    printf '%s\t%s\t%s\n' "$momento" "$estado" "$intervalo" >> "$archivo"
    siguiente=$(( siguiente + intervalo ))
    espera=$(( siguiente - $(date +%s) ))
    if [ "$espera" -gt 0 ]; then sleep "$espera"; else siguiente="$(date +%s)"; fi
  done
}

# Muestras que debería haber en horario hábil entre dos fechas, ambas incluidas.
esperadas() {
  local dia="$1" hasta="$2" intervalo="$3" total=0
  while [[ ! "$dia" > "$hasta" ]]; do
    if [ "$(date -d "$dia" +%u)" != 7 ]; then total=$(( total + 14 * 3600 / intervalo )); fi
    dia="$(date -d "$dia + 1 day" +%F)"
  done
  echo "$total"
}

resumen() {
  local archivo="${1:-}" ensayo=0
  [ -f "$archivo" ] || uso
  [ "${2:-}" = "--ensayo" ] && ensayo=1
  local datos
  datos="$(tr -d '\r' < "$archivo" | awk -F'\t' -v todo="$ensayo" '
    NR == 1 { next }
    { hora = substr($1, 12, 2) + 0 }
    !todo && ($2 == 7 || hora < 7 || hora >= 21) { next }
    { n++; if (desde == "") desde = $1; hasta = $1; intervalo = $4 }
    $3 == "OK" { ok++; racha = 0; next }
    { if (++racha == 1) cortes++; if (racha > peor) peor = racha }
    END { printf "%d|%d|%d|%d|%s|%s|%d", n, ok, cortes, peor, desde, hasta, intervalo }')"
  local n ok cortes peor desde hasta intervalo
  IFS='|' read -r n ok cortes peor desde hasta intervalo <<< "$datos"
  [ "$n" -gt 0 ] || { echo "No hay muestras en horario hábil."; exit 3; }
  echo "Periodo: $desde a $hasta"
  echo "Muestras: $n, una cada $intervalo s · correctas: $ok · fallidas: $(( n - ok ))"
  echo "Cortes: $cortes · el más largo, unas $(( peor * intervalo )) s"
  echo "Disponibilidad: $(awk -v a="$ok" -v b="$n" 'BEGIN { printf "%.2f", 100 * a / b }') %"
  if [ "$ensayo" = 1 ]; then
    echo "Es un ensayo: no sustituye la medición mensual del RNF-04."
    return 0
  fi
  local dias previstas
  dias=$(( ($(date -d "${hasta%% *} 12:00" +%s) - $(date -d "${desde%% *} 12:00" +%s) + 43200) / 86400 + 1 ))
  previstas="$(esperadas "${desde%% *}" "${hasta%% *}" "$intervalo")"
  echo "Días abarcados: $dias · muestras previstas: $previstas"
  if [ "$dias" -lt 28 ] || [ $(( n * 100 )) -lt $(( previstas * 95 )) ]; then
    echo "RNF-04: SIN VEREDICTO. Se necesitan 28 días y al menos el 95 % de las muestras previstas."
    exit 3
  fi
  if [ $(( ok * 100 )) -ge $(( n * 95 )) ]; then echo "RNF-04: CUMPLE (95 % o más)"; else echo "RNF-04: NO CUMPLE"; exit 1; fi
}

case "${1:-}" in
  medir) shift; medir "$@" ;;
  resumen) shift; resumen "$@" ;;
  *) uso ;;
esac
