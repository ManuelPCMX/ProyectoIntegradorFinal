# SIGSOP-Lab · Proyecto Integrador Final

[![CI/CD](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/workflows/ci-cd.yml/badge.svg?branch=main)](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/workflows/ci-cd.yml)
[![Versión](https://img.shields.io/github/v/release/ManuelPCMX/ProyectoIntegradorFinal)](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/latest)
[![Licencia MIT](https://img.shields.io/badge/licencia-MIT-blue)](LICENSE)

**Sistema de gestión de solicitudes de soporte técnico de laboratorios de informática.** Registra cada falla con un folio, avisa si ya fue reportada, asigna un técnico, guarda el historial y genera reportes.

![Panel de la coordinación](04_Manual_de_Usuario/capturas/07-panel-coordinacion.png)

| | |
|---|---|
| Autor | José Manuel Carpio Peña |
| Materia | Ingeniería de Software · Centro Universitario Hidalguense |
| Docente | Erick Renato Vega Ceron |
| Versión | [1.0.0](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/tag/v1.0.0) |

## ¿Eres compañero y quieres aportar?

Hay tareas preparadas para ti: pruebas, accesibilidad, un buscador y revisión de código. Haz un *fork*, sube tus commits con tu cuenta y abre un pull request.

1. Lee [CONTRIBUTING.md](CONTRIBUTING.md).
2. Elige un issue con la etiqueta [`para-companeros`](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues?q=is%3Aissue+is%3Aopen+label%3Apara-companeros).
3. Llena tu fila en [COLABORADORES.md](COLABORADORES.md) y tu archivo en [Aportaciones_Recibidas](07_Colaboracion_Tecnica/Aportaciones_Recibidas/).

## Instalar y ejecutar

Solo necesitas **Java 17 o superior**.

1. Descarga `sigsop-lab-1.0.0.zip` de [Releases](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/releases/latest) y descomprímelo.
2. Dentro de la carpeta, ejecuta:
   - Linux, macOS o Git Bash: `./scripts/ejecutar.sh`
   - Windows PowerShell: `powershell -ExecutionPolicy Bypass -File scripts\ejecutar.ps1`
3. Abre <http://127.0.0.1:8080>.

| Usuario | Contraseña | Rol |
|---|---|---|
| `docente1` | `Usuario2026` | Solicitante |
| `tecnico1` | `Tecnico2026` | Técnico |
| `coordinacion` | `Coord2026` | Coordinador |
| `admin` | `Admin2026` | Administrador |

Son cuentas ficticias de demostración. No las uses en una instalación real.

### Desde el código

```bash
git clone https://github.com/ManuelPCMX/ProyectoIntegradorFinal.git
cd ProyectoIntegradorFinal/03_Software
./scripts/probar.sh      # compila y corre las 43 pruebas (JDK 17 y Bash)
./scripts/ejecutar.sh
```

Configuración, respaldos y operación: [03_Software/README.md](03_Software/README.md).

## Estado del proyecto

| Indicador | Resultado |
|---|---|
| Requisitos funcionales implementados | 10 de 10 |
| Requisitos con trazabilidad completa | 19 de 19 |
| Pruebas ejecutadas / aprobadas | 47 de 49 / 47 de 47 |
| Requisitos no funcionales verificados | 2 de 5 |
| Defectos críticos abiertos | 0 |

**Pendiente:**

- Video demostrativo ([#19](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/19)).
- Revisar lo recibido de evelincabrera139-bit: el defecto [#50](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/50) y los pull requests [#51](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/51) y [#52](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/52).
- Prueba de usabilidad con 5 personas ([#36](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/36)).
- Compatibilidad con la versión anterior de Chrome, Edge y Firefox; la actual ya se comprobó.
- Un mes de operación para medir la disponibilidad.

## Índice de entregables

### 01 · Documentación técnica

| Entregable | Contenido |
|---|---|
| [Documento integrador](01_Documentacion_Tecnica/01_Documento_Integrador.pdf) | Resumen, conclusiones, uso de IA y referencias |
| [Visión y planeación](01_Documentacion_Tecnica/02_Vision_y_Planeacion/Vision_y_Planeacion.pdf) | Problema, objetivos, factibilidad, metodología y cronograma |
| [Visión y alcance](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf) | Necesidades, roles y límites |
| [Elicitación y análisis](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Elicitacion_y_Analisis.pdf) | Técnicas, supuestos, prioridad, dependencias y conflictos; [guía de entrevista](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Guia_de_Entrevista.md) |
| [SRS 1.0](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/SRS.pdf) | Requisitos, reglas y trazabilidad |
| [Casos de uso](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Casos_de_Uso.pdf) | CU-01 a CU-08 |
| [Backlog](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Backlog.xlsx) | Historias, tareas y pendientes |
| [Validación de requisitos](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Validacion_de_Requisitos.pdf) | Lista de control y hallazgos |
| [SDD](01_Documentacion_Tecnica/04_Diseno_de_Software/SDD.pdf) | Arquitectura, decisiones, módulos, datos y seguridad |
| [Catálogo de diagramas](01_Documentacion_Tecnica/04_Diseno_de_Software/Diagramas_UML/Catalogo_de_Diagramas.pdf) | UML, arquitectura y datos, con su propósito |
| [Modelos y diccionario de datos](01_Documentacion_Tecnica/04_Diseno_de_Software/Modelos_de_Datos/Diccionario_de_Datos.pdf) | Modelo entidad-relación, modelo lógico, tablas, campos y reglas |
| [Prototipos](01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/Prototipos.pdf) | Esquemas de las pantallas |
| [Patrones y calidad interna](01_Documentacion_Tecnica/05_Patrones_y_Calidad_Interna/Patrones_y_Calidad_Interna.pdf) | Patrones, acoplamiento y refactorización |
| [Mantenimiento](01_Documentacion_Tecnica/06_Mantenimiento/Plan_de_Mantenimiento.pdf) | Operación, respaldo, limitaciones y evolución |

### 02 · Gestión CI/CD

| Entregable | Contenido |
|---|---|
| [Diagrama de CI/CD](02_Gestion_CI_CD/Diagrama_CI_CD.pdf) | Etapas, permisos y entorno |
| [Evidencias de ejecución](02_Gestion_CI_CD/Evidencias_de_Ejecucion/Evidencias_CI_CD.pdf) | Fallo controlado, corrección, liberación y rollback |
| [Registro de cambios](02_Gestion_CI_CD/Registro_de_Cambios/Registro_de_Cambios.pdf) | Cambios relevantes y su impacto; [CHANGELOG](02_Gestion_CI_CD/Registro_de_Cambios/CHANGELOG.md) |
| [Plan de despliegue](02_Gestion_CI_CD/Plan_de_Despliegue.pdf) · [Plan de rollback](02_Gestion_CI_CD/Plan_de_Rollback.pdf) · [Registro de liberación](02_Gestion_CI_CD/Registro_de_Liberacion.pdf) | Operación de versiones |
| [ci-cd.yml](.github/workflows/ci-cd.yml) · [desplegar.yml](.github/workflows/desplegar.yml) · [compatibilidad.yml](.github/workflows/compatibilidad.yml) | Flujos de GitHub Actions |

### 03 a 07

| Entregable | Contenido |
|---|---|
| [Software](03_Software/) | Código, pruebas, configuración, datos semilla y scripts |
| [Manual de usuario](04_Manual_de_Usuario/Manual_de_Usuario.pdf) | Uso por rol, con capturas |
| [Registro de calidad](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) | 11 hojas con trazabilidad, pruebas, defectos e indicadores |
| [Evidencias de pruebas](05_Pruebas_y_Calidad/Evidencias/) | Resultados de CI, carga y pantallas |
| [Video demostrativo](06_Video_Demostrativo/) | **Pendiente**; incluye el guion |
| [Colaboración técnica](07_Colaboracion_Tecnica/) | [Informe](07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf) y espacio para compañeros |

Los PDF y los libros de Excel se generan con las [herramientas](herramientas/) a partir de los `.md`, los diagramas y los resultados de las pruebas.

## Uso de inteligencia artificial

Se usó Claude Code como apoyo en código, pruebas, revisión y documentos. El detalle y la forma de verificación están en el [documento integrador](01_Documentacion_Tecnica/01_Documento_Integrador.pdf), sección 11.

## Licencia

[MIT](LICENSE)
