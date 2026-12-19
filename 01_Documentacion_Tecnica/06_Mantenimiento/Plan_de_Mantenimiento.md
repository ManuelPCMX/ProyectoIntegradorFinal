---
titulo: Mantenimiento y operación
---

## 1. Instalación y despliegue

### Requisitos

- Java 17 o superior.
- Windows, Linux o macOS. Para los scripts `.sh` en Windows, Git Bash.
- Puerto 8080 libre, u otro configurado.

### Instalación rápida

1. Descargue `sigsop-lab-1.1.1.zip` y `SHA256SUMS.txt` de [Releases](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.1.1).
2. Verifique el paquete: `sha256sum -c SHA256SUMS.txt --ignore-missing`.
3. Descomprima y ejecute `./scripts/ejecutar.sh` o, en PowerShell, `powershell -ExecutionPolicy Bypass -File scripts\ejecutar.ps1`.
4. Abra `http://127.0.0.1:8080`.

### Actualizar desde la 1.1.0

Hágalo cuanto antes: la 1.1.0 puede perder datos si el proceso termina de golpe (DEF-08). Detenga la aplicación y use la misma carpeta `datos`; la base se abre sin conversión.

### Actualizar desde una versión 1.0.x

No requiere pasos manuales. Copie su carpeta `datos` junto a la versión nueva e iníciela: los archivos TSV se copian a la base `datos/sigsop.mv.db` y quedan sin cambios.

### Uso real

1. Cree una base de datos limpia: `./scripts/inicializar-datos.sh datos`. El script pide la contraseña del administrador.
2. Publique la aplicación detrás de un proxy con HTTPS y active `seguridad.cookieSegura=true`.
3. Capture laboratorios, equipos, tipos de falla y usuarios.

> No use en una institución las cuentas de demostración: sus contraseñas son públicas.

El procedimiento con versiones está en el Plan de despliegue.

## 2. Reversión

Requiere el repositorio, porque `revertir.sh` no viene en el ZIP. Desde `03_Software`, `./scripts/revertir.sh` vuelve a la última versión anterior que se desplegó con éxito; `./scripts/revertir.sh 0.9.0` elige una. Los datos se conservan: si la versión elegida es 1.0.x, el script copia la base a archivos TSV. Se probó el 18/12/2026 de la 1.1.0 a la 1.0.1 ([ejecución 50358144081](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50358144081)). El Plan de rollback tiene los detalles.

## 3. Respaldo y recuperación

| Tarea | Linux o Git Bash | PowerShell |
|---|---|---|
| Respaldar | `./scripts/respaldar.sh datos respaldos` | `scripts\respaldar.ps1` |
| Restaurar | `./scripts/restaurar.sh respaldos/ARCHIVO.tar.gz datos` | `scripts\restaurar.ps1 -Archivo respaldos\ARCHIVO.tar.gz` |

- **Detenga la aplicación antes de respaldar o restaurar.** Los scripts se niegan si está en ejecución, porque la base está en uso.
- Se aceptan respaldos de la 1.1.0 y de las 1.0.x; los de las 1.0.x se copian a la base al iniciar.
- Se probó el 17/12/2026 con la 1.0.1 ([registro](../../02_Gestion_CI_CD/Evidencias_de_Ejecucion/respaldo-y-restauracion-local.txt)) y el 18/12/2026 con la base de datos ([registro](../../02_Gestion_CI_CD/Evidencias_de_Ejecucion/migracion-v1.1.0-local.txt)).
- El respaldo se verifica al crearse y se registra su SHA-256. Se conservan los 10 más recientes.
- Los datos actuales no se borran: quedan en `datos.antes-de-restaurar-<fecha>`.

**Frecuencia sugerida:** diaria al cierre y antes de cada actualización, con una copia fuera del servidor. Conviene ensayar una restauración cada mes.

## 4. Aceptación

Es una aceptación técnica hecha por el autor con pruebas automatizadas. **No hay aceptación de un cliente ni de usuarios reales.**

{{aceptacion}}

## 5. Registro de liberación

| Dato | Valor |
|---|---|
| Versión | 1.1.1, etiqueta `v1.1.1`, commit `77359f5` |
| Publicación | 18/12/2026, 23:15 hora del centro de México |
| Pipeline | [Ejecución 50447279868](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/50447279868), 8 trabajos correctos |
| Pruebas | 53 de 53 automatizadas |
| Versión anterior | 1.1.0; para revertir use la 1.0.1 |

El registro completo, con las sumas SHA-256, está en `02_Gestion_CI_CD/Registro_de_Liberacion.pdf`.

## 6. Limitaciones y defectos conocidos

| ID | Limitación | Efecto | Alternativa |
|---|---|---|---|
| L-01 | No se envían correos | El aviso solo se ve en la aplicación | Revisar `correos-salientes.txt` |
| L-02 | Una sola instancia; la base H2 admite un programa a la vez | No hay alta disponibilidad y hay que detener el sistema para respaldar | Respaldar fuera de horario; a futuro, un servidor de base de datos |
| L-03 | Sin HTTPS propio | Riesgo si se expone directamente | Proxy con TLS |
| L-04 | Accesos simultáneos lentos | Hasta 21.0 s con 50 entradas a la vez | Solo afecta al inicio de sesión |
| L-05 | Otro motor de base de datos sin probar | Cambiar de H2 puede exigir ajustes en `esquema.sql` | Correr las pruebas con el motor nuevo antes de usarlo |
| L-06 | La disponibilidad mensual se comprobó con una simulación | El valor real depende de la red, la electricidad y el equipo de la institución | Ejecutar `medir-disponibilidad.sh` en el servidor desde el primer día |

### Defectos corregidos

{{defectos}}

## 7. Plan de mantenimiento

| Tipo | Actividad | Frecuencia | Responsable |
|---|---|---|---|
| Correctivo | Registrar el defecto como issue, reproducirlo con una prueba, corregir y liberar un parche | Cuando ocurra | Mantenedor |
| Preventivo | Revisar `sigsop.log`, espacio en disco y respaldos | Semanal | Responsable de TI |
| Preventivo | Ensayar una restauración | Mensual | Responsable de TI |
| Preventivo | Calcular la disponibilidad del mes con `medir-disponibilidad.sh` | Mensual | Responsable de TI |
| Adaptativo | Actualizar Java, H2 (solo si pasa CP-70), navegadores de CP-42 y acciones del pipeline | Trimestral | Mantenedor |
| Perfectivo | Priorizar mejoras del backlog | Por versión | Mantenedor y coordinación |

### Atención sugerida por severidad

| Severidad | Ejemplo | Primera respuesta | Corrección |
|---|---|---|---|
| Crítica | No se puede entrar o se pierden datos | El mismo día | Revertir y corregir en 1 día |
| Alta | Falla una función principal | 1 día hábil | 3 días hábiles |
| Media | Hay una alternativa | 3 días hábiles | Siguiente versión |
| Baja | Detalle visual | 5 días hábiles | Cuando convenga |

Son metas propuestas; aún no hay un servicio en operación que las haya medido.

### Diagnóstico

| Síntoma | Revisar |
|---|---|
| La página no abre | `./scripts/verificar-salud.sh` y que el puerto esté libre |
| «Código de incidente» en pantalla | Buscar ese código en el registro de la aplicación |
| «No se pudo abrir la base de datos» | Que no haya otra copia de SIGSOP-Lab o una consulta abierta con los mismos datos |
| «No se pudo migrar la fila…» | Corregir el dato en el archivo TSV que indica el mensaje; no se copió nada |
| Una cuenta está bloqueada | Esperar 15 minutos o restablecer la contraseña |

## 8. Evolución futura

| Versión | Propuesta | Motivo |
|---|---|---|
| 1.2 | Buscar solicitudes y mejorar la accesibilidad | Uso diario |
| 1.3 | Envío por SMTP con reintentos | Completar RF-05 |
| 2.0 | Servidor de base de datos, por ejemplo PostgreSQL, y cuentas institucionales | Más datos y varias instancias |

{{pendientes}}
