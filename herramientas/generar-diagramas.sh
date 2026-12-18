#!/usr/bin/env bash
# Genera SVG y PNG de todos los .puml. Requiere herramientas/bin/plantuml-mit-*.jar
# (https://github.com/plantuml/plantuml/releases). Uso: ./herramientas/generar-diagramas.sh
set -euo pipefail
cd "$(dirname "$0")/.."
JAR="$(ls herramientas/bin/plantuml-mit-*.jar | head -n 1)"
for d in 01_Documentacion_Tecnica/04_Diseno_de_Software/{Diagramas_UML,Diagramas_UML/casos_de_uso,Arquitectura,Modelos_de_Datos,Prototipos} 02_Gestion_CI_CD; do
  ls "$d"/*.puml > /dev/null 2>&1 || continue
  java -jar "$JAR" -charset UTF-8 -tsvg "$d"/*.puml
  java -jar "$JAR" -charset UTF-8 -tpng "$d"/*.puml
done
