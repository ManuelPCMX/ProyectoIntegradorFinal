# Cómo aportar a SIGSOP-Lab

Este proyecto recibe aportaciones de compañeros de Ingeniería de Software. No necesitas permiso previo: se trabaja con *fork* y *pull request* desde tu propia cuenta de GitHub.

## 1. Elige una tarea

| Tarea | Qué harás | Necesitas |
|---|---|---|
| [#35 · COL-01](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/35) | Verificar la interfaz en Firefox | Firefox y Java 17 |
| [#36 · COL-02](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/36) | Participar en la prueba de usabilidad | Un cronómetro y Java 17 |
| [#37 · COL-03](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/37) | Agregar dos pruebas | JDK 17 |
| [#38 · COL-04](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/38) | Agregar un buscador de solicitudes | JDK 17 |
| [#39 · COL-05](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/39) | Revisar la accesibilidad | Navegador con Lighthouse |
| [#40 · COL-06](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/40) | Revisar un componente a fondo | Leer Java |
| [#30 · MEJ-01](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/30) | Distinguir datos dañados de entradas inválidas | JDK 17 |
| [#31 · MEJ-02](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/31) | Cerrar las demás sesiones al cambiar la contraseña | JDK 17 |

Comenta en el issue para apartarlo. También puedes proponer otra mejora con un issue nuevo.

## 2. Haz tu cambio

### Desde el navegador (para documentos)

1. Abre el archivo en GitHub y presiona el lápiz. GitHub crea tu *fork*.
2. Edita, escribe un mensaje de commit y elige **Propose changes**.
3. Presiona **Create pull request**.

### Desde tu equipo (para código)

```bash
# Antes: presiona «Fork» en la página del repositorio
git clone https://github.com/TU_USUARIO/ProyectoIntegradorFinal.git
cd ProyectoIntegradorFinal
git switch -c aporte/37-pruebas-reportes

cd 03_Software
./scripts/ejecutar.sh     # abre http://127.0.0.1:8080; usuarios en 03_Software/README.md
./scripts/probar.sh       # compila y corre las pruebas

git add -A
git commit -m "test: filtros combinados del reporte (#37)"
git push -u origin aporte/37-pruebas-reportes
```

Después abre el pull request hacia `main`. En Windows usa Git Bash para los scripts.

## 3. Registra tu aportación

1. En [COLABORADORES.md](COLABORADORES.md), llena **una** fila libre.
2. Copia [PLANTILLA.md](07_Colaboracion_Tecnica/Aportaciones_Recibidas/PLANTILLA.md) como `colaborador-tu-usuario.md` en la misma carpeta y complétala.

Usa solo tu nombre o tu usuario de GitHub. No pongas matrícula, correo ni teléfono.

## 4. Qué revisará el autor

- El cambio resuelve el issue y explica por qué.
- `./scripts/probar.sh` y `./scripts/verificar-calidad.sh` pasan; el pipeline queda en verde.
- Si cambia el comportamiento, hay una prueba que lo demuestra.
- Los resultados son reales. Un «no cumple» bien documentado es una buena aportación.
- No hay contraseñas, tokens ni datos personales.

Un comentario genérico, una felicitación o un cambio de formato no cuentan como aportación técnica.

La primera vez, GitHub puede pedir que el autor apruebe la ejecución del pipeline. Es normal.

## 5. Estilo

- Código y documentos en español; nombres que expliquen la intención.
- Solo el JDK en `03_Software/src`: no se aceptan bibliotecas externas sin acordarlo en un issue.
- Commits cortos: `feat:`, `fix:`, `test:`, `docs:` o `refactor:`, con el número de issue.
- Los PDF se generan desde el `.md` de la misma carpeta. Edita el `.md`; el autor regenera el PDF.
- Si usaste inteligencia artificial, indícalo en el pull request y verifica el resultado.
