// Repite la demostración del estudiante en la versión entregada, al ritmo de su narración,
// y le pone su voz. La pantalla la maneja Puppeteer; la voz sale de la grabación original.
// Uso: node grabar-demostracion.js <sigsop-lab-X.Y.Z.jar> <narración.mp4> <recorrido.mp4> <salida.mp4>
const { execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const puppeteer = require('puppeteer-core');
const { abrirNavegador, rutaNavegador } = require('./navegador');
const g = require('./grabar-recorrido');

const [, narracion, recorrido, salida] = process.argv.slice(2);
const FIN_VOZ = 145.6; // segundo en que termina la narración
const FIN_ESCENAS = 162.6; // dos escenas sin voz después de la narración
const COLA = [43.6, 69.5]; // del recorrido: corte, base de datos, reinicio y GitHub

/** Graba una página entre dos instantes de la narración; «a(t)» espera hasta el segundo t. */
async function tramo(pagina, desde, hasta, accion, rotulo = '') {
  await pagina.bringToFront();
  await g.escena(pagina, rotulo || `${desde} a ${hasta} s`, async () => {
    const inicio = Date.now();
    const a = (t) => g.espera(Math.max(0, (t - desde) * 1000 - (Date.now() - inicio)));
    await accion(async (s) => { await a(s); const r = (Date.now() - inicio) / 1000 + desde - s; if (r > 0.4) console.log(`  retraso de ${r.toFixed(1)} s en ${s}`); if (r > 1.6) throw new Error('La toma se desfasó de la voz; repítala'); });
    if (Date.now() - inicio > (hasta - desde) * 1000 + 300) console.log(`  AVISO: se pasó de ${hasta} s`);
    await a(hasta);
  }, 0);
  Object.assign(g.escenas[g.escenas.length - 1], { desde, texto: rotulo });
}
const escribir = async (p, s, texto, ritmo = 90) => { await g.clic(p, s); await p.type(s, texto, { delay: ritmo }); };

/** Dibuja los cuadros según el reloj de la narración, agrega el final y graba el MP4. */
async function componer(rotulo, destino) {
  const b = await puppeteer.launch({ executablePath: rutaNavegador('Chrome'), headless: true, protocolTimeout: 0,
    args: ['--disable-gpu', '--allow-file-access-from-files', '--autoplay-policy=no-user-gesture-required', '--disable-background-timer-throttling', '--disable-renderer-backgrounding'] });
  const p = await b.newPage();
  fs.writeFileSync(destino, '');
  await p.exposeFunction('guardarTrozo', (b64) => fs.appendFileSync(destino, Buffer.from(b64, 'base64')));
  const vacia = path.join(g.trabajo, 'vacia.html');
  fs.writeFileSync(vacia, '<!DOCTYPE html><html lang="es"><body></body></html>');
  const url = (f) => encodeURI('file:///' + path.resolve(f).replace(/\\/g, '/'));
  await p.goto(url(vacia));
  const cuadros = g.escenas.flatMap((e) => e.cuadros.map((c, i) => ({ t: e.desde + (i ? Math.max(0, c.t / 1000) : 0), src: url(c.archivo), texto: e.texto })));
  await p.evaluate(async (d) => {
    const c = document.createElement('canvas'); c.width = 1280; c.height = 720;
    const x = c.getContext('2d');
    for (const q of d.cuadros) { q.img = new Image(); q.img.src = q.src; await q.img.decode(); }
    const sonido = new AudioContext();
    const mezcla = sonido.createMediaStreamDestination();
    const base = sonido.createConstantSource(); base.offset.value = 0; base.connect(mezcla); base.start();
    const abrir = async (src) => {
      const v = document.createElement('video'); v.src = src; v.preload = 'auto';
      await new Promise((r, n) => { v.onloadeddata = r; v.onerror = () => n(new Error(src)); });
      return v;
    };
    const voz = await abrir(d.narracion); sonido.createMediaElementSource(voz).connect(mezcla);
    const cola = await abrir(d.recorrido); cola.muted = true;
    await new Promise((r) => { cola.onseeked = r; cola.currentTime = d.cola[0]; });
    let i = 0;
    const pintar = (t = voz.currentTime) => {
      while (i + 1 < d.cuadros.length && d.cuadros[i + 1].t <= t) i++;
      x.drawImage(d.cuadros[i].img, 0, 0, 1280, 640);
      x.fillStyle = '#1f3a5f'; x.fillRect(0, 640, 1280, 80);
      x.fillStyle = '#fff'; x.textBaseline = 'middle';
      x.font = '600 25px "Segoe UI", Arial, sans-serif'; x.fillText(d.rotulo[0], 32, 668, 1216);
      x.font = '17px "Segoe UI", Arial, sans-serif'; x.fillText(d.cuadros[i].texto || d.rotulo[1], 32, 699, 1216);
    };
    pintar();
    const flujo = c.captureStream(30); flujo.addTrack(mezcla.stream.getAudioTracks()[0]);
    const rec = new MediaRecorder(flujo, { mimeType: 'video/mp4;codecs=avc1.640028,mp4a.40.2', videoBitsPerSecond: 3500000, audioBitsPerSecond: 128000 });
    const trozos = [];
    rec.ondataavailable = (e) => { if (e.data.size) trozos.push(e.data); };
    const fin = new Promise((r) => { rec.onstop = r; });
    const pausa = () => new Promise((r) => setTimeout(r, 16));
    await sonido.resume();
    rec.start(1000); await voz.play();
    while (voz.currentTime < d.finVoz) { pintar(); await pausa(); }
    voz.pause();
    const t0 = performance.now();
    for (let s = d.finVoz; s < d.finEscenas; s = d.finVoz + (performance.now() - t0) / 1000) { pintar(s); await pausa(); }
    await cola.play();
    while (cola.currentTime < d.cola[1] && !cola.ended) { x.drawImage(cola, 0, 0, 1280, 720); await pausa(); }
    rec.stop(); await fin;
    const u = new Uint8Array(await new Blob(trozos).arrayBuffer());
    for (let k = 0; k < u.length; k += 0x60000) {
      let s = '';
      for (let j = k; j < Math.min(k + 0x60000, u.length); j += 0x8000) s += String.fromCharCode.apply(null, u.subarray(j, Math.min(j + 0x8000, k + 0x60000, u.length)));
      await window.guardarTrozo(btoa(s));
    }
  }, { cuadros, rotulo, narracion: url(narracion), recorrido: url(recorrido), finVoz: FIN_VOZ, finEscenas: FIN_ESCENAS, cola: COLA });
  await b.close().catch(() => {});
}

(async () => {
  const { version } = await g.iniciar();
  const navegador = await abrirNavegador('Chrome');
  const nueva = async () => {
    const p = await (await navegador.createBrowserContext()).newPage();
    await p.setViewport({ width: g.ANCHO, height: g.ALTO });
    p.on('dialog', (d) => d.accept());
    await p.goto(`${g.URL_BASE}/login`, { waitUntil: 'networkidle0' });
    return p;
  };
  const entrar = async (p, usuario, contrasena) => {
    await p.type('input[name=usuario]', usuario); await p.type('input[name=contrasena]', contrasena);
    await Promise.all([p.waitForNavigation({ waitUntil: 'networkidle0' }), p.click('main button[type=submit]')]);
  };
  const REGISTRAR = 'form[action="/solicitudes"] button[type=submit]';
  try {
    const docente = await nueva();
    await tramo(docente, 0, 33.9, async (a) => {
      await a(10.8); await escribir(docente, 'input[name=usuario]', 'docente1', 150);
      await a(14); await escribir(docente, 'input[name=contrasena]', 'Usuario2026');
      await a(16.8); await g.enviar(docente, 'main button[type=submit]');
      await a(18.8); await g.enviar(docente, 'main a[href="/solicitudes/nueva"]');
      await a(21.8); await g.elegir(docente, 'select[name=laboratorio]', '3');
      await a(23.8); await g.elegir(docente, 'select[name=equipo]', '8');
      await a(26.8); await g.elegir(docente, 'select[name=tipoFalla]', '2');
      await a(28); await escribir(docente, 'textarea[name=descripcion]', 'no hay internet', 70);
      await a(29.8); await g.clic(docente, 'input[name=impacto][value=si]');
      await a(30.5); await g.enviar(docente, REGISTRAR);
    });
    const folio = docente.url().match(/SOL-\d{4}-\d{4}/)[0];

    const alumno = await nueva();
    await tramo(alumno, 33.9, 82.6, async (a) => {
      await a(34.5); await escribir(alumno, 'input[name=usuario]', 'alumno1', 100);
      await a(36.5); await escribir(alumno, 'input[name=contrasena]', 'Usuario2026', 80);
      await a(38.5); await g.enviar(alumno, 'main button[type=submit]');
      await a(39.8); await g.enviar(alumno, 'main a[href="/solicitudes/nueva"]');
      await a(41.6); await g.elegir(alumno, 'select[name=laboratorio]', '3');
      await a(43); await g.elegir(alumno, 'select[name=equipo]', '8');
      await a(44.8); await escribir(alumno, 'textarea[name=descripcion]', 'sin red');
      await a(46.8); await g.clic(alumno, 'input[name=impacto][value=si]');
      await a(48.8); await g.enviar(alumno, REGISTRAR); // faltan el tipo y parte de la descripción
      await a(63.3); await g.elegir(alumno, 'select[name=tipoFalla]', '2');
      await a(67.6); await g.clic(alumno, 'textarea[name=descripcion]');
      await alumno.keyboard.press('End'); await alumno.keyboard.type(' en el equipo', { delay: 80 });
      await a(69.9); await g.enviar(alumno, REGISTRAR);
      await a(77.5); await g.senalar(alumno, 'form[action$="/vincular"] button');
      await a(78.9); await g.enviar(alumno, 'form[action$="/vincular"] button');
    });

    const coordinacion = await nueva();
    await entrar(coordinacion, 'coordinacion', 'Coord2026');
    await coordinacion.goto(`${g.URL_BASE}/solicitudes/${folio}`, { waitUntil: 'networkidle0' });
    await tramo(coordinacion, 82.6, 108.8, async (a) => {
      await a(85); await g.bajar(coordinacion, 600);
      await a(87.7); await g.elegir(coordinacion, '#tecnico', '3');
      await a(92); await g.bajar(coordinacion, 0);
      await a(94.2); await g.bajar(coordinacion, 600);
      await a(96.3); await g.bajar(coordinacion, 150);
      await a(104); await g.enviar(coordinacion, 'form[action$="/asignar"] button');
      await a(106); await g.enviar(coordinacion, 'header a[href="/solicitudes"]');
      await a(107.4); await g.bajar(coordinacion, 200);
    });

    const tecnico = await nueva();
    await entrar(tecnico, 'tecnico1', 'Tecnico2026');
    await tramo(tecnico, 108.8, 127.3, async (a) => {
      await a(113.4); await g.enviar(tecnico, `main a[href="/solicitudes/${folio}"]`);
      await a(116.8); await g.bajar(tecnico, 600);
      await a(118.6); await escribir(tecnico, '#solucion', 'se reconecto la red', 150);
      await a(123.3); await g.enviar(tecnico, 'form[action$="/cerrar"] button');
    });

    await docente.goto(`${g.URL_BASE}/notificaciones`, { waitUntil: 'networkidle0' });
    await tramo(docente, 127.3, 133, async (a) => {
      await a(130); await g.bajar(docente, 250);
      await a(132); await g.bajar(docente, 0);
    });

    await coordinacion.goto(`${g.URL_BASE}/solicitudes`, { waitUntil: 'networkidle0' });
    await tramo(coordinacion, 133, FIN_VOZ, async (a) => {
      await a(134.8); await g.enviar(coordinacion, 'header a[href="/reportes"]');
      await a(137.7); await g.bajar(coordinacion, 300);
      await a(139.8); await g.bajar(coordinacion, 550);
      await a(142); await g.bajar(coordinacion, 1200);
    });

    await tramo(coordinacion, FIN_VOZ, 153.8, async (a) => {
      await g.bajar(coordinacion, 0);
      await a(146.8); await g.elegir(coordinacion, '#laboratorio', '3');
      await a(148.3); await g.enviar(coordinacion, 'form[action="/reportes"] button[type=submit]');
      await a(150.6); await g.senalar(coordinacion, 'a[href^="/reportes/exportar.csv"]');
    }, 'El reporte se filtra por laboratorio y se puede exportar a CSV');

    const admin = await nueva();
    await entrar(admin, 'admin', 'Admin2026');
    await admin.goto(`${g.URL_BASE}/admin/usuarios`, { waitUntil: 'networkidle0' });
    await tramo(admin, 153.8, FIN_ESCENAS, async (a) => {
      await a(155.4); await g.bajar(admin, 450);
      await a(157.4); await g.enviar(admin, 'header a[href="/admin/catalogos"]');
      await a(160); await g.bajar(admin, 450);
    }, 'La administración da de alta usuarios y mantiene los catálogos de laboratorios y equipos');
  } finally {
    await navegador.close().catch(() => {});
    g.terminar();
  }
  const provisional = path.join(g.trabajo, 'sin-duracion.mp4');
  await componer([`SIGSOP-Lab ${version}, la versión entregada`, 'Voz del estudiante. El recorrido original se repite en esta versión con un programa.'], provisional);
  execFileSync(process.execPath, [path.join(__dirname, 'duracion-mp4.js'), provisional, path.resolve(salida)], { stdio: 'inherit' });
  fs.rmSync(g.trabajo, { recursive: true, force: true });
})().catch((e) => { console.error(e); g.terminar(); process.exit(1); });
