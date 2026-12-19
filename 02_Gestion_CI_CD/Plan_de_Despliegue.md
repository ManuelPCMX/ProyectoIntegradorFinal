---
titulo: Plan de despliegue
indice: secciones
---

## 1. Objetivo y alcance

Instalar o actualizar SIGSOP-Lab en un servidor sin perder datos y con posibilidad de volver a la versión anterior. Vale para el entorno «pruebas» y para un servidor de laboratorio.

## 2. Requisitos previos

| Requisito | Cómo comprobarlo |
|---|---|
| Java 17 o superior, con JDK para usar `jar` | `java -version` y `jar --version` |
| Bash, `curl`, `tar` y `sha256sum` | Incluidos en Linux y en Git Bash |
| Puerto libre | 8080 por omisión |
| Espacio en disco | Al menos 500 MB para versiones y respaldos |
| Scripts de despliegue | Copia del repositorio. `desplegar.sh`, `revertir.sh` y `detener.sh` están en `03_Software/scripts` y **no vienen en el ZIP** |
| Pipeline correcto | Todos los trabajos de la etiqueta en verde |

## 3. Responsables

En este proyecto el autor cubre todos los papeles. En una institución se recomienda separarlos.

| Papel | Tarea |
|---|---|
| Mantenedor | Publica la versión y sus notas |
| Responsable de TI | Ejecuta el despliegue y verifica la salud |
| Coordinación | Elige el horario y confirma que el servicio funciona |

## 4. Estructura en el servidor

```text
despliegue/
├── versiones/0.9.0/  versiones/1.0.0/   una carpeta por versión
├── compartido/datos/                     datos, comunes a todas las versiones
├── compartido/registros/sigsop.log       registro de la aplicación
├── VERSION_ACTUAL                        versión en servicio
└── historial.tsv                         despliegues y reversiones
```

## 5. Procedimiento

1. Avise de la interrupción. Dura unos segundos; conviene hacerlo fuera del horario de atención.
2. Descargue el ZIP y `SHA256SUMS.txt` de la release en la misma carpeta.
3. Desde el repositorio, ejecute:

```bash
git clone https://github.com/ManuelPCMX/ProyectoIntegradorFinal.git   # solo la primera vez
cd ProyectoIntegradorFinal/03_Software
./scripts/desplegar.sh ruta/sigsop-lab-1.1.1.zip --destino /opt/sigsop --humo
```

Para probar el sistema en un solo equipo no hace falta este procedimiento: basta descomprimir el ZIP y usar `ejecutar.sh` o `ejecutar.ps1`.

El script hace lo siguiente:

1. Comprueba la suma SHA-256.
2. Instala la versión en su carpeta, sin tocar las anteriores.
3. Detiene la versión en servicio y respalda los datos.
4. Si se instala una versión 1.0.x sobre una 1.1.x, copia la base a archivos TSV.
5. Inicia la nueva versión y espera que `/salud` informe su número.
6. Corre la prueba de humo.
7. Anota el resultado en `historial.tsv`.

Al pasar de la 1.0.x a una 1.1.x, la aplicación copia los datos TSV a la base en su primer inicio. No hay que hacer nada más.

> La prueba de humo usa las cuentas de demostración. En un servidor con datos reales, despliegue **sin** `--humo` y haga la verificación manual.

## 6. Verificación

| Comprobación | Resultado esperado |
|---|---|
| `./scripts/verificar-salud.sh http://127.0.0.1:8080 1.1.1` | `Salud OK · versión 1.1.1` |
| Pie de página | «SIGSOP-Lab v1.1.1» |
| Iniciar sesión y abrir una solicitud existente | Los datos anteriores siguen ahí |
| `historial.tsv` | `DESPLIEGUE`, `EXITOSO` |

### Medir la disponibilidad (RNF-04)

Desde el primer día de uso, deje el medidor en otro equipo de la red. Consulta `/salud` cada minuto:

```bash
nohup ./scripts/medir-disponibilidad.sh medir http://SERVIDOR:8080 disponibilidad.tsv 0 60 &
./scripts/medir-disponibilidad.sh resumen disponibilidad.tsv   # al terminar el mes
```

## 7. Si algo falla

Si la salud o la prueba de humo fallan, `desplegar.sh` regresa solo a la versión anterior y termina con error. Si el problema aparece después, siga el Plan de rollback.

## 8. Resultado real

La versión 1.0.0 se desplegó en «pruebas» el 16/12/2026 desde el paquete publicado, con salud y prueba de humo correctas ([ejecución 49827124020](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827124020)). La 1.0.1 se desplegó igual el 17/12/2026 ([ejecución 50124158939](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50124158939)). La 1.1.0 se desplegó igual el 18/12/2026 ([ejecución 50357328439](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50357328439)). La 1.1.1 se desplegó igual ese mismo día ([ejecución 50447279868](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447279868)). No se ha desplegado en un servidor permanente.
