# Resultados de la prueba de usabilidad (CP-48, RNF-02)

**Fecha:** 17/12/2026, de 19:13 a 19:35. **Versión:** 1.0.1, en una laptop con Chrome.

**Criterio:** de 5 personas, al menos 4 registran una solicitud completa en menos de 2 minutos y sin ayuda.

**Resultado: cumple, con 4 de 5.**

| Participante | Tiempo | Ayuda | Falla registrada | ¿Cumple? | Ficha |
|---|---|---|---|---|---|
| P1 | 1:52 | No | Lab 1 · L1-PC01 · Sin conexión a red | Sí | [P1](P1.md) |
| P2 | 1:49 | No | Lab 2 · L2-PROY · Software faltante o con errores | Sí | [P2](P2.md) |
| P3 | 1:04 | No | Redes · LR-SW01 · Periférico dañado | Sí | [P3](P3.md) |
| P4 | 1:18 | No | Lab 1 · L1-PC02 · No enciende | Sí | [P4](P4.md) |
| P5 | 2:34 | Sí | Redes · LR-PC05 · Proyector o audio | No | [P5](P5.md) |

## Cómo se midió el tiempo

El tiempo va desde que se inició la aplicación hasta que se guardó la solicitud. El inicio es la hora en que se crearon los datos de demostración (`equipos.tsv`) y el final es `fecha_registro` de la solicitud. Los archivos están en [datos/](datos/).

Incluye unos segundos de arranque y el inicio de sesión, así que es un poco mayor que el tiempo real de la persona. Se usó porque el cronómetro empezó a contar desde el comando de PowerShell y uno de sus valores no coincidía con los archivos.

## Diferencias con el guion

- Cada participante recibió una falla distinta, para que no se repitiera la misma. Por eso no todos registraron el proyector del Laboratorio 1.
- Los participantes no se identifican. Fueron personas que no habían usado el sistema, de acuerdo con el autor.

## Hallazgos

- P5 no encontró dónde reportar la falla y buscaba «sin conexión a internet», pero la opción se llama «Sin conexión a red». Se propone en [#57](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/57).
- Las sugerencias fueron botones más visibles, letra más grande, más colores y un espacio para notas.
- El aviso de duplicado no apareció, porque los datos se reiniciaron entre participantes.
