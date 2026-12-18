# Guion de la prueba de usabilidad (CP-48, RNF-02)

**Criterio:** de 5 personas, al menos 4 registran una solicitud completa en menos de 2 minutos y sin ayuda.

**Situación:** se realizó el 17/12/2026 y cumplió con 4 de 5. Ver [RESULTADOS.md](RESULTADOS.md).

## Preparación

1. Ejecute la aplicación con los datos de demostración: `./scripts/ejecutar.sh` en `03_Software`.
2. Abra `http://127.0.0.1:8080` en una ventana nueva. No muestre el manual ni haga una demostración.
3. Tenga listo un cronómetro.

## Instrucciones para el participante

Lea solo este texto:

> «El proyector del Laboratorio 1 no muestra imagen y hay una clase en curso. Entra con el usuario `alumno1` y la contraseña `Usuario2026`, y reporta la falla. Avísame cuando tengas el folio.»

## Medición

- El tiempo empieza cuando aparece la pantalla de inicio de sesión y termina cuando se ve el folio.
- Si la persona pregunta cómo hacerlo, cuenta como «con ayuda».
- Si el sistema avisa de un posible duplicado, deje que decida. Cualquiera de las dos opciones cuenta como terminada; anótelo.
- Reinicie los datos entre participantes: detenga la aplicación, borre la carpeta `datos` de la prueba y vuelva a ejecutarla.

## Registro

Cada participante copia [PLANTILLA.md](PLANTILLA.md) como `P1.md`, `P2.md`, etc. No se escriben nombres, matrículas ni correos.

Hay un ejemplo con datos simulados en [Validación de requisitos](../../../01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Validacion_de_Requisitos.md#ensayo-simulado-de-usabilidad), sección 4.
