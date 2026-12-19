# Herramientas de documentación

No forman parte del producto. Requieren Node.js 18 o superior, Google Chrome y, para los diagramas, Java y PlantUML.

```bash
npm ci
npm run pdf          # .md con encabezado → PDF en la misma carpeta
npm run xlsx         # Registro_de_Calidad.xlsx y Backlog.xlsx
npm run responsivo   # CP-42 en los navegadores instalados; en CI, dos versiones de cada uno
npm run capturas     # capturas del manual
./generar-diagramas.sh   # .puml → SVG y PNG
```

`grabar-recorrido.js` y `grabar-demostracion.js` graban los videos de `06_Video_Demostrativo`; las instrucciones están al inicio del archivo.

`datos-calidad.js` es la fuente única de requisitos, casos de uso, pruebas, defectos y riesgos. Si cambia, regenere los PDF y los libros.

Para los diagramas, descargue `plantuml-mit-*.jar` de [PlantUML](https://github.com/plantuml/plantuml/releases) en `bin/`.
