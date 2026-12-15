#!/usr/bin/env bash
# =====================================================================
#  inicializar-datos.sh — Prepara un directorio de datos LIMPIO para
#  producción, sin los datos ficticios de demostración: solo crea la
#  cuenta de administración. Laboratorios, equipos, tipos de falla y
#  usuarios se capturan después desde «Administración».
#  La contraseña se pide sin eco (o se toma de SIGSOP_ADMIN_CONTRASENA)
#  y solo se guarda su hash PBKDF2; nunca en claro.
#  Uso:  ./scripts/inicializar-datos.sh [DIR_DATOS] [CORREO_ADMIN]
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
DATOS="${1:-datos}"
CORREO="${2:-admin@laboratorios.local}"
VERSION="$(tr -d ' \r\n' < "$RAIZ/VERSION")"
JAR="$RAIZ/sigsop-lab-$VERSION.jar"
[ -f "$JAR" ] || JAR="$RAIZ/dist/sigsop-lab-$VERSION.jar"
[ -f "$JAR" ] || { echo "No se encontró el JAR de la versión $VERSION." >&2; exit 1; }

if [ -f "$DATOS/usuarios.tsv" ]; then
  echo "$DATOS ya contiene datos; no se modifica. Use otro directorio o respalde y elimine el actual." >&2
  exit 1
fi

CONTRASENA="${SIGSOP_ADMIN_CONTRASENA:-}"
if [ -z "$CONTRASENA" ]; then
  read -r -s -p "Contraseña para «admin» (8 a 64 caracteres, letras y números): " CONTRASENA; echo
  read -r -s -p "Repita la contraseña: " CONFIRMACION; echo
  [ "$CONTRASENA" = "$CONFIRMACION" ] || { echo "Las contraseñas no coinciden." >&2; exit 1; }
fi
if [ "${#CONTRASENA}" -lt 8 ] || [ "${#CONTRASENA}" -gt 64 ] || ! [[ "$CONTRASENA" =~ [A-Za-z] ]] || ! [[ "$CONTRASENA" =~ [0-9] ]]; then
  echo "La contraseña debe tener de 8 a 64 caracteres e incluir letras y números." >&2
  exit 1
fi

HASH="$(printf '%s\n' "$CONTRASENA" | java -jar "$JAR" --hash)"
unset CONTRASENA CONFIRMACION
mkdir -p "$DATOS"
printf 'id\tusuario\tnombre\tcorreo\trol\thash_contrasena\tactivo\tintentos_fallidos\tbloqueado_hasta\n' > "$DATOS/usuarios.tsv"
printf '1\tadmin\tAdministración SIGSOP\t%s\tADMINISTRADOR\t%s\t1\t0\t\n' "$CORREO" "$HASH" >> "$DATOS/usuarios.tsv"
echo "Directorio $DATOS inicializado con la cuenta «admin». Como ya existe usuarios.tsv, no se cargará la semilla de demostración."
