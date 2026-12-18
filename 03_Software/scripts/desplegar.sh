#!/usr/bin/env bash
# =====================================================================
#  desplegar.sh — Despliega un paquete liberado sigsop-lab-<v>.zip.
#   1. Verifica la integridad con SHA256SUMS.txt (si está junto al ZIP).
#   2. Instala la versión en versiones/<v> (no toca las anteriores).
#   3. Detiene la versión en servicio y respalda los datos compartidos.
#   4. Inicia la nueva versión y comprueba /salud con la versión esperada
#      (y la prueba de humo con --humo).
#   5. Si la verificación falla, vuelve AUTOMÁTICAMENTE a la versión
#      anterior y termina con error.
#  Uso:  ./scripts/desplegar.sh RUTA/sigsop-lab-X.Y.Z.zip
#            [--destino DIR] [--puerto N] [--humo]
# =====================================================================
set -euo pipefail
source "$(dirname "$0")/lib-despliegue.sh"

ZIP=""; HUMO=0
while [ $# -gt 0 ]; do
  case "$1" in
    --destino) DESTINO="$2"; shift 2 ;;
    --puerto) PUERTO="$2"; shift 2 ;;
    --humo) HUMO=1; shift ;;
    *) ZIP="$1"; shift ;;
  esac
done
[ -f "$ZIP" ] || error "indique el paquete sigsop-lab-X.Y.Z.zip a desplegar"
NOMBRE="$(basename "$ZIP" .zip)"
VERSION="${NOMBRE#sigsop-lab-}"
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.]+)?$ ]] || error "nombre de paquete no reconocido: $(basename "$ZIP")"

echo "== Despliegue de SIGSOP-Lab $VERSION =="
DIR_ZIP="$(cd "$(dirname "$ZIP")" && pwd)"
if [ -f "$DIR_ZIP/SHA256SUMS.txt" ]; then
  (cd "$DIR_ZIP" && grep -E "[ *]${NOMBRE}\.zip\$" SHA256SUMS.txt | sha256sum -c -) || error "la suma SHA-256 del paquete no coincide"
else
  echo "Aviso: no hay SHA256SUMS.txt junto al paquete; no se verificó su integridad."
fi

preparar_destino
ANTERIOR="$(version_actual)"
echo "Destino: $DESTINO · versión en servicio: ${ANTERIOR:-ninguna}"

if [ ! -d "$DESTINO/versiones/$VERSION" ]; then
  EXTRAER="$(mktemp -d "$DESTINO/versiones/.extraer-XXXXXX")"
  (cd "$EXTRAER" && jar xf "$DIR_ZIP/$NOMBRE.zip")
  mv "$EXTRAER/$NOMBRE" "$DESTINO/versiones/$VERSION"
  rm -rf "$EXTRAER"
  echo "Versión $VERSION instalada en versiones/$VERSION"
else
  echo "La versión $VERSION ya estaba instalada; se reutiliza."
fi

detener
asegurar_puerto_libre
respaldar_datos
adaptar_datos "$VERSION" "$ANTERIOR" || { iniciar "$ANTERIOR"; error "no se pudieron adaptar los datos; sigue en servicio la versión $ANTERIOR"; }
iniciar "$VERSION" || error "no se pudo iniciar la versión $VERSION"

if verificar "$VERSION" && { [ "$HUMO" = 0 ] || "$SCRIPTS/prueba-humo.sh" "$(url_base)"; }; then
  echo "$VERSION" > "$DESTINO/VERSION_ACTUAL"
  registrar DESPLIEGUE "$VERSION" "$ANTERIOR" EXITOSO
  echo "Despliegue exitoso: SIGSOP-Lab $VERSION en $(url_base)"
  exit 0
fi

mostrar_registro
registrar DESPLIEGUE "$VERSION" "$ANTERIOR" FALLIDO
detener
if [ -n "$ANTERIOR" ] && [ "$ANTERIOR" != "$VERSION" ]; then
  echo "Reversión automática a la versión $ANTERIOR..."
  if adaptar_datos "$ANTERIOR" "$VERSION" sin-exportar && iniciar "$ANTERIOR" && verificar "$ANTERIOR"; then
    registrar REVERSION_AUTOMATICA "$ANTERIOR" "$VERSION" EXITOSO
  else
    registrar REVERSION_AUTOMATICA "$ANTERIOR" "$VERSION" FALLIDO
  fi
fi
error "el despliegue de $VERSION no superó la verificación"
