---
titulo: Documento de diseño de software (SDD)
---

## 1. Arquitectura

SIGSOP-Lab es un **monolito en capas**: una sola aplicación, un solo proceso y cuatro capas. Todas pueden usar el dominio, que no depende de ninguna.

![Arquitectura general en capas](Arquitectura/arquitectura_general.png)

| Capa | Paquete | Función |
|---|---|---|
| Presentación | `sigsop.web` | Recibe peticiones HTTP, controla el acceso y genera HTML |
| Aplicación | `sigsop.servicios`, `sigsop.notificaciones` | Ejecuta los casos de uso y avisa de los hechos |
| Dominio | `sigsop.dominio` | Entidades, estados, horario hábil y reglas |
| Infraestructura | `sigsop.persistencia`, `sigsop.config` | Archivos, configuración y armado de la aplicación |

**Por qué este estilo.** El sistema lo mantiene una persona, atiende a una institución y corre en un servidor limitado. Los microservicios agregarían red, despliegues y monitoreo sin resolver ninguna necesidad del SRS. Las capas permiten probar las reglas sin servidor ni archivos, y cambiar la persistencia sin tocar los casos de uso.

## 2. Decisiones de diseño

| ID | Decisión | Razón | Costo aceptado |
|---|---|---|---|
| DD-01 | Monolito en capas | Simple de instalar, probar y respaldar | No escala por partes |
| DD-02 | Solo el JDK | Sin licencias ni vulnerabilidades de terceros | Enrutador, plantillas y ejecutor de pruebas propios |
| DD-03 | Persistencia en TSV con copia en memoria | Respaldar es copiar una carpeta; lecturas rápidas | Una sola instancia y datos acotados por la memoria |
| DD-04 | HTML generado en el servidor | Funciona en celulares y equipos modestos | Menos interacción que una aplicación de una página |
| DD-05 | Estados con el patrón State | Cada regla está en un solo lugar | Más clases pequeñas |
| DD-06 | Avisos con Observer | Agregar un canal no modifica los casos de uso | El flujo es menos directo de leer |
| DD-07 | Dependencias por constructor, armadas en `Contenedor` | Se sustituyen en pruebas, incluido el reloj | El armado es manual |
| DD-08 | Baja lógica | Conserva el historial (RF-09) | Los catálogos crecen |

## 3. Módulos, responsabilidades e interfaces

| Módulo | Responsabilidad | Interfaz principal |
|---|---|---|
| `Solicitud` y `EstadoDeSolicitud` | Datos de la solicitud y operaciones válidas en cada estado | `asignar`, `cambiarEstado`, `exigirComentable`, `cerrar` |
| `HorarioAtencion` | Minutos hábiles entre dos fechas (RN-03) | Cálculo sin estado ni dependencias |
| `ServicioSolicitudes` | Casos CU-01 a CU-05, permisos, historial y publicación de eventos | `registrar`, `vincular`, `asignar`, `cambiarEstado`, `comentar`, `cerrar`, `consultar`, `listarVisibles` |
| `ServicioReportes` | Filtros, totales, vencidas y CSV (CU-07) | `generar` y exportación |
| `ServicioUsuarios` y `ServicioCatalogos` | Altas, cambios y bajas lógicas (CU-08) | Operaciones por entidad |
| `ServicioAutenticacion` | Verificación de credenciales y bloqueo (RF-10) | Inicio de sesión y cambio de contraseña |
| `PublicadorDeEventos` | Entregar cada hecho a los oyentes (CU-06) | `suscribir`, `publicar` |
| Repositorios | Guardar y recuperar entidades | Interfaces `Repositorio…` con versión en memoria y en archivo |
| `ServidorWeb`, `Enrutador`, `Filtros` | Atender HTTP, elegir la ruta y proteger el acceso | `Manejador.manejar(Peticion)` |
| Controladores y `Plantilla` | Traducir formularios a casos de uso y resultados a páginas | Un método por ruta en `Rutas` |
| `Contenedor` | Crear y conectar los objetos | Métodos de acceso a los servicios |

![Componentes y sus interfaces](Diagramas_UML/08_componentes.png)

### Rutas HTTP principales

| Método y ruta | Acceso | Caso |
|---|---|---|
| `GET /login`, `POST /login` | Público | RF-10 |
| `GET /salud` | Público | Operación |
| `GET /solicitudes`, `GET /solicitudes/{folio}` | Autenticado; solo lo visible para el usuario | CU-02 |
| `POST /solicitudes`, `POST /solicitudes/{folio}/vincular` | Autenticado | CU-01 |
| `POST /solicitudes/{folio}/asignar` | Coordinador | CU-03 |
| `POST /solicitudes/{folio}/estado` | Técnico asignado | CU-04 |
| `POST /solicitudes/{folio}/cerrar` | Técnico asignado o coordinador | CU-05 |
| `GET /reportes`, `GET /reportes/exportar.csv` | Coordinador | CU-07 |
| `/admin/usuarios`, `/admin/catalogos` | Administrador | CU-08 |

## 4. Dependencias

![Paquetes y sus dependencias](Diagramas_UML/10_paquetes.png)

El dominio no depende de ningún otro paquete y no hay ciclos. La tabla cuenta las importaciones internas en la versión 1.0.0.

| Desde | Hacia | Importaciones |
|---|---|---|
| web | config, servicios, dominio | 10, 4, 45 |
| config | servicios, notificaciones, persistencia, dominio | 6, 3, 1, 1 |
| servicios | persistencia, notificaciones, dominio | 7, 2, 43 |
| notificaciones | persistencia, dominio | 5, 5 |
| persistencia | dominio | 28 |

La única dependencia externa es el JDK, con los módulos `jdk.httpserver`, `java.base` y `java.logging`.

## 5. Comportamiento

### Registro de una solicitud

![Secuencia de registro con detección de duplicados](Diagramas_UML/05_secuencia_registrar.png "apaisada")

El servicio valida primero los datos mínimos, después busca duplicados y solo entonces guarda. El historial se escribe antes de publicar el hecho, de modo que un fallo en los avisos no pierde la solicitud.

### Estados

![Estados de una solicitud y sus transiciones](Diagramas_UML/07_estados_solicitud.png)

### Concurrencia

Un grupo fijo de 32 hilos atiende las peticiones. Las operaciones que modifican solicitudes son `synchronized` en el servicio, por lo que dos registros simultáneos no repiten folio. Los repositorios en memoria también sincronizan sus escrituras.

### Errores

| Situación | Respuesta |
|---|---|
| Datos incompletos o inválidos | 422, con el mensaje junto a cada campo |
| Sin permiso o token CSRF inválido | 403 |
| Folio o ruta inexistente | 404 |
| Operación no válida para el estado | Mensaje de negocio, sin cambios |
| Error inesperado | 500 con código de incidente; el detalle queda solo en el registro |

## 6. Datos y persistencia

### Modelo lógico

Ocho entidades, sin depender del medio de almacenamiento. SOLICITUD guarda el laboratorio aunque el equipo ya pertenece a uno, porque una falla puede no tener equipo específico.

![Modelo lógico relacional](Modelos_de_Datos/modelo_logico.png)

### Modelo físico

![Modelo físico de las tablas TSV](Modelos_de_Datos/modelo_fisico.png)

Cada tabla es un archivo TSV en UTF-8 con encabezado. Al iniciar, los repositorios cargan las tablas en memoria. Las tablas que cambian se reescriben en un archivo temporal que reemplaza al anterior de forma atómica; el historial y las vinculaciones solo agregan filas.

**Limitación:** una operación que toca varias tablas no es una transacción. Si el equipo se apaga entre dos escrituras, puede faltar una fila del historial. Para una institución grande conviene migrar a una base de datos relacional, lo que exige una nueva implementación de los repositorios y no cambia los servicios.

Los campos, tipos y reglas están en `Diccionario_de_Datos.pdf`.

## 7. Interfaz de usuario

- Una página de inicio por rol, con lo que requiere atención primero.
- El formulario de registro tiene un solo paso y conserva lo capturado si hay errores.
- A menos de 720 px, las tablas se muestran como tarjetas.
- Los estados combinan texto y color; hay enlace para saltar al contenido y etiquetas en todos los campos.
- El contraste y el uso con lector de pantalla no se han auditado ([#39](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/39)).

![Registro de una solicitud en la versión 1.0.0](../../04_Manual_de_Usuario/capturas/03-nueva-solicitud.png)

## 8. Seguridad

| Amenaza | Control | Componente | Prueba |
|---|---|---|---|
| Robo de contraseñas | PBKDF2-HMAC-SHA256, 600 000 iteraciones y sal única | `CifradorDeContrasenas` | CP-25 |
| Adivinar contraseñas | Bloqueo de 15 minutos tras 5 fallos y mensaje genérico | `ServicioAutenticacion` | CP-23, CP-24 |
| Robo o fijación de sesión | Identificador de 256 bits renovado al entrar; `HttpOnly` y `SameSite`; cambiar la contraseña cierra las demás sesiones | `GestorDeSesiones` | CP-34, CP-39, CP-60 |
| Acceso a funciones de otro rol | Filtro por rol en cada ruta y permisos en el servicio | `Filtros`, `Permisos` | CP-12, CP-31 |
| Peticiones falsificadas | Token CSRF en todos los formularios | `Filtros.conCsrf` | CP-32 |
| Código inyectado en textos | Escape de HTML y política CSP | `Html`, `Respuesta` | CP-33, CP-34 |
| Fórmulas en el CSV | Neutralización de `=`, `+`, `-` y `@` | `ServicioReportes` | CP-19 |
| Redirección a otro sitio | Solo rutas locales | `Respuesta.esRutaLocal` | CP-46 |
| Agotar el servidor | Límite de 64 KiB por petición | `ServidorWeb` | CP-38 |

La aplicación no incluye TLS. En una red debe publicarse detrás de un proxy con HTTPS y con `seguridad.cookieSegura=true`.

## 9. Patrones aplicados

| Patrón | Dónde | Problema que resuelve |
|---|---|---|
| State | `EstadoDeSolicitud` | Reglas de estado repetidas en varios `switch` |
| Observer | `PublicadorDeEventos` | Avisar por varios canales sin acoplar el caso de uso |
| Repository | `persistencia.Repositorio…` | Separar las reglas del formato de los archivos |
| Factory | `FabricaDeRepositorios` | Elegir memoria o archivo por configuración |
| Decorator | `Filtros` | Combinar autenticación, rol y CSRF por ruta |
| Inyección de dependencias | `Contenedor` | Sustituir repositorios y reloj en las pruebas |

![Servicios, notificadores y repositorios](Diagramas_UML/03_clases_servicios.png "apaisada")

El documento Patrones y calidad interna muestra el código y la refactorización.

## 10. Infraestructura y despliegue

![Despliegue en un servidor y entorno de pruebas](Diagramas_UML/09_despliegue.png)

| Elemento | Valor |
|---|---|
| Requisito | Java 17 o superior; probado en CI con 17 y 21 |
| Paquete | `sigsop-lab-1.0.1.zip` con JAR, scripts, configuración de ejemplo y semilla |
| Puerto | 8080, configurable |
| Scripts de despliegue | `desplegar.sh`, `revertir.sh` y `detener.sh` se usan desde `03_Software` del repositorio; no vienen en el ZIP |
| Versiones | Una carpeta por versión y los datos en una carpeta compartida |
| Salud | `GET /salud` devuelve estado y versión |

**Rendimiento medido (CP-41).** Con 50 usuarios simultáneos, el percentil 95 de registro y consulta fue de 862 ms en Windows con 4 procesadores y de 186 ms en GitHub Actions, sin errores. El inicio de sesión es más lento a propósito: si 50 personas entran en el mismo instante puede tardar hasta 15.8 s.

El entorno «pruebas» es temporal: existe mientras corre el trabajo de GitHub Actions. No hay un servidor permanente.

## 11. Referencias

- Gamma, E., Helm, R., Johnson, R., y Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.
- Fowler, M. (2002). *Patterns of enterprise application architecture*. Addison-Wesley.
- Oracle. (2021). *Java Platform, Standard Edition 17 API specification*. https://docs.oracle.com/en/java/javase/17/docs/api/
