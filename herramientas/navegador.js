// Utilidades compartidas: arranque de un SIGSOP-Lab temporal y del navegador instalado.
const { spawn } = require('child_process');
const fs = require('fs');
const os = require('os');
const path = require('path');
const puppeteer = require('puppeteer-core');

const SOFTWARE = path.join(__dirname, '..', '03_Software');
const NAVEGADORES = {
  Chrome: [process.env.SIGSOP_CHROME, 'C:/Program Files/Google/Chrome/Application/chrome.exe', '/usr/bin/google-chrome'],
  Edge: [process.env.SIGSOP_EDGE, 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe', '/usr/bin/microsoft-edge'],
  Firefox: [process.env.SIGSOP_FIREFOX, 'C:/Program Files/Mozilla Firefox/firefox.exe', '/usr/bin/firefox'],
};

/** Ruta del navegador instalado o null. */
function rutaNavegador(nombre) {
  return (NAVEGADORES[nombre] || []).find((r) => r && fs.existsSync(r)) || null;
}

async function abrirNavegador(nombre = 'Chrome') {
  const ruta = rutaNavegador(nombre);
  if (!ruta) throw new Error(`${nombre} no está instalado`);
  if (nombre === 'Firefox') return puppeteer.launch({ browser: 'firefox', executablePath: ruta, headless: true });
  return puppeteer.launch({ executablePath: ruta, headless: true, args: ['--hide-scrollbars', '--lang=es-MX'] });
}

/** Inicia el JAR construido con datos semilla limpios; devuelve { url, version, detener }. */
async function iniciarServidor(puerto = 18090) {
  const version = fs.readFileSync(path.join(SOFTWARE, 'VERSION'), 'utf8').trim();
  const jar = path.join(SOFTWARE, 'dist', `sigsop-lab-${version}.jar`);
  if (!fs.existsSync(jar)) throw new Error(`Falta ${jar}: ejecute 03_Software/scripts/construir.sh`);
  const datos = fs.mkdtempSync(path.join(os.tmpdir(), 'sigsop-herramientas-'));
  const proceso = spawn('java', ['-jar', jar, '--config=inexistente.properties'], {
    cwd: datos,
    stdio: 'ignore',
    env: { ...process.env, SIGSOP_SERVIDOR_PUERTO: String(puerto), SIGSOP_DATOS_DIRECTORIO: path.join(datos, 'datos') },
  });
  const url = `http://127.0.0.1:${puerto}`;
  for (let i = 0; i < 60; i++) {
    try {
      const salud = await (await fetch(`${url}/salud`)).json();
      if (salud.version === version) return { url, version, detener: () => proceso.kill() };
    } catch { /* aún no inicia */ }
    await new Promise((r) => setTimeout(r, 500));
  }
  proceso.kill();
  throw new Error('El servidor no inició');
}

async function entrar(pagina, url, usuario, contrasena) {
  await pagina.goto(`${url}/login`, { waitUntil: 'networkidle0' });
  await pagina.type('input[name=usuario]', usuario);
  await pagina.type('input[name=contrasena]', contrasena);
  await Promise.all([pagina.waitForNavigation({ waitUntil: 'networkidle0' }), pagina.click('main button[type=submit], button[type=submit]')]);
  if (pagina.url().includes('/login')) throw new Error(`No se pudo iniciar sesión como ${usuario}`);
}

module.exports = { abrirNavegador, entrar, iniciarServidor, rutaNavegador, SOFTWARE };
