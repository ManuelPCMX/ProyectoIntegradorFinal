# Compatibilidad de navegadores (CP-42, RNF-05)

**Resultado: cumple.** El RNF-05 pide las dos versiones más recientes de Chrome, Firefox y Edge. Se probaron el 18/12/2026 en GitHub Actions ([ejecución 50446663431](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50446663431)), con el código de la 1.1.1.

| Navegador | Versión actual | Versión anterior | Comprobaciones |
|---|---|---|---|
| Chrome | [159.0.8154.112](v1.1.1/chrome-159/resultado.txt) | [158.0.8127.107](v1.1.1/chrome-158/resultado.txt) | 20 de 20 |
| Edge | [159.0.4402.72](v1.1.1/edge-159/resultado.txt) | [158.0.4370.61](v1.1.1/edge-158/resultado.txt) | 20 de 20 |
| Firefox | [162.0](v1.1.1/firefox-162/resultado.txt) | [161.0](v1.1.1/firefox-161/resultado.txt) | 20 de 20 |

En cada versión, a 360 y a 1366 px, se comprueba que:

- el inicio de sesión, el registro, la lista y el detalle no tienen desplazamiento horizontal;
- se puede registrar una solicitud y aparece en la lista.

Los navegadores se descargan de los sitios oficiales de Google, Microsoft y Mozilla. Son las versiones de Linux. Firefox no permite emular un teléfono, así que a 360 px solo se ajusta el ancho de la ventana. Las capturas están en cada carpeta de [v1.1.1](v1.1.1/).

Los archivos sueltos de esta carpeta y los de [firefox](firefox/README.md) son mediciones anteriores, de las versiones 1.0.0 y 1.0.1.
