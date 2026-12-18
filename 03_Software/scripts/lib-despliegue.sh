#!/usr/bin/env bash
# =====================================================================
#  lib-despliegue.sh — Funciones comunes de desplegar.sh, revertir.sh y
#  detener.sh (se cargan con «source»; no se ejecuta sola).
#
#  Estructura del destino (SIGSOP_DESTINO, por omisión ./despliegue):
#    versiones/<v>/          paquete descomprimido de cada versión instalada
#    compartido/config/      sigsop.properties (se conserva entre versiones)
#    compartido/datos/       base de datos (se conserva entre versiones)
#    compartido/respaldos/   respaldo automático antes de cada cambio
#    compartido/registros/   salida del servidor (sigsop.log)
#    VERSION_ACTUAL          versión en servicio
#    historial.tsv           bitácora de despliegues y reversiones
#    sigsop.pid              proceso en ejecución
# =====================================================================

SCRIPTS="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DESTINO="${SIGSOP_DESTINO:-despliegue}"
PUERTO="${SIGSOP_SERVIDOR_PUERTO:-8080}"
ESPERA_SALUD="${SIGSOP_ESPERA_SALUD:-60}"

url_base() { echo "http://127.0.0.1:${PUERTO}"; }

error() { echo "ERROR: $*" >&2; exit 1; }

preparar_destino() {
  mkdir -p "$DESTINO"/versiones "$DESTINO"/compartido/{config,datos,respaldos,registros}
  DESTINO="$(cd "$DESTINO" && pwd)"
  [ -f "$DESTINO/historial.tsv" ] || printf 'fecha\taccion\tversion\tdesde\tresultado\n' > "$DESTINO/historial.tsv"
}

registrar() {
  printf '%s\t%s\t%s\t%s\t%s\n' "$(date '+%Y-%m-%d %H:%M:%S')" "$1" "$2" "${3:--}" "$4" >> "$DESTINO/historial.tsv"
  echo "Historial: $1 $2 (desde ${3:--}) → $4"
}

version_actual() { if [ -f "$DESTINO/VERSION_ACTUAL" ]; then tr -d ' \r\n' < "$DESTINO/VERSION_ACTUAL"; fi; }

detener() {
  [ -f "$DESTINO/sigsop.pid" ] || return 0
  local pid
  pid="$(cat "$DESTINO/sigsop.pid")"
  if kill -0 "$pid" 2> /dev/null; then
    echo "Deteniendo la instancia en ejecución (PID $pid)..."
    kill "$pid" 2> /dev/null || true
    for _ in $(seq 1 20); do kill -0 "$pid" 2> /dev/null || break; sleep 1; done
    kill -9 "$pid" 2> /dev/null || true
  fi
  rm -f "$DESTINO/sigsop.pid"
}

asegurar_puerto_libre() {
  if curl -fsS --max-time 2 "$(url_base)/salud" > /dev/null 2>&1; then
    error "el puerto $PUERTO está ocupado por otro proceso que no administra este despliegue"
  fi
}

respaldar_datos() {
  if [ -f "$DESTINO/compartido/datos/sigsop.mv.db" ] || [ -f "$DESTINO/compartido/datos/usuarios.tsv" ]; then
    echo "Respaldando los datos antes del cambio..."
    (cd "$DESTINO/compartido" && "$SCRIPTS/respaldar.sh" datos respaldos --forzar | tail -n 2)
  fi
}

# Las versiones 1.0.x guardan los datos en archivos TSV; desde la 1.1.0, en una base de datos.
usa_tsv() { [ "$(printf '%s\n1.1.0\n' "${1%%-*}" | sort -V | head -n 1)" != "1.1.0" ]; }

# Antes de iniciar una versión 1.0.x copia la base a TSV con el JAR de la versión que la
# creó. La base se aparta: si después se vuelve a la 1.1.0, los TSV se copian de nuevo.
#   $1 versión que se va a iniciar · $2 versión en servicio · $3 «sin-exportar» si la
#   versión en servicio no llegó a funcionar (los TSV originales siguen intactos)
adaptar_datos() {
  local datos="$DESTINO/compartido/datos"
  if ! usa_tsv "$1" || [ ! -f "$datos/sigsop.mv.db" ]; then return 0; fi
  if [ "${3:-}" != "sin-exportar" ]; then
    echo "Copiando la base de datos a archivos TSV para la versión $1..."
    (cd "$DESTINO/compartido" && java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
        -jar "$DESTINO/versiones/$2/sigsop-lab-$2.jar" --config=config/sigsop.properties --exportar-tsv=datos) || return 1
  fi
  local apartada
  apartada="respaldos/sigsop-$(date +%Y%m%d-%H%M%S).mv.db"
  mv "$datos/sigsop.mv.db" "$DESTINO/compartido/$apartada"
  echo "La base de datos se conserva en compartido/$apartada"
}

iniciar() {
  local version="$1"
  local carpeta="$DESTINO/versiones/$version"
  local jar="$carpeta/sigsop-lab-$version.jar"
  [ -f "$jar" ] || { echo "La versión $version no está instalada en $DESTINO/versiones" >&2; return 1; }
  local config="$DESTINO/compartido/config/sigsop.properties"
  if [ ! -f "$config" ]; then
    cp "$carpeta/config/sigsop.properties.ejemplo" "$config"
    echo "Se creó $config a partir del ejemplo de la versión $version."
  fi
  (
    cd "$DESTINO/compartido"
    # Las versiones 1.0.x llaman «archivo» a la persistencia en disco.
    if usa_tsv "$version" && ! grep -q '^persistencia.tipo=memoria' "$config"; then export SIGSOP_PERSISTENCIA_TIPO=archivo; fi
    echo "---- $(date '+%Y-%m-%d %H:%M:%S') inicio de la versión $version ----" >> registros/sigsop.log
    SIGSOP_SERVIDOR_PUERTO="$PUERTO" nohup java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar "$jar" --config=config/sigsop.properties >> registros/sigsop.log 2>&1 &
    echo $! > "$DESTINO/sigsop.pid"
  )
  echo "Versión $version iniciada (PID $(cat "$DESTINO/sigsop.pid")) en $(url_base)"
}

verificar() { "$SCRIPTS/verificar-salud.sh" "$(url_base)" "$1" "$ESPERA_SALUD"; }

mostrar_registro() {
  echo "---- Últimas líneas de compartido/registros/sigsop.log ----" >&2
  tail -n 25 "$DESTINO/compartido/registros/sigsop.log" >&2 2> /dev/null || true
}
