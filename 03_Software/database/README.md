# Base de datos de SIGSOP-Lab

SIGSOP-Lab persiste sus datos en **tablas de texto tabulares** (TSV, UTF-8) dentro del
directorio de datos configurado (`datos.directorio`, por omisión `datos/`).

- `semilla/`: datos **ficticios** de prueba que se cargan la primera vez que se ejecuta
  la aplicación. Para empezar sin ellos use `scripts/inicializar-datos.sh`.
- El modelo lógico/físico y el diccionario de datos se documentan en
  `01_Documentacion_Tecnica/04_Diseno_de_Software/Modelos_de_Datos/`.
