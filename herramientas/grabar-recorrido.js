// Graba un recorrido real de SIGSOP-Lab manejado con Puppeteer, con rótulos y sin voz.
// La demostración con la voz del estudiante la arma grabar-demostracion.js.
// Uso: node grabar-recorrido.js <sigsop-lab-X.Y.Z.jar> <salida.mp4> <url-ejecución-CI> <url-ejecución-navegadores>
const { execFileSync, spawn } = require('child_process');
const fs = require('fs');
const os = require('os');
const path = require('path');
const { abrirNavegador, rutaNavegador } = require('./navegador');
const puppeteer = require('puppeteer-core');

const [jar, salida, urlCi, urlNavegadores] = process.argv.slice(2);
const ANCHO = 1280;
const ALTO = 640; // más 80 px para el rótulo: 1280 × 720
const PUERTO = 18097;
const URL_BASE = `http://127.0.0.1:${PUERTO}`;
const trabajo = fs.mkdtempSync(path.join(os.tmpdir(), 'sigsop-recorrido-'));
const espera = (ms) => new Promise((r) => setTimeout(r, ms));
const escenas = []; // { rotulo, cuadros: [{ t, archivo }], duracion }

let proceso;
async function iniciar() {
  proceso = spawn('java', ['-jar', path.resolve(jar), '--config=inexistente.properties'], {
    cwd: trabajo, stdio: 'ignore',
    env: { ...process.env, SIGSOP_SERVIDOR_PUERTO: String(PUERTO), SIGSOP_DATOS_DIRECTORIO: 'datos' },
  });
  for (let i = 0; i < 60; i++) {
    try { return await (await fetch(`${URL_BASE}/salud`)).json(); } catch { await espera(500); }
  }
  throw new Error('El servidor no inició');
}
/** Termina el proceso sin aviso, como un corte. */
async function matar() {
  const fin = new Promise((r) => { proceso.once('exit', r); });
  proceso.kill('SIGKILL');
  await fin;
}

/** Graba lo que pasa en la página mientras se ejecuta la acción. */
async function escena(pagina, rotulo, accion, final = 1800) {
  const cdp = await pagina.createCDPSession();
  const cuadros = [];
  const inicio = Date.now();
  const guardar = (datos, t = Date.now() - inicio) => {
    const archivo = path.join(trabajo, `c${escenas.length}-${cuadros.length}.jpg`);
    fs.writeFileSync(archivo, datos);
    cuadros.push({ t, archivo });
  };
  guardar(await pagina.screenshot({ type: 'jpeg', quality: 92 }));
  cdp.on('Page.screencastFrame', (e) => {
    // La hora es la del cuadro, no la de su llegada, que puede retrasarse.
    guardar(Buffer.from(e.data, 'base64'), e.metadata.timestamp * 1000 - inicio);
    cdp.send('Page.screencastFrameAck', { sessionId: e.sessionId }).catch(() => {});
  });
  await cdp.send('Page.startScreencast', { format: 'jpeg', quality: 92, maxWidth: ANCHO, maxHeight: ALTO });
  await accion();
  await espera(final);
  const duracion = Date.now() - inicio;
  await espera(700);
  await cdp.send('Page.stopScreencast');
  cuadros.sort((a, b) => a.t - b.t);
  escenas.push({ rotulo, cuadros, duracion });
  console.log(`${(duracion / 1000).toFixed(1)} s · ${cuadros.length} cuadros · ${rotulo}`);
}

// Puntero visible: la grabación de la página no incluye el del sistema.
async function senalar(p, selector) {
  await p.$eval(selector, (e) => e.scrollIntoView({ block: 'center' }));
  const c = await (await p.$(selector)).boundingBox();
  await p.evaluate((x, y) => {
    let d = document.getElementById('puntero-grabacion');
    if (!d) {
      d = document.createElement('div');
      d.id = 'puntero-grabacion';
      Object.assign(d.style, { position: 'fixed', left: '640px', top: '320px', width: '22px', height: '22px', borderRadius: '50%', background: 'rgba(230,90,30,.55)', border: '2px solid #c2410c', zIndex: 9999, pointerEvents: 'none', transform: 'translate(-50%,-50%)', transition: 'left .45s, top .45s' });
      document.body.appendChild(d);
      d.getBoundingClientRect();
    }
    d.style.left = `${x}px`; d.style.top = `${y}px`;
  }, c.x + Math.min(c.width / 2, 120), c.y + c.height / 2);
  await espera(550);
}
const clic = async (p, s) => { await senalar(p, s); await p.click(s); };
const enviar = async (p, s) => { await senalar(p, s); await Promise.all([p.waitForNavigation({ waitUntil: 'networkidle0' }), p.click(s)]); };
const escribir = async (p, s, texto) => { await clic(p, s); await p.type(s, texto, { delay: 22 }); };
const elegir = async (p, s, v) => { await senalar(p, s); await p.select(s, v); await espera(250); };
const bajar = (p, y) => p.evaluate((v) => window.scrollTo({ top: v, behavior: 'smooth' }), y);

async function entrar(p, usuario, contrasena) {
  await escribir(p, 'input[name=usuario]', usuario);
  await escribir(p, 'input[name=contrasena]', contrasena);
  await enviar(p, 'main button[type=submit], button[type=submit]');
}

/** Une los cuadros con su rótulo y los graba en MP4 con Chrome. */
async function componer(destino) {
  const b = await puppeteer.launch({ executablePath: rutaNavegador('Chrome'), headless: true, protocolTimeout: 0,
    args: ['--allow-file-access-from-files', '--disable-background-timer-throttling', '--disable-renderer-backgrounding'] });
  const p = await b.newPage();
  fs.writeFileSync(destino, '');
  await p.exposeFunction('guardarTrozo', (b64) => fs.appendFileSync(destino, Buffer.from(b64, 'base64')));
  const vacia = path.join(trabajo, 'vacia.html');
  fs.writeFileSync(vacia, '<!DOCTYPE html><html lang="es"><body></body></html>');
  const url = (f) => 'file:///' + f.replace(/\\/g, '/');
  await p.goto(url(vacia));
  const datos = escenas.map((e) => ({ ...e, cuadros: e.cuadros.map((c) => ({ t: c.t, src: url(c.archivo) })) }));
  await p.evaluate(async (lista, W, H) => {
    const c = document.createElement('canvas'); c.width = W; c.height = H + 80;
    const g = c.getContext('2d');
    for (const e of lista) for (const q of e.cuadros) { q.img = new Image(); q.img.src = q.src; await q.img.decode(); }
    const pintar = (e, img) => {
      g.fillStyle = '#fff'; g.fillRect(0, 0, W, H);
      g.drawImage(img, 0, 0, W, H);
      g.fillStyle = '#1f3a5f'; g.fillRect(0, H, W, 80);
      g.fillStyle = '#fff'; g.font = '600 25px "Segoe UI", Arial, sans-serif'; g.textBaseline = 'middle';
      g.fillText(e.rotulo, 32, H + 41, W - 64);
    };
    pintar(lista[0], lista[0].cuadros[0].img);
    const rec = new MediaRecorder(c.captureStream(30), { mimeType: 'video/mp4;codecs=avc1.640028', videoBitsPerSecond: 2500000 });
    const trozos = [];
    rec.ondataavailable = (e) => { if (e.data.size) trozos.push(e.data); };
    const fin = new Promise((r) => { rec.onstop = r; });
    rec.start(1000);
    for (const e of lista) {
      const t0 = performance.now();
      let i = 0;
      while (performance.now() - t0 < e.duracion) {
        while (i + 1 < e.cuadros.length && e.cuadros[i + 1].t <= performance.now() - t0) i++;
        pintar(e, e.cuadros[i].img);
        await new Promise((r) => setTimeout(r, 33));
      }
    }
    rec.stop(); await fin;
    const u = new Uint8Array(await new Blob(trozos).arrayBuffer());
    for (let k = 0; k < u.length; k += 0x60000) {
      let s = '';
      for (let j = k; j < Math.min(k + 0x60000, u.length); j += 0x8000) s += String.fromCharCode.apply(null, u.subarray(j, Math.min(j + 0x8000, k + 0x60000, u.length)));
      await window.guardarTrozo(btoa(s));
    }
  }, datos, ANCHO, ALTO);
  await b.close();
}

module.exports = { iniciar, escena, senalar, clic, enviar, elegir, bajar, espera, escenas, trabajo, URL_BASE, ANCHO, ALTO, terminar: () => proceso && proceso.kill() };

if (require.main === module) (async () => {
  const { version } = await iniciar();
  const navegador = await abrirNavegador('Chrome');
  const nueva = async (ruta) => {
    const p = await (await navegador.createBrowserContext()).newPage();
    await p.setViewport({ width: ANCHO, height: ALTO });
    await p.goto(/^(https?|about):/.test(ruta) ? ruta : URL_BASE + ruta, { waitUntil: 'networkidle2' });
    return p;
  };
  try {
    const docente = await nueva('/login');
    await escena(docente, `SIGSOP-Lab ${version} · Reporte y seguimiento de fallas en laboratorios`, async () => { await bajar(docente, 400); await espera(900); await bajar(docente, 0); await entrar(docente, 'docente1', 'Usuario2026'); }, 1200);
    await docente.goto(`${URL_BASE}/solicitudes/nueva`, { waitUntil: 'networkidle0' });
    await escena(docente, 'Un docente reporta que una computadora no tiene red', async () => {
      await elegir(docente, 'select[name=laboratorio]', '3');
      await elegir(docente, 'select[name=equipo]', '8');
      await elegir(docente, 'select[name=tipoFalla]', '2');
      await escribir(docente, 'textarea[name=descripcion]', 'La computadora no tiene red y hay clase a las 9:00.');
      await clic(docente, 'input[name=impacto][value=si]');
      await enviar(docente, 'form[action="/solicitudes"] button[type=submit]');
    }, 2500);
    const folio = docente.url().match(/SOL-\d{4}-\d{4}/)[0];

    const alumno = await nueva('/login');
    await entrar(alumno, 'alumno1', 'Usuario2026');
    await alumno.goto(`${URL_BASE}/solicitudes/nueva`, { waitUntil: 'networkidle0' });
    await escena(alumno, 'Otra persona reporta la misma falla: el sistema muestra la que ya existe', async () => {
      await elegir(alumno, 'select[name=laboratorio]', '3');
      await elegir(alumno, 'select[name=equipo]', '8');
      await elegir(alumno, 'select[name=tipoFalla]', '2');
      await escribir(alumno, 'textarea[name=descripcion]', 'Sin red en la LR-PC05.');
      await clic(alumno, 'input[name=impacto][value=no]');
      await enviar(alumno, 'form[action="/solicitudes"] button[type=submit]');
    }, 3000);

    const coordinacion = await nueva('/login');
    await entrar(coordinacion, 'coordinacion', 'Coord2026');
    await coordinacion.goto(`${URL_BASE}/solicitudes/${folio}`, { waitUntil: 'networkidle0' });
    await escena(coordinacion, 'La coordinación asigna un técnico; con impacto, la prioridad es Alta', async () => {
      await elegir(coordinacion, '#tecnico', '3');
      await enviar(coordinacion, 'form[action$="/asignar"] button');
    });

    const tecnico = await nueva('/login');
    await entrar(tecnico, 'tecnico1', 'Tecnico2026');
    await tecnico.goto(`${URL_BASE}/solicitudes/${folio}`, { waitUntil: 'networkidle0' });
    tecnico.on('dialog', (d) => d.accept());
    await escena(tecnico, 'El técnico la atiende y la cierra con la solución aplicada', async () => {
      await enviar(tecnico, 'form[action$="/estado"] button');
      await escribir(tecnico, '#solucion', 'Se cambió el cable de red y se comprobó la conexión.');
      await enviar(tecnico, 'form[action$="/cerrar"] button');
    });

    await coordinacion.goto(`${URL_BASE}/reportes`, { waitUntil: 'networkidle0' });
    await escena(coordinacion, 'Los reportes resumen la atención y se exportan a CSV', async () => { await espera(1200); await bajar(coordinacion, 700); }, 2500);

    // Corte real: se mata el proceso y se vuelve a iniciar con la misma base.
    await matar();
    const consulta = `SELECT folio, estado, prioridad, solucion FROM solicitudes WHERE folio = '${folio}'`;
    const resultado = execFileSync('java', ['-Dstdout.encoding=UTF-8', '-Dfile.encoding=UTF-8', '-cp', path.resolve(jar), 'org.h2.tools.Shell',
      '-url', 'jdbc:h2:./datos/sigsop;IFEXISTS=TRUE', '-user', 'sigsop', '-sql', consulta], { cwd: trabajo, encoding: 'utf8' });
    console.log(resultado);
    const consola = await nueva('about:blank');
    await consola.setContent(`<body style="margin:0;background:#0f172a;color:#e2e8f0;font:19px/1.6 Consolas,monospace;padding:40px;white-space:pre-wrap"></body>`);
    const anadir = (t) => consola.evaluate((x) => { document.body.textContent += x; }, t);
    await escena(consola, 'Se corta el proceso de golpe: la información ya está en la base de datos H2', async () => {
      await anadir('$ kill -9 (proceso de SIGSOP-Lab)\n\n'); await espera(1200);
      await anadir(`sql> ${consulta}\n\n`); await espera(900);
      await anadir(resultado);
    }, 3800);
    await iniciar();
    await docente.goto(`${URL_BASE}/login`, { waitUntil: 'networkidle0' });
    await escena(docente, 'Al reiniciar, la solicitud y su historial siguen completos', async () => {
      await entrar(docente, 'docente1', 'Usuario2026');
      await docente.goto(`${URL_BASE}/solicitudes/${folio}`, { waitUntil: 'networkidle0' });
      await espera(1500); await bajar(docente, 250);
    }, 3000);

    const ci = await nueva(urlCi);
    await escena(ci, `GitHub Actions: pruebas, calidad y liberación de la versión ${version}`, () => espera(1500), 3500);
    const compat = await nueva(urlNavegadores);
    await escena(compat, 'La interfaz se comprueba en dos versiones de Chrome, Edge y Firefox', () => espera(1500), 3500);
  } finally {
    await navegador.close().catch(() => {});
    proceso.kill();
  }
  const provisional = path.join(trabajo, 'sin-duracion.mp4');
  await componer(provisional);
  execFileSync(process.execPath, [path.join(__dirname, 'duracion-mp4.js'), provisional, path.resolve(salida)], { stdio: 'inherit' });
  fs.rmSync(trabajo, { recursive: true, force: true });
})().catch((e) => { console.error(e); if (proceso) proceso.kill(); process.exit(1); });
