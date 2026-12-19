#!/usr/bin/env bash
# =====================================================================
#  lib-ensayo.sh — Funciones comunes de ensayo-continuidad.sh (CP-70) y
#  simular-mes.sh (CP-49). Se carga con «source» después de definir URL y
#  BITACORA; no se ejecuta sola.
# =====================================================================

GALLETAS="$(mktemp)"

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
