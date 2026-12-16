// CP-42 · RNF-05: las pantallas de RF-01 y RF-06 se usan sin desplazamiento horizontal
// a 360 px y 1366 px. Uso: node verificar-responsivo.js [carpeta-de-evidencias]
const fs = require('fs');
const path = require('path');
const { abrirNavegador, entrar, iniciarServidor, rutaNavegador } = require('./navegador');

const PANTALLAS = [
  ['Inicio de sesión', '/login', false],
  ['Registrar solicitud (RF-01)', '/solicitudes/nueva', true],
  ['Mis solicitudes (RF-06)', '/solicitudes', true],
  ['Detalle e historial (RF-06)', '/solicitudes/SOL-2026-0001', true],
];
const ANCHOS = [360, 1366];

(async () => {
  const salida = path.resolve(process.argv[2] || path.join(__dirname, '..', '05_Pruebas_y_Calidad', 'Evidencias', 'responsivo'));
  fs.mkdirSync(salida, { recursive: true });
  const servidor = await iniciarServidor(18091);
  const lineas = [];
  let fallas = 0;
  try {
    for (const nombre of ['Chrome', 'Edge', 'Firefox']) {
      if (!rutaNavegador(nombre)) {
        lineas.push(`${nombre}\t—\t—\t—\t—\tNO EJECUTADA (no instalado)`);
        continue;
      }
      const navegador = await abrirNavegador(nombre);
      const version = await navegador.version();
      for (const ancho of ANCHOS) {
        const contexto = await navegador.createBrowserContext();
        const pagina = await contexto.newPage();
        await pagina.setViewport({ width: ancho, height: 800, isMobile: ancho < 720, hasTouch: ancho < 720 });
        let dentro = false;
        for (const [titulo, ruta, requiereSesion] of PANTALLAS) {
          if (requiereSesion && !dentro) { await entrar(pagina, servidor.url, 'docente1', 'Usuario2026'); dentro = true; }
          const r = await pagina.goto(servidor.url + ruta, { waitUntil: 'networkidle0' });
          const contenido = await pagina.evaluate(() => Math.max(document.documentElement.scrollWidth, document.body.scrollWidth));
          const bien = r.status() === 200 && contenido <= ancho;
          if (!bien) fallas++;
          lineas.push([version, ancho, titulo, r.status(), contenido, bien ? 'CUMPLE' : 'NO CUMPLE'].join('\t'));
          const archivo = `${nombre}-${ancho}-${ruta.split('/').filter(Boolean).join('-')}.png`.toLowerCase();
          await pagina.screenshot({ path: path.join(salida, archivo), fullPage: ancho === 360 });
        }
        await contexto.close();
      }
      await navegador.close();
    }
  } finally {
    servidor.detener();
  }
  const texto = [`CP-42 · Verificación responsiva RNF-05 · SIGSOP-Lab ${servidor.version} · ${new Date().toISOString()}`,
    'navegador\tancho\tpantalla\tHTTP\tancho del contenido\tresultado', ...lineas, '',
    fallas ? `NO CUMPLE: ${fallas} pantallas con desplazamiento` : 'CUMPLE en los navegadores ejecutados'].join('\n');
  fs.writeFileSync(path.join(salida, 'resultado.txt'), texto + '\n');
  console.log(texto);
  process.exit(fallas ? 1 : 0);
})().catch((e) => { console.error(e); process.exit(2); });
