// Capturas reales para el manual de usuario, recorriendo el flujo completo con datos ficticios.
const fs = require('fs');
const path = require('path');
const { abrirNavegador, entrar, iniciarServidor } = require('./navegador');

(async () => {
  const salida = path.join(__dirname, '..', '04_Manual_de_Usuario', 'capturas');
  fs.mkdirSync(salida, { recursive: true });
  const servidor = await iniciarServidor(18092);
  const navegador = await abrirNavegador('Chrome');
  const sesion = async (usuario, contrasena, ancho = 1200) => {
    const p = await (await navegador.createBrowserContext()).newPage();
    await p.setViewport({ width: ancho, height: 760, deviceScaleFactor: 1.25, isMobile: ancho < 720 });
    if (usuario) await entrar(p, servidor.url, usuario, contrasena);
    return p;
  };
  const ir = (p, ruta) => p.goto(servidor.url + ruta, { waitUntil: 'networkidle0' });
  const foto = (p, nombre, completa = true) => p.screenshot({ path: path.join(salida, `${nombre}.png`), fullPage: completa });
  const enviar = (p, selector) => Promise.all([p.waitForNavigation({ waitUntil: 'networkidle0' }), p.click(selector)]);
  const llenar = async (p, d) => {
    await p.select('select[name=laboratorio]', d.laboratorio);
    await p.select('select[name=equipo]', d.equipo);
    await p.select('select[name=tipoFalla]', d.tipo);
    await p.$eval('textarea[name=descripcion]', (e, v) => { e.value = v; }, d.descripcion);
    await p.click(`input[name=impacto][value=${d.impacto}]`);
  };
  try {
    let p = await sesion();
    await ir(p, '/login');
    await foto(p, '01-inicio-de-sesion', false);

    const docente = await sesion('docente1', 'Usuario2026');
    await foto(docente, '02-panel-solicitante', false);
    await ir(docente, '/solicitudes/nueva');
    await docente.$eval('form[action="/solicitudes"]', (f) => { f.noValidate = true; });
    await enviar(docente, 'form[action="/solicitudes"] button[type=submit]');
    await foto(docente, '04-errores-de-captura');
    await ir(docente, '/solicitudes/nueva');
    await llenar(docente, { laboratorio: '3', equipo: '8', tipo: '3', descripcion: 'El equipo LR-PC05 no abre el simulador de redes; muestra un error al iniciar.', impacto: 'si' });
    await foto(docente, '03-nueva-solicitud');
    await enviar(docente, 'form[action="/solicitudes"] button[type=submit]');
    await foto(docente, '05-solicitud-registrada');
    const folio = docente.url().match(/SOL-\d{4}-\d{4}/)[0];

    const alumno = await sesion('alumno1', 'Usuario2026');
    await ir(alumno, '/solicitudes/nueva');
    await llenar(alumno, { laboratorio: '3', equipo: '8', tipo: '3', descripcion: 'No abre el simulador en el LR-PC05.', impacto: 'no' });
    await enviar(alumno, 'form[action="/solicitudes"] button[type=submit]');
    await foto(alumno, '06-posible-duplicado');

    const coordinacion = await sesion('coordinacion', 'Coord2026');
    await foto(coordinacion, '07-panel-coordinacion');
    await ir(coordinacion, `/solicitudes/${folio}`);
    await coordinacion.select('#tecnico', '3');
    await foto(coordinacion, '08-asignar');
    await enviar(coordinacion, `form[action$="/asignar"] button`);

    const tecnico = await sesion('tecnico1', 'Tecnico2026');
    await foto(tecnico, '09-panel-tecnico', false);
    await ir(tecnico, `/solicitudes/${folio}`);
    await tecnico.type('#comentarioEstado', 'Reinstalando el simulador.');
    await enviar(tecnico, `form[action$="/estado"] button`);
    await tecnico.type('#solucion', 'Se reinstaló el simulador de redes y se comprobó con una práctica de ejemplo.');
    await foto(tecnico, '10-atender-y-cerrar');
    tecnico.on('dialog', (d) => d.accept());
    await enviar(tecnico, `form[action$="/cerrar"] button`);

    await ir(docente, `/solicitudes/${folio}`);
    await foto(docente, '11-solicitud-cerrada');
    await ir(docente, '/notificaciones');
    await foto(docente, '12-notificaciones', false);

    await ir(coordinacion, '/reportes');
    await foto(coordinacion, '13-reportes');
    const admin = await sesion('admin', 'Admin2026');
    await ir(admin, '/admin/usuarios');
    await foto(admin, '14-usuarios');
    await ir(admin, '/admin/catalogos');
    await foto(admin, '15-catalogos');
    await ir(docente, '/cuenta');
    await foto(docente, '16-mi-cuenta', false);

    p = await sesion('docente1', 'Usuario2026', 360);
    await ir(p, '/solicitudes');
    await foto(p, '17-celular', false);
    await ir(docente, '/reportes');
    await foto(docente, '18-acceso-denegado', false);
    console.log(`Capturas de SIGSOP-Lab ${servidor.version} en ${salida}`);
  } finally {
    await navegador.close();
    servidor.detener();
  }
})().catch((e) => { console.error(e); process.exit(1); });
