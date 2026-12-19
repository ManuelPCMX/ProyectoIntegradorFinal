// CP-42 · RNF-05: las pantallas de RF-01 y RF-06 se usan sin desplazamiento horizontal
// a 360 px y 1366 px, y se puede registrar una solicitud y encontrarla en la lista. Uso: node verificar-responsivo.js [carpeta-de-evidencias] [navegador...]
// Si se nombran navegadores, es un error que alguno no esté instalado.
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
const PEDIDOS = process.argv.slice(3);

/** Registra una solicitud con el formulario y devuelve su folio, o null si no se guardó. */
async function registrar(pagina, url, tipoDeFalla) {
  await pagina.goto(`${url}/solicitudes/nueva`, { waitUntil: 'networkidle0' });
  await pagina.select('select[name=laboratorio]', '3');
  await pagina.select('select[name=equipo]', '8');
  await pagina.select('select[name=tipoFalla]', tipoDeFalla);
  await pagina.type('textarea[name=descripcion]', 'Prueba de compatibilidad del navegador.');
  await pagina.click('input[name=impacto][value=no]');
  await Promise.all([pagina.waitForNavigation({ waitUntil: 'networkidle0' }), pagina.click('form[action="/solicitudes"] button[type=submit]')]);
  return (pagina.url().match(/SOL-\d{4}-\d{4}/) || [null])[0];
}

(async () => {
  const salida = path.resolve(process.argv[2] || path.join(__dirname, '..', '05_Pruebas_y_Calidad', 'Evidencias', 'responsivo'));
  fs.mkdirSync(salida, { recursive: true });
  let servidor;
  let producto;
  const lineas = [];
  let fallas = 0;
  try {
    for (const nombre of PEDIDOS.length ? PEDIDOS : ['Chrome', 'Edge', 'Firefox']) {
      if (!rutaNavegador(nombre)) {
        if (PEDIDOS.length) throw new Error(`${nombre} no está instalado`);
        lineas.push(`${nombre}\t—\t—\t—\t—\tNO EJECUTADA (no instalado)`);
        continue;
      }
      servidor = await iniciarServidor(18091);
      producto = servidor.version;
      const navegador = await abrirNavegador(nombre);
      const version = await navegador.version();
      for (const ancho of ANCHOS) {
        const contexto = await navegador.createBrowserContext();
        const pagina = await contexto.newPage();
        // Firefox no admite la emulación de móvil; solo se cambia el ancho de la ventana.
        const movil = ancho < 720 && nombre !== 'Firefox';
        await pagina.setViewport({ width: ancho, height: 800, isMobile: movil, hasTouch: movil });
        let dentro = false;
        for (const [titulo, ruta, requiereSesion] of PANTALLAS) {
          if (requiereSesion && !dentro) { await entrar(pagina, servidor.url, 'docente1', 'Usuario2026'); dentro = true; }
          const r = await pagina.goto(servidor.url + ruta, { waitUntil: 'networkidle0' });
          const contenido = await pagina.evaluate(() => Math.max(document.documentElement.scrollWidth, document.body.scrollWidth));
          const ventana = await pagina.evaluate(() => window.innerWidth);
          const bien = r.status() === 200 && ventana === ancho && contenido <= ancho;
          if (!bien) fallas++;
          lineas.push([version, ancho, titulo, r.status(), contenido, bien ? 'CUMPLE' : 'NO CUMPLE'].join('\t'));
          const archivo = `${nombre}-${ancho}-${ruta.split('/').filter(Boolean).join('-')}.png`.toLowerCase();
          await pagina.screenshot({ path: path.join(salida, archivo), fullPage: ancho === 360 });
        }
        const folio = await registrar(pagina, servidor.url, ancho === 360 ? '3' : '1');
        const contenido = await pagina.evaluate(() => Math.max(document.documentElement.scrollWidth, document.body.scrollWidth));
        const r = await pagina.goto(`${servidor.url}/solicitudes`, { waitUntil: 'networkidle0' });
        const enLista = folio !== null && (await pagina.content()).includes(folio);
        const bien = enLista && contenido <= ancho;
        if (!bien) fallas++;
        lineas.push([version, ancho, `Registrar y consultar ${folio}`, r.status(), contenido, bien ? 'CUMPLE' : 'NO CUMPLE'].join('\t'));
        await contexto.close();
      }
      // En Windows, Chrome puede retener un momento su perfil temporal; no afecta la prueba.
      await navegador.close().catch((e) => console.error(`Aviso al cerrar ${nombre}: ${e.code || e}`));
      servidor.detener();
      servidor = null;
    }
  } finally {
    if (servidor) servidor.detener();
  }
  const texto = [`CP-42 · Verificación responsiva RNF-05 · SIGSOP-Lab ${producto} · ${new Date().toISOString()}`,
    'navegador\tancho\tpantalla\tHTTP\tancho del contenido\tresultado', ...lineas, '',
    fallas ? `NO CUMPLE: ${fallas} comprobaciones con error` : 'CUMPLE en los navegadores ejecutados'].join('\n');
  fs.writeFileSync(path.join(salida, 'resultado.txt'), texto + '\n');
  console.log(texto);
  process.exit(fallas ? 1 : 0);
})().catch((e) => { console.error(e); process.exit(2); });
