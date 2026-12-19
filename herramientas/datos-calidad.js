// Fuente única de requisitos, casos de uso, trazabilidad y registros de calidad.
// La usan generar-pdf.js (tablas de los documentos) y generar-registro-calidad.js (XLSX).
const fs = require('fs');
const path = require('path');

const RAIZ = path.join(__dirname, '..');
const REPO = 'https://github.com/ManuelPCMX/ProyectoIntegradorFinal';
const VERSION = '1.1.1';
const COMMIT = '77359f5';
const RUN = { liberacion: 50447279868, rollback: 50447936507, navegadores: 50446663431, continuidad: 50447933097, mes: 50452043825, bloqueo: 49821232713, correccion: 49821747220 };

const objeto = (claves) => (fila) => Object.fromEntries(claves.map((c, i) => [c, fila[i]]));

const requisitos = [
  ['RF-01', 'Funcional', 'Registrar solicitud', 'Un usuario autenticado registra una solicitud con laboratorio, equipo (o «sin equipo específico»), tipo de falla, descripción e indicador de impacto.', 'N-01, S-02, S-04', 'Alta', 'Con los campos obligatorios se crea la solicitud con folio único y estado «Registrada». Si falta alguno, no se guarda y se indica cuál.', 'Implementado', 'Verificado', ''],
  ['RF-02', 'Funcional', 'Detectar posibles duplicados', 'Al registrar, se muestran las solicitudes abiertas con el mismo laboratorio, equipo y tipo de falla, y se permite vincularse o continuar.', 'N-02, S-01', 'Alta', 'Si existe una solicitud abierta de la misma falla, se muestra antes de guardar y queda registrada la decisión del usuario.', 'Implementado', 'Verificado', ''],
  ['RF-03', 'Funcional', 'Asignar solicitud', 'El coordinador asigna cada solicitud a un técnico. La prioridad es Alta si hay impacto (RN-03); si no, elige Media o Baja.', 'N-03, S-03, S-04', 'Alta', 'Al asignar, el estado cambia a «Asignada» y se guardan técnico, prioridad, fecha y hora.', 'Implementado', 'Verificado', ''],
  ['RF-04', 'Funcional', 'Actualizar seguimiento', 'El técnico asignado ve sus solicitudes, cambia su estado («En atención», «En espera») y agrega comentarios.', 'N-04', 'Alta', 'Cada cambio guarda estado, comentario, autor, fecha y hora, y se ve en el historial. El técnico no accede a las de otros técnicos.', 'Implementado', 'Verificado', ''],
  ['RF-05', 'Funcional', 'Notificar cambios de estado', 'El sistema avisa al solicitante y a los usuarios vinculados cuando la solicitud se registra, se asigna y se cierra: aviso en la aplicación y mensaje en un buzón de salida.', 'N-05, S-06, CC-02', 'Media', 'En cada uno de los tres eventos se crean el aviso y el mensaje, con folio y estado, en la misma operación.', 'Implementado', 'Verificado', 'Redefinido por CC-02: el envío por SMTP pasa a una versión futura.'],
  ['RF-06', 'Funcional', 'Consultar estado', 'El solicitante consulta sus solicitudes, su estado actual y su historial.', 'N-04, S-06', 'Alta', 'Un usuario ve solo sus solicitudes y las que vinculó, con estado actual e historial completo.', 'Implementado', 'Verificado', ''],
  ['RF-07', 'Funcional', 'Cerrar solicitud', 'El técnico asignado o el coordinador cierran la solicitud registrando la solución aplicada.', 'N-04', 'Alta', 'No se puede cerrar sin describir la solución; al cerrar se guardan fecha, hora y responsable.', 'Implementado', 'Verificado', ''],
  ['RF-08', 'Funcional', 'Generar reportes', 'El coordinador consulta solicitudes por periodo, laboratorio, tipo de falla, técnico y estado, y las exporta a CSV o PDF.', 'N-06, S-08, CC-03', 'Media', 'El listado y los totales coinciden con las solicitudes registradas en el filtro elegido.', 'Implementado', 'Verificado', 'CC-03: el PDF se obtiene con la vista de impresión del navegador.'],
  ['RF-09', 'Funcional', 'Gestionar usuarios y catálogos', 'El administrador da de alta, de baja y modifica usuarios, roles, laboratorios, equipos y tipos de falla.', 'S-09', 'Media', 'Un usuario dado de baja no puede iniciar sesión y su historial se conserva.', 'Implementado', 'Verificado', ''],
  ['RF-10', 'Funcional', 'Iniciar y cerrar sesión', 'El usuario entra con su cuenta, accede a las funciones de su rol, cambia su contraseña y cierra la sesión.', 'S-09, CC-01', 'Alta', 'Con credenciales válidas entra a su panel; con inválidas recibe un mensaje genérico; al salir, la sesión deja de ser válida.', 'Implementado', 'Verificado', 'Agregado en la versión 1.0 del SRS (CC-01).'],
  ['RNF-01', 'No funcional', 'Rendimiento', 'Las operaciones de registro y consulta responden en tiempos acotados.', 'S-10', 'Media', 'Con 50 usuarios concurrentes, el 95 % de las operaciones de registro y consulta responde en 3 s o menos.', 'Implementado', 'Verificado', '1.1.1: p95 de 1886 ms en Windows y 447 ms en CI.'],
  ['RNF-02', 'No funcional', 'Usabilidad', 'Un usuario nuevo puede registrar una solicitud sin capacitación previa.', 'S-07, S-02', 'Alta', 'De 5 usuarios, al menos 4 registran una solicitud completa en menos de 2 minutos y sin ayuda.', 'Implementado', 'Verificado', 'Prueba con 5 personas el 17/12/2026: 4 de 5 cumplen.'],
  ['RNF-03', 'No funcional', 'Seguridad', 'El acceso requiere autenticación y los permisos dependen del rol.', 'S-09', 'Alta', 'Sin sesión no hay acceso; un solicitante recibe 403 en funciones de coordinación; contraseñas con PBKDF2 y sal; bloqueo de 15 min tras 5 fallos; sesión de 30 min de inactividad.', 'Implementado', 'Verificado', ''],
  ['RNF-04', 'No funcional', 'Disponibilidad', 'El sistema está disponible durante el horario de atención.', 'S-05', 'Media', 'Disponibilidad mínima del 95 % de lunes a sábado de 7:00 a 21:00, medida mensualmente.', 'Implementado', 'Verificado', 'Por simulación: un mes con cuatro incidentes supuestos da 98.21 % (CP-49). Además, 60 min reales con dos paros: 99.94 % y sin pérdida de datos (CP-70).'],
  ['RNF-05', 'No funcional', 'Compatibilidad', 'La interfaz se adapta a distintos tamaños de pantalla.', 'S-07', 'Media', 'RF-01 y RF-06 se usan sin desplazamiento horizontal a 360 y 1366 px en las dos versiones más recientes de Chrome, Firefox y Edge.', 'Implementado', 'Verificado', 'Cumple en Chrome 159 y 158, Edge 159 y 158, y Firefox 162 y 161 (60 de 60 comprobaciones).'],
  ['RN-01', 'Regla de negocio', 'Datos mínimos', 'Toda solicitud tiene solicitante, laboratorio, equipo (o «sin equipo específico»), tipo de falla, descripción e indicador de impacto.', 'S-02', 'Alta', 'No existen solicitudes registradas con alguno de estos datos vacío.', 'Implementado', 'Verificado', ''],
  ['RN-02', 'Regla de negocio', 'Responsable único', 'Una solicitud tiene un solo técnico responsable; solo el coordinador la reasigna.', 'S-03', 'Alta', 'Un técnico no puede tomar ni reasignarse solicitudes; toda reasignación queda en el historial.', 'Implementado', 'Verificado', ''],
  ['RN-03', 'Regla de negocio', 'Prioridad alta', 'Con impacto, la solicitud es de prioridad Alta y debe asignarse en 30 minutos hábiles o menos.', 'S-04', 'Alta', 'Las de prioridad Alta con más de 30 minutos hábiles entre registro y asignación se marcan «vencidas» en el reporte.', 'Implementado', 'Verificado', ''],
  ['RN-04', 'Regla de negocio', 'Cierre con solución', 'Solo el técnico asignado o el coordinador cierran una solicitud, y siempre con la solución.', 'S-06', 'Alta', 'Todo cierre tiene un autor autorizado y un texto de solución de 10 caracteres o más.', 'Implementado', 'Verificado', ''],
].map(objeto(['id', 'tipo', 'nombre', 'descripcion', 'origen', 'prioridad', 'criterio', 'implementacion', 'verificacion', 'observacion']));

const trazabilidad = {
  'RF-01': ['CU-01', 'SDD 3 y 5; diagramas 04 y 05', 'ServicioSolicitudes.registrar, ControladorSolicitudes', 'CP-01, CP-02, CP-03, CP-04, CP-27, CP-35, CP-36', '#2, #63, PR #26, PR #28, PR #65'],
  'RF-02': ['CU-01', 'SDD 3; diagrama 05', 'ServicioSolicitudes (duplicados y vinculación), Vinculacion', 'CP-05, CP-06', '#3, PR #26, PR #28'],
  'RF-03': ['CU-03', 'SDD 3; diagramas 06, 07 y 11', 'ServicioSolicitudes.asignar, EstadoDeSolicitud', 'CP-07, CP-08, CP-35, CP-43', '#4, PR #26, PR #32'],
  'RF-04': ['CU-04', 'SDD 3; diagramas 07 y 11', 'ServicioSolicitudes, EstadoDeSolicitud', 'CP-10, CP-11, CP-12, CP-43, CP-47', '#5, PR #26, PR #32'],
  'RF-05': ['CU-06', 'SDD 9; diagrama 03', 'PublicadorDeEventos, NotificadorEnAplicacion, NotificadorPorCorreo', 'CP-15, CP-35', '#6, #25, PR #26'],
  'RF-06': ['CU-02', 'SDD 3 y 7', 'ServicioSolicitudes, Permisos, ControladorSolicitudes', 'CP-16, CP-26, CP-35', '#7, PR #28'],
  'RF-07': ['CU-05', 'SDD 3; diagramas 07 y 11', 'ServicioSolicitudes.cerrar, EstadoDeSolicitud', 'CP-13, CP-14, CP-35, CP-43', '#8, PR #26, PR #32'],
  'RF-08': ['CU-07', 'SDD 3 y 7', 'ServicioReportes, ControladorReportes', 'CP-18, CP-19, CP-40, CP-61, CP-62', '#9, #42, PR #28, PR #52'],
  'RF-09': ['CU-08', 'SDD 3 y 7', 'ServicioUsuarios, ServicioCatalogos, ControladorAdministracion', 'CP-20, CP-21, CP-22', '#10, PR #28'],
  'RF-10': ['Todos', 'SDD 8', 'ServicioAutenticacion, GestorDeSesiones, ControladorSesion', 'CP-23, CP-34, CP-39, CP-46', '#11, #41, PR #28'],
  'RNF-01': ['CU-01, CU-02', 'SDD 10', 'ServidorWeb, BaseDeDatos, RepositorioSolicitudesEnBd', 'CP-41', '#14, #63, PR #33, PR #65'],
  'RNF-02': ['CU-01', 'SDD 7; prototipos', 'ControladorSolicitudes, app.js', 'CP-48', '#36, #57'],
  'RNF-03': ['Todos', 'SDD 8', 'Filtros, GestorDeSesiones, CifradorDeContrasenas, Html', 'CP-24, CP-25, CP-30, CP-31, CP-32, CP-33, CP-34, CP-39, CP-46, CP-60', '#11, #29, #31, PR #28, PR #51'],
  'RNF-04': ['Todos', 'SDD 10; diagrama 09', 'ControladorPanel (/salud), medir-disponibilidad.sh, simular-mes.sh', 'CP-37, CP-49, CP-70', '#18, #68, PR #69'],
  'RNF-05': ['CU-01, CU-02', 'SDD 7', 'estilos.css, Plantilla', 'CP-42', '#14, #35, PR #33, PR #46, PR #69'],
  'RN-01': ['CU-01', 'SDD 3', 'ServicioSolicitudes.registrar', 'CP-02, CP-36', '#2, PR #26'],
  'RN-02': ['CU-03', 'SDD 3', 'ServicioSolicitudes.asignar, esquema.sql', 'CP-09, CP-66', '#4, PR #26, PR #65'],
  'RN-03': ['CU-03, CU-07', 'SDD 3', 'HorarioAtencion, ServicioReportes, esquema.sql', 'CP-08, CP-17, CP-18, CP-61, CP-66', '#4, #9, #50, PR #26, PR #52, PR #65'],
  'RN-04': ['CU-05', 'SDD 3; diagrama 07', 'EstadoDeSolicitud, ServicioSolicitudes.cerrar, esquema.sql', 'CP-13, CP-14, CP-66', '#8, PR #26, PR #65'],
};

const casosDeUso = [
  { id: 'CU-01', nombre: 'Registrar solicitud', actores: 'Solicitante (cualquier usuario autenticado)', requisitos: 'RF-01, RF-02, RN-01', pre: 'Sesión iniciada. Existen laboratorios, equipos y tipos de falla activos.', flujo: ['El solicitante elige «Nueva solicitud».', 'Selecciona laboratorio, equipo y tipo de falla.', 'Describe la falla e indica si afecta una clase o deja el laboratorio sin servicio.', 'Envía el formulario.', 'El sistema valida los datos mínimos (RN-01).', 'El sistema busca solicitudes abiertas de la misma falla (RF-02) y no encuentra ninguna.', 'El sistema crea la solicitud «Registrada» con su folio y notifica (CU-06).', 'El sistema muestra el folio y el detalle.'], alternos: ['A1 (paso 5): faltan datos. Se marcan los campos, se conserva lo capturado y vuelve al paso 2.', 'A2 (paso 6): hay una solicitud similar. El usuario elige «Es la misma falla» (se vincula y termina) o «Es distinta» (continúa en el paso 7 y la decisión queda en el historial).', 'A3: el usuario cancela; no se guarda nada.', 'A4 (paso 7): falla el guardado. Se muestra un error con código de incidente y no se confirma el registro.'], post: 'Existe una solicitud «Registrada» con folio único, o una vinculación a la solicitud existente.' },
  { id: 'CU-02', nombre: 'Consultar estado e historial', actores: 'Solicitante, técnico, coordinador', requisitos: 'RF-06', pre: 'Sesión iniciada.', flujo: ['El usuario abre «Mis solicitudes» (o su bandeja).', 'El sistema lista solo las que puede ver, de la más reciente a la más antigua, y permite filtrar por estado.', 'Abre un folio.', 'El sistema muestra los datos y el historial completo.'], alternos: ['A1 (paso 3): el folio no le pertenece. El sistema responde «Acceso denegado» (403).', 'A2 (paso 3): el folio no existe. El sistema responde «No encontrado» (404).'], post: 'Sin cambios en los datos.' },
  { id: 'CU-03', nombre: 'Asignar o reasignar solicitud', actores: 'Coordinador', requisitos: 'RF-03, RN-02, RN-03', pre: 'La solicitud no está cerrada. Hay técnicos activos.', flujo: ['El coordinador abre una solicitud pendiente desde su panel.', 'Elige el técnico responsable.', 'Elige prioridad Media o Baja; con impacto es Alta y no se puede cambiar.', 'Guarda la asignación.', 'El sistema cambia el estado a «Asignada», guarda fecha y hora, y notifica (CU-06).'], alternos: ['A1 (paso 4): ya tenía técnico. Se reasigna y el cambio queda en el historial.', 'A2 (paso 2): no elige técnico. Se indica el error y no se guarda.'], post: 'La solicitud tiene un único técnico responsable y prioridad definida.' },
  { id: 'CU-04', nombre: 'Actualizar seguimiento', actores: 'Técnico asignado', requisitos: 'RF-04', pre: 'La solicitud está asignada al técnico y abierta.', flujo: ['El técnico abre la solicitud desde su panel.', 'Cambia el estado a «En atención», con un comentario.', 'El sistema guarda estado, comentario, autor, fecha y hora.'], alternos: ['A1: pone la solicitud «En espera» y luego la reanuda.', 'A2: agrega un comentario sin cambiar el estado.', 'A3: la solicitud es de otro técnico. El sistema responde 403.'], post: 'El historial contiene el cambio y el solicitante puede verlo.' },
  { id: 'CU-05', nombre: 'Cerrar solicitud', actores: 'Técnico asignado, coordinador', requisitos: 'RF-07, RN-04', pre: 'La solicitud está asignada y abierta.', flujo: ['El actor abre la solicitud.', 'Describe la solución aplicada.', 'Confirma el cierre.', 'El sistema guarda solución, responsable, fecha y hora, cambia a «Cerrada» y notifica (CU-06).'], alternos: ['A1 (paso 2): la solución falta o tiene menos de 10 caracteres. No se cierra y se pide completarla.', 'A2: la solicitud aún no se asigna. El sistema no ofrece el cierre.'], post: 'La solicitud queda «Cerrada» y no admite más cambios.' },
  { id: 'CU-06', nombre: 'Notificar cambios', actores: 'Sistema (incluido por CU-01, CU-03 y CU-05)', requisitos: 'RF-05', pre: 'Ocurrió un registro, una asignación o un cierre.', flujo: ['El servicio publica el hecho.', 'El sistema crea un aviso para el solicitante y cada usuario vinculado.', 'El sistema agrega el mensaje al buzón de salida.', 'El destinatario ve el aviso en «Notificaciones».'], alternos: ['A1 (paso 3): no se puede escribir el buzón. Se registra el problema y la operación principal no se revierte.'], post: 'Cada destinatario tiene un aviso con folio y estado.' },
  { id: 'CU-07', nombre: 'Generar reportes', actores: 'Coordinador', requisitos: 'RF-08, RN-03', pre: 'Sesión de coordinador.', flujo: ['El coordinador abre «Reportes».', 'Elige periodo, laboratorio, tipo de falla, técnico o estado.', 'El sistema muestra totales, agrupaciones y el listado, con las vencidas marcadas.', 'Exporta a CSV o imprime a PDF.'], alternos: ['A1 (paso 2): la fecha final es anterior a la inicial. El sistema lo indica y no genera el reporte.', 'A2 (paso 3): ninguna solicitud cumple el filtro. El reporte aparece con totales en cero.'], post: 'Sin cambios en los datos.' },
  { id: 'CU-08', nombre: 'Gestionar usuarios y catálogos', actores: 'Administrador', requisitos: 'RF-09', pre: 'Sesión de administrador.', flujo: ['El administrador abre «Usuarios» o «Catálogos».', 'Da de alta o edita un registro.', 'El sistema valida y guarda.'], alternos: ['A1: da de baja un registro. Deja de ofrecerse y su historial se conserva.', 'A2 (paso 3): hay datos inválidos o un usuario repetido. Se indica cada error y no se guarda.'], post: 'El catálogo o el usuario quedan actualizados.' },
];

// Casos de prueba: entradas, procedimiento y resultado esperado.
const pruebas = {
  'CP-01': ['Laboratorio, equipo y tipo de falla activos; descripción válida; sin impacto', 'Registrar como docente', 'Folio único y estado Registrada'],
  'CP-02': ['Formulario sin datos', 'Registrar', 'Un error por cada campo obligatorio; no se guarda nada'],
  'CP-03': ['Equipo de otro laboratorio; laboratorio inactivo', 'Registrar con cada combinación', 'Se rechazan ambas'],
  'CP-04': ['Descripciones de 9, 10, 1000 y 1001 caracteres', 'Registrar con cada longitud', 'Se aceptan 10 y 1000; se rechazan 9 y 1001'],
  'CP-05': ['Misma falla que una solicitud abierta', 'Registrar como otro usuario y vincularse', 'Muestra el duplicado; se vincula sin crear otra'],
  'CP-06': ['Misma falla con la decisión «Es distinta»; misma falla ya cerrada', 'Registrar', 'Crea la solicitud y guarda la decisión; la cerrada no cuenta'],
  'CP-07': ['Técnico activo y prioridad Media', 'Asignar como coordinador', 'Estado Asignada; guarda técnico, prioridad, fecha y hora'],
  'CP-08': ['Una solicitud con impacto y otra sin impacto', 'Asignar con una prioridad contraria a la regla', 'Con impacto queda Alta; sin impacto se rechaza Alta'],
  'CP-09': ['Actor técnico y actor coordinador', 'Asignar y reasignar', 'Solo el coordinador puede; la reasignación queda en el historial'],
  'CP-10': ['Comentarios de avance', 'Pasar a En atención y En espera', 'Cada cambio guarda estado, comentario, autor y fecha'],
  'CP-11': ['Transiciones no permitidas', 'Intentar cada una', 'Se rechazan sin cambiar el estado'],
  'CP-12': ['Dos técnicos', 'Consultar y modificar la solicitud del otro', 'Acceso denegado'],
  'CP-13': ['Cierre sin solución válida', 'Cerrar', 'Se rechaza y se pide la solución'],
  'CP-14': ['Solución válida', 'Cerrar como técnico asignado y como coordinador', 'Estado Cerrada con solución, fecha, hora y responsable'],
  'CP-15': ['Solicitud con un usuario vinculado', 'Registrar, asignar y cerrar', 'Avisos y mensajes para el solicitante y el vinculado'],
  'CP-16': ['Solicitudes de varios usuarios', 'Listar y abrir como un solicitante', 'Solo las propias y vinculadas, de la más reciente a la más antigua'],
  'CP-17': ['Fechas en el límite, fuera de horario y en domingo', 'Calcular los minutos hábiles', '30 no vence y 31 sí; noches y domingos no cuentan'],
  'CP-18': ['Filtros de periodo, laboratorio, técnico y estado', 'Generar el reporte', 'Los totales coinciden; las vencidas se marcan'],
  'CP-19': ['Texto que empieza con un signo de fórmula', 'Exportar a CSV', 'Todas las filas; la fórmula queda neutralizada'],
  'CP-20': ['Usuario válido y usuario con datos inválidos', 'Crear y modificar como administrador', 'Guarda el válido; indica los errores del inválido'],
  'CP-21': ['Usuario con solicitudes', 'Darlo de baja e intentar entrar', 'No entra; su historial se conserva'],
  'CP-22': ['Laboratorio, equipo y tipo de falla', 'Alta, modificación y baja', 'Lo inactivo no se ofrece ni se acepta'],
  'CP-23': ['Credenciales válidas e inválidas', 'Iniciar sesión', 'Entra con las válidas; mensaje genérico con las demás'],
  'CP-24': ['5 contraseñas incorrectas seguidas', 'Intentar después con la correcta', 'La cuenta sigue bloqueada 15 minutos'],
  'CP-25': ['Contraseñas iguales y contraseñas débiles', 'Cifrar, verificar y validar', 'Sal distinta en cada hash; las débiles se rechazan'],
  'CP-26': ['Texto con tabuladores, saltos de línea y tildes', 'Guardar, reiniciar y leer', 'Los datos se recuperan idénticos'],
  'CP-27': ['Solicitud válida y evento con un autor inexistente', 'Guardar los dos en una transacción', 'La base rechaza el evento y no queda la solicitud'],
  'CP-28': ['Base vacía y base con datos', 'Iniciar la aplicación dos veces', 'Los datos ficticios se cargan solo en la vacía'],
  'CP-29': ['Entorno, archivo y valores inválidos', 'Leer la configuración', 'Gana el entorno; mensaje claro si un valor es inválido'],
  'CP-30': ['Sin sesión', 'Abrir páginas internas y enviar un formulario', 'Redirige al inicio de sesión; el envío se rechaza'],
  'CP-31': ['Sesión de un rol sin permiso', 'Abrir funciones de otro rol', '403 «Acceso denegado»'],
  'CP-32': ['Formularios sin token CSRF válido', 'Enviar', '403, también en el inicio de sesión'],
  'CP-33': ['Texto con etiquetas HTML y JavaScript', 'Registrar y abrir el detalle', 'Se muestra como texto'],
  'CP-34': ['Respuestas del servidor', 'Revisar cabeceras, cookie y sesión', 'Cabeceras presentes; HttpOnly y SameSite; sesión nueva al entrar'],
  'CP-35': ['Solicitud nueva y tres roles', 'Registrar, asignar, atender, cerrar y consultar por HTTP', 'Flujo completo con historial y avisos'],
  'CP-36': ['Formulario incompleto', 'Enviar por HTTP', '422, campos marcados y datos conservados'],
  'CP-37': ['GET /salud', 'Consultar', 'Estado OK y versión'],
  'CP-38': ['Ruta inexistente, método no permitido, datos mal formados y cuerpo enorme', 'Enviar cada petición', '404, 405, 400 y 413 sin detalles internos'],
  'CP-39': ['Más de 30 minutos sin actividad (reloj de prueba)', 'Abrir una página', 'La sesión ya no es válida'],
  'CP-40': ['Filtro de reporte', 'Descargar el CSV como coordinador', 'Archivo CSV solo con las filas del filtro'],
  'CP-41': ['50 usuarios, 10 ciclos de registro, lista y detalle', './scripts/prueba-carga.sh', 'p95 <= 3000 ms y 0 errores'],
  'CP-42': ['4 pantallas y un registro a 360 y 1366 px, en 2 versiones de Chrome, Edge y Firefox', 'Flujo compatibilidad.yml, o npm run responsivo', 'Ancho del contenido <= ancho de la pantalla; la solicitud aparece en la lista'],
  'CP-43': ['5 estados y 8 operaciones', 'Aplicar cada operación en cada estado', 'Resultado, historial y mensaje iguales a la matriz'],
  'CP-44': ['Paquete publicado en la release 1.1.1', 'Trabajo de despliegue en GitHub Actions', 'SHA-256 correcto, /salud 1.1.1 y prueba de humo exitosa'],
  'CP-45': ['1.1.1 en servicio y 1.0.1 instalada', 'Flujo de despliegue con revertir_a = v1.0.1', '/salud responde 1.0.1 y la prueba de humo pasa'],
  'CP-46': ['Destinos externos: //sitio, /\\sitio y URL absolutas', 'Iniciar sesión con cada destino', 'Redirige a / en todos'],
  'CP-47': ['Una solicitud en cada estado', 'Abrir el detalle con cada rol', 'Solo se ofrecen las acciones válidas'],
  'CP-48': ['5 personas que no conocen el sistema', 'Registrar una solicitud con cronómetro (GUION.md)', 'Al menos 4 terminan en menos de 2 min y sin ayuda'],
  'CP-49': ['Paquete publicado; calendario de 30 días y cuatro incidentes supuestos', './scripts/simular-mes.sh', '95 % o más en horario hábil y ninguna solicitud perdida'],
  'CP-60': ['Dos sesiones del mismo usuario', 'Cambiar la contraseña en una; después, restablecerla como administrador', 'Se cierran las demás; un cambio rechazado no cierra ninguna'],
  'CP-61': ['Intervalos con segundos que cruzan la noche y un domingo', 'Calcular los minutos hábiles y generar el reporte', '31 minutos; la solicitud se marca vencida'],
  'CP-62': ['Los seis filtros del reporte a la vez', 'Cambiar un filtro cada vez', 'Solo aparece cuando coinciden los seis'],
  'CP-63': ['Petición que responde con una redirección', 'Revisar la cabecera Connection', 'Connection: close'],
  'CP-64': ['Archivos TSV de la versión 1.0.1; después, los mismos con un dato dañado', 'Iniciar la 1.1.0 dos veces', 'Se copian una vez y no se modifican; con un dato dañado no se copia nada y se indica cuál'],
  'CP-65': ['Base creada con los datos de la 1.0.1', 'Exportar a TSV', 'Los 8 archivos son idénticos a los originales'],
  'CP-66': ['8 cambios que incumplen una regla o una referencia', 'Enviarlos directamente a la base', 'La base los rechaza y los datos siguen completos'],
  'CP-67': ['Una solicitud con un estado inexistente en la base', 'Abrir la lista de solicitudes', '500 sin detalles internos, no 400'],
  'CP-68': ['40 cambios al mismo usuario desde 8 hilos', 'Aplicarlos a la vez', 'Se conservan los 40'],
  'CP-69': ['Carpeta vacía y carpeta con datos', 'Crear una base limpia', 'Solo queda la cuenta admin; con datos se rechaza'],
  'CP-70': ['Paquete publicado, una falla provocada y un mantenimiento', './scripts/ensayo-continuidad.sh', 'El servicio vuelve al iniciarlo y no falta ninguna solicitud registrada'],
};

/** Resultados automáticos tomados del TSV que generó el pipeline de la versión 1.1.1. */
function resultadosDeCi() {
  const archivo = path.join(RAIZ, '05_Pruebas_y_Calidad', 'Evidencias', 'resultados-pruebas-v1.1.1-ci.tsv');
  return fs.readFileSync(archivo, 'utf8').trim().split(/\r?\n/).slice(1).map((linea) => {
    const [id, tipo, nombre, resultado, detalle, ms] = linea.split('\t');
    return { id, tipo, nombre, resultado, detalle, ms: Number(ms) };
  });
}

// Pruebas que no forman parte de la suite automatizada.
const pruebasExternas = [
  ['CP-41', 'Rendimiento', 'Prueba de carga del RNF-01', 'Aprobada', 'CI (1.1.1): p95 = 447 ms. Windows (1.1.1): p95 = 1886 ms. 1500 operaciones y 0 errores en cada una.', 'Evidencias/prueba-carga-v1.1.1-ci.txt y Evidencias/prueba-carga-v1.1.1-local.txt; comparación: Evidencias/prueba-carga-v1.0.1-local.txt', 'Automática'],
  ['CP-42', 'Compatibilidad', 'Verificación del RNF-05 en dos versiones de cada navegador', 'Aprobada', '60 de 60 comprobaciones cumplen en Chrome 159 y 158, Edge 159 y 158, y Firefox 162 y 161.', 'Evidencias/responsivo/README.md', 'Automática (CI)'],
  ['CP-44', 'Aceptación', 'Prueba de humo del paquete liberado', 'Aprobada', 'Despliegue de 1.1.1 EXITOSO en «pruebas».', `${REPO}/actions/runs/${RUN.liberacion}`, 'Automática'],
  ['CP-45', 'Operación', 'Rollback de 1.1.1 a 1.0.1', 'Aprobada', '/salud informó 1.0.1 después de revertir; prueba de humo exitosa.', `${REPO}/actions/runs/${RUN.rollback}`, 'Automática'],
  ['CP-48', 'Aceptación', 'Prueba de usabilidad del RNF-02 con 5 personas', 'Aprobada', '4 de 5 cumplen: 1:52, 1:49, 1:04 y 1:18 sin ayuda; P5 tardó 2:34 y necesitó ayuda.', 'Evidencias/usabilidad/RESULTADOS.md', 'Manual'],
  ['CP-49', 'Operación', 'Disponibilidad mensual del RNF-04 en un mes simulado', 'Aprobada', 'Simulación con la 1.1.1 y cuatro incidentes supuestos: 98.21 % de 4368 consultas. Las solicitudes se conservan.', 'Evidencias/continuidad/README.md', 'Automática (CI)'],
  ['CP-70', 'Operación', 'Continuidad del RNF-04: falla provocada y mantenimiento', 'Aprobada', '1.1.1 durante 60 min: 99.94 % de 3600 consultas; recuperación en 1 y 2 s; las dos solicitudes se conservan. La 1.1.0 no la pasó (DEF-08).', 'Evidencias/continuidad/README.md', 'Automática (CI)'],
].map(objeto(['id', 'tipo', 'nombre', 'resultado', 'detalle', 'evidencia', 'modo']));

const defectos = [
  ['DEF-01', 22, 'Defecto', 'El pipeline no puede ejecutar los scripts .sh (Permission denied)', 'Alta', 'Ejecución 49569088128', 'Registrar los scripts con permiso de ejecución', 'Ejecución 49571003171', 'Cerrado'],
  ['DEF-02', 23, 'Defecto', 'La construcción falla en CI si no existe src/main/resources', 'Alta', 'Ejecuciones 49569714513 y 49569982619', 'Copiar las carpetas solo si existen', 'Ejecución 49571003171', 'Cerrado'],
  ['DEF-03', 24, 'Defecto', '«Mis solicitudes» no se ordena bien cuando coinciden fecha y hora', 'Baja', 'CP-16 (ejecución local)', 'Desempate por folio (787b743)', 'CP-16', 'Cerrado'],
  ['DEF-04', 27, 'Defecto', 'En Windows la construcción local falla al generar el JAR', 'Baja', 'Construcción local', 'Directorio temporal dentro de build/', 'Construcción local repetida sin error', 'Cerrado'],
  ['DEF-05', 29, 'Defecto', 'Redirección abierta después de iniciar sesión con destino «/\\sitio» (CWE-601)', 'Alta', 'Revisión del PR #28 y CP-46', 'Respuesta.esRutaLocal (f5b1b8b)', 'CP-46, ejecución 49821747220', 'Cerrado'],
  ['DEF-06', 50, 'Defecto', 'Los minutos hábiles pierden segundos al cruzar de día y una solicitud vencida puede no marcarse', 'Media', 'evelincabrera139-bit, al preparar pruebas para #37', 'Acumular la duración y convertirla al final (PR #52)', 'CP-61', 'Cerrado'],
  ['DEF-07', 54, 'Defecto', 'Un envío puede fallar si llega justo después de una redirección', 'Baja', 'CP-30, de forma intermitente en Windows', 'Enviar Connection: close en las respuestas sin contenido (PR #55)', 'CP-63; 15 ejecuciones seguidas sin fallos', 'Cerrado'],
  ['DEF-08', 68, 'Defecto', 'En la 1.1.0 se pierden solicitudes confirmadas si el proceso termina de golpe', 'Crítica', 'CP-70, al preparar la verificación del RNF-04', 'Cambiar H2 2.5.252, que tiene el error, por H2 2.4.240 (PR #69)', 'CP-70 falla con la 1.1.0 y pasa con la 1.1.1', 'Cerrado'],
  ['MEJ-01', 30, 'Limitación conocida', 'Un dato dañado en los TSV se informa como error 400 del usuario', 'Media', 'Revisión del PR #28', 'Peticion.MalFormada y ErrorDePersistencia separan la entrada inválida del error interno (PR #65)', 'CP-38 y CP-67', 'Cerrado'],
  ['MEJ-02', 31, 'Limitación conocida', 'Cambiar la contraseña no cierra las demás sesiones del usuario', 'Media', 'Revisión del PR #28', 'GestorDeSesiones.cerrarDeUsuario, aportado por evelincabrera139-bit (PR #51)', 'CP-60', 'Cerrado'],
].map(objeto(['id', 'issue', 'tipo', 'descripcion', 'severidad', 'deteccion', 'solucion', 'verificacion', 'estado']));

const cambios = [
  ['SC-01', 'Registrar solicitudes por WhatsApp', 'Petición hipotética analizada en el SRS v0.1', 'Aumentaría alcance, costo y canales; contradice OE-1', 'Pospuesto', 'https://github.com/ManuelPCMX/Practica01_EquipoEM_SRS_v0.1'],
  ['CC-01', 'Convertir el inicio de sesión en RF-10', 'Era un caso auxiliar sin criterio propio ni trazabilidad', 'SRS v1.0, trazabilidad, historia HU-10 y pruebas de sesión', 'Implementado', `${REPO}/issues/41`],
  ['CC-02', 'RF-05: avisos en la aplicación y buzón de salida, sin SMTP', 'No hay servidor SMTP disponible ni confirmado', 'El envío real pasa a otra versión; el solicitante se entera por la aplicación', 'Implementado', `${REPO}/issues/25`],
  ['CC-03', 'RF-08: PDF con la vista de impresión del navegador', 'Generarlo en el servidor exige una dependencia externa', 'Un paso más para el usuario; evita agregar una biblioteca', 'Implementado', `${REPO}/issues/42`],
  ['CC-04', 'Ciclo de vida con el patrón State', 'Las reglas de estado estaban repetidas en 6 switch', 'ServicioSolicitudes baja de 55 a 42 puntos de decisión; sin cambio de comportamiento (43/43)', 'Implementado', `${REPO}/pull/32`],
  ['CC-05', 'Guardar la información en una base de datos relacional (H2 embebida)', 'Observación de la revisión del 18/12/2026; los TSV no tenían transacciones ni claves foráneas', 'Nuevos repositorios y esquema SQL, una biblioteca externa y migración automática desde la 1.0.x; las pantallas no cambian', 'Implementado', `${REPO}/issues/63`],
  ['CC-06', 'Un diagrama por cada caso de uso', 'Observación de la revisión del 18/12/2026', 'Ocho diagramas en Casos de uso; el producto no cambia', 'Implementado', `${REPO}/issues/64`],
].map(objeto(['id', 'cambio', 'justificacion', 'impacto', 'estado', 'referencia']));

const riesgos = [
  ['R-01', 'Pérdida o corrupción de los datos por un corte, una actualización o una reversión', 'Media', 'Alto', 'Transacciones escritas a disco al confirmar; respaldo antes de cada despliegue; migración que no modifica los originales', 'CP-27, CP-64, CP-65 y CP-70; migracion-v1.1.0-local.txt en las evidencias de CI/CD', 'Controlado'],
  ['R-02', 'Acceso no autorizado o robo de sesión', 'Media', 'Alto', 'PBKDF2, bloqueo, sesión rotada, CSRF, CSP y permisos por rol', 'CP-23 a CP-25, CP-30 a CP-34 y CP-46', 'Controlado'],
  ['R-03', 'Liberar una versión defectuosa', 'Media', 'Alto', 'El pipeline bloquea ante cualquier fallo; reversión automática y manual', 'Ejecuciones 49821232713 (bloqueo) y 49827672476 (rollback); reversion-automatica-local.txt', 'Controlado'],
  ['R-04', 'Contraseñas sin cifrar en tránsito si se publica en la red sin HTTPS', 'Media', 'Alto', 'Escucha solo en el equipo local por omisión; en red se exige un proxy con TLS', 'Revisión de la configuración', 'Aceptado con guía'],
  ['R-05', 'Accesos lentos si muchas personas entran al mismo tiempo', 'Baja', 'Medio', 'Documentado; el costo de PBKDF2 solo afecta al inicio de sesión', 'CP-41: hasta 21.0 s con 50 accesos simultáneos en Windows', 'Aceptado'],
  ['R-06', 'Requisitos basados en supuestos sin confirmar con un cliente real', 'Alta', 'Medio', 'Supuestos S-01 a S-10 identificados; guía de entrevista y prueba de usabilidad preparadas', 'Usabilidad comprobada con 5 personas (CP-48); falta confirmar los supuestos con la coordinación', 'Abierto'],
  ['R-07', 'Error, vulnerabilidad o abandono de la biblioteca H2', 'Media', 'Medio', 'Versión fija verificada con SHA-256, sin consola web ni puerto de red; revisión trimestral; SQL común para cambiar de motor', 'verificar-calidad.sh, control 3, y CP-70. Ya ocurrió una vez: DEF-08', 'Controlado'],
].map(objeto(['id', 'riesgo', 'probabilidad', 'impacto', 'mitigacion', 'verificacion', 'estado']));

// Criterios de aceptación: la columna de resultado se calcula en el XLSX con las pruebas citadas.
const aceptacion = [
  ['EA-01', 'RF-01, RF-05', 'Un docente registra una falla nueva con todos los datos', 'Folio único, estado «Registrada» y aviso', 'CP-35'],
  ['EA-02', 'RF-02', 'Otro usuario registra la misma falla del mismo equipo', 'Se muestra la existente y permite vincularse', 'CP-05'],
  ['EA-03', 'RF-03, RF-05', 'El coordinador asigna una solicitud', 'Estado «Asignada» y aviso al solicitante', 'CP-35'],
  ['EA-04', 'RF-07, RN-04', 'El técnico intenta cerrar sin solución', 'El sistema lo impide y pide la solución', 'CP-13'],
  ['EA-05', 'RF-06, RNF-03', 'Un docente abre «Mis solicitudes»', 'Ve solo las suyas, con historial', 'CP-16'],
  ['EA-06', 'RN-03, RF-08', 'Una solicitud Alta lleva 31 minutos hábiles sin asignar', 'El reporte la marca «vencida»', 'CP-18'],
  ['EA-07', 'RF-04, RF-06', 'El técnico pasa a «En atención» con un comentario', 'Queda en el historial y el solicitante lo ve', 'CP-35'],
  ['EA-08', 'RF-09, RNF-03', 'El administrador da de baja a un usuario', 'No puede entrar; su historial se conserva', 'CP-21'],
  ['EA-09', 'RF-08', 'El coordinador exporta un reporte filtrado', 'CSV solo con las filas del filtro', 'CP-40'],
  ['EA-10', 'RNF-01', '50 personas registran y consultan al mismo tiempo', '95 % de las operaciones en 3 s o menos', 'CP-41'],
  ['EA-11', 'RNF-02', '5 personas nuevas registran una solicitud', 'Al menos 4 en menos de 2 min y sin ayuda', 'CP-48'],
].map(objeto(['id', 'requisitos', 'escenario', 'esperado', 'prueba']));

const historias = [
  ['HU-01', 2, 'Como solicitante quiero registrar una falla para que quede un registro único con folio', 'RF-01', 'Alta', 5, 1],
  ['HU-02', 3, 'Como solicitante quiero saber si la falla ya fue reportada para no duplicarla', 'RF-02', 'Alta', 3, 1],
  ['HU-03', 4, 'Como coordinador quiero asignar técnico y prioridad para repartir el trabajo', 'RF-03', 'Alta', 5, 1],
  ['HU-04', 5, 'Como técnico quiero actualizar el avance para que todos conozcan el estado', 'RF-04', 'Alta', 3, 1],
  ['HU-05', 6, 'Como solicitante quiero recibir avisos para enterarme de los cambios', 'RF-05', 'Media', 3, 1],
  ['HU-06', 7, 'Como solicitante quiero consultar el estado y el historial de mis solicitudes', 'RF-06', 'Alta', 3, 2],
  ['HU-07', 8, 'Como técnico quiero cerrar con la solución para dejar constancia', 'RF-07', 'Alta', 3, 1],
  ['HU-08', 9, 'Como coordinador quiero reportes para supervisar la atención', 'RF-08', 'Media', 5, 2],
  ['HU-09', 10, 'Como administrador quiero gestionar usuarios y catálogos para mantenerlos al día', 'RF-09', 'Media', 5, 2],
  ['HU-10', 11, 'Como usuario quiero iniciar sesión para acceder solo a las funciones de mi rol', 'RF-10', 'Alta', 5, 2],
].map(objeto(['id', 'issue', 'historia', 'requisito', 'prioridad', 'puntos', 'iteracion']));

const tareas = [
  ['T-01', 1, 'Pipeline CI/CD con GitHub Actions', 0, 'Terminada'],
  ['T-02', 12, 'Persistencia en archivos y datos semilla', 1, 'Terminada'],
  ['T-03', 13, 'Refactorizar los estados con el patrón State', 3, 'Terminada'],
  ['T-04', 14, 'Prueba de carga y verificación responsiva', 3, 'Terminada'],
  ['T-05', 15, 'Documentación técnica', 4, 'Terminada'],
  ['T-06', 16, 'Manual de usuario', 4, 'Terminada'],
  ['T-07', 17, 'Registro de calidad', 4, 'Terminada'],
  ['T-08', 18, 'Liberación, despliegue y rollback', 4, 'Terminada'],
  ['T-09', 19, 'Video demostrativo', 4, 'Terminada'],
  ['T-10', 20, 'Colaboración en dos proyectos de compañeros', 4, 'Terminada'],
  ['T-11', 44, 'Correcciones de la auditoría de entregables', 4, 'Terminada'],
  ['T-12', 55, 'Versión 1.0.1 con las aportaciones recibidas', 4, 'Terminada'],
  ['MEJ-02', 31, 'Cerrar las demás sesiones al cambiar la contraseña', 4, 'Terminada'],
  ['COL-03', 37, 'Agregar casos de prueba', 4, 'Terminada'],
  ['COL-02', 36, 'Prueba de usabilidad con 5 personas', 4, 'Terminada'],
  ['COL-01', 35, 'Verificar la interfaz en Firefox', 4, 'Terminada'],
  ['MEJ-01', 30, 'Distinguir datos dañados de entradas inválidas', 4, 'Terminada'],
  ['T-13', 63, 'Base de datos relacional y versión 1.1.0', 4, 'Terminada'],
  ['T-14', 64, 'Un diagrama por cada caso de uso', 4, 'Terminada'],
  ['T-15', 68, 'Versión 1.1.1 y verificación de RNF-04 y RNF-05', 4, 'Terminada'],
].map(objeto(['id', 'issue', 'tarea', 'iteracion', 'estado']));

const pendientes = [
  ['MEJ-03', 57, 'Hacer más fácil de encontrar el registro de fallas', 'Media'],
  ['COL-04', 38, 'Buscar solicitudes por folio o texto', 'Media'],
  ['COL-05', 39, 'Revisión de accesibilidad', 'Media'],
  ['COL-06', 40, 'Revisión técnica de un componente', 'Media'],
].map(objeto(['id', 'issue', 'tarea', 'prioridad']));

module.exports = { RAIZ, REPO, VERSION, COMMIT, RUN, requisitos, trazabilidad, casosDeUso, pruebas, resultadosDeCi, pruebasExternas, defectos, cambios, riesgos, aceptacion, historias, tareas, pendientes };
