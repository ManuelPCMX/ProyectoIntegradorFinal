# Motor de base de datos: H2 2.4.240

Única biblioteca de terceros de SIGSOP-Lab. Es una base de datos relacional que funciona
dentro de la aplicación: no hay que instalar ni administrar un servidor.

| Dato | Valor |
|---|---|
| Archivo | `h2-2.4.240.jar`, sin modificaciones |
| Origen | <https://repo1.maven.org/maven2/com/h2database/h2/2.4.240/> |
| Proyecto | <https://h2database.com> |
| Licencia | MPL 2.0 o EPL 1.0: <https://h2database.com/html/license.html> |
| SHA-256 | En `SHA256SUMS.txt`; se comprueba en cada construcción y en el control de calidad |

El paquete que se distribuye incluye las clases de H2 dentro de `sigsop-lab-<versión>.jar`.
El código fuente de H2 está disponible en <https://github.com/h2database/h2database>.

**No use la 2.5.252.** Después de un minuto encendida, pierde las transacciones confirmadas si el
proceso termina de golpe ([#68](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/68)).
Antes de cambiar de versión ejecute `scripts/ensayo-continuidad.sh`, que detecta ese error.
