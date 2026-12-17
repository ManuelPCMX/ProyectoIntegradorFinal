---
titulo: Mantenimiento y operación
---

## 1. Instalación y despliegue

### Requisitos

- Java 17 o superior.
- Windows, Linux o macOS. Para los scripts `.sh` en Windows, Git Bash.
- Puerto 8080 libre, u otro configurado.

### Instalación rápida

1. Descargue `sigsop-lab-1.0.0.zip` y `SHA256SUMS.txt` de [Releases](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.0.0).
2. Verifique el paquete: `sha256sum -c SHA256SUMS.txt --ignore-missing`.
3. Descomprima y ejecute `./scripts/ejecutar.sh` o, en PowerShell, `powershell -ExecutionPolicy Bypass -File scripts\ejecutar.ps1`.
4. Abra `http://127.0.0.1:8080`.

### Uso real

1. Cree una carpeta de datos limpia: `./scripts/inicializar-datos.sh datos`. El script pide la contraseña del administrador.
2. Publique la aplicación detrás de un proxy con HTTPS y active `seguridad.cookieSegura=true`.
3. Capture laboratorios, equipos, tipos de falla y usuarios.

> No use en una institución las cuentas de demostración: sus contraseñas son públicas.

El procedimiento con versiones está en el Plan de despliegue.

## 2. Reversión

Requiere el repositorio, porque `revertir.sh` no viene en el ZIP. Desde `03_Software`, `./scripts/revertir.sh` vuelve a la última versión anterior que se desplegó con éxito; `./scripts/revertir.sh 0.9.0` elige una. Los datos se conservan porque el formato es el mismo. Se probó el 16/12/2026 ([ejecución 49827672476](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827672476)). El Plan de rollback tiene los detalles.

## 3. Respaldo y recuperación

| Tarea | Linux o Git Bash | PowerShell |
|---|---|---|
| Respaldar | `./scripts/respaldar.sh datos respaldos` | `scripts\respaldar.ps1` |
| Restaurar | `./scripts/restaurar.sh respaldos/ARCHIVO.tar.gz datos` | `scripts\restaurar.ps1 -Archivo respaldos\ARCHIVO.tar.gz` |

- Se probó el 17/12/2026: se dañaron los datos a propósito y la restauración los dejó idénticos ([registro](../../02_Gestion_CI_CD/Evidencias_de_Ejecucion/respaldo-y-restauracion-local.txt)).
- El respaldo se verifica al crearse y se registra su SHA-256. Se conservan los 10 más recientes.
- Antes de restaurar hay que detener la aplicación; el script se niega si está en ejecución.
- Los datos actuales no se borran: quedan en `datos.antes-de-restaurar-<fecha>`.

**Frecuencia sugerida:** diaria al cierre y antes de cada actualización, con una copia fuera del servidor. Conviene ensayar una restauración cada mes.

## 4. Aceptación

Es una aceptación técnica hecha por el autor con pruebas automatizadas. **No hay aceptación de un cliente ni de usuarios reales.**

{{aceptacion}}

## 5. Registro de liberación

| Dato | Valor |
|---|---|
| Versión | 1.0.0, etiqueta `v1.0.0`, commit `20adecb` |
| Publicación | 16/12/2026, 15:03 UTC |
| Pipeline | [Ejecución 49827124020](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49827124020), 8 trabajos correctos |
| Pruebas | 43 de 43 automatizadas |
| Versión anterior | 0.9.0 |

El registro completo, con las sumas SHA-256, está en `02_Gestion_CI_CD/Registro_de_Liberacion.pdf`.

## 6. Limitaciones y defectos conocidos

| ID | Limitación | Efecto | Alternativa |
|---|---|---|---|
| MEJ-01 ([#30](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/30)) | Un dato dañado en los TSV se muestra como error 400 | Confunde el diagnóstico | No editar los TSV a mano; restaurar un respaldo |
| MEJ-02 ([#31](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/31)) | Cambiar la contraseña no cierra las demás sesiones | Una sesión ajena dura hasta 30 minutos sin actividad | Reiniciar la aplicación cierra todas |
| L-01 | No se envían correos | El aviso solo se ve en la aplicación | Revisar `correos-salientes.txt` |
| L-02 | Una sola instancia | No hay alta disponibilidad | Respaldos y reversión |
| L-03 | Sin HTTPS propio | Riesgo si se expone directamente | Proxy con TLS |
| L-04 | Accesos simultáneos lentos | Hasta 15.8 s con 50 entradas a la vez | Solo afecta al inicio de sesión |
| L-05 | No hay transacción entre tablas | Un corte de energía puede dejar una operación a medias | Restaurar el respaldo |
| L-06 | Usabilidad, disponibilidad y versiones anteriores de los navegadores sin verificar | RNF-02, RNF-04 y RNF-05 incompletos | Issue #36 |

### Defectos corregidos

{{defectos}}

## 7. Plan de mantenimiento

| Tipo | Actividad | Frecuencia | Responsable |
|---|---|---|---|
| Correctivo | Registrar el defecto como issue, reproducirlo con una prueba, corregir y liberar un parche | Cuando ocurra | Mantenedor |
| Preventivo | Revisar `sigsop.log`, espacio en disco y respaldos | Semanal | Responsable de TI |
| Preventivo | Ensayar una restauración | Mensual | Responsable de TI |
| Adaptativo | Actualizar Java y las acciones del pipeline | Trimestral | Mantenedor |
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
| No inicia después de editar datos | Restaurar el último respaldo |
| Una cuenta está bloqueada | Esperar 15 minutos o restablecer la contraseña |

## 8. Evolución futura

| Versión | Propuesta | Motivo |
|---|---|---|
| 1.0.1 | MEJ-01 y MEJ-02 | Limitaciones conocidas |
| 1.1 | Buscar solicitudes, accesibilidad y versiones anteriores de los navegadores | Uso diario y RNF-05 |
| 1.2 | Envío por SMTP con reintentos | Completar RF-05 |
| 2.0 | Base de datos relacional y cuentas institucionales | Más datos, transacciones y varias instancias |

{{pendientes}}
