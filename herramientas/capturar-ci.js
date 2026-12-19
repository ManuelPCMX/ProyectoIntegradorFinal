// Captura las páginas públicas de GitHub (sin iniciar sesión) que evidencian el ciclo CI/CD.
const path = require('path');
const { abrirNavegador } = require('./navegador');

const REPO = 'https://github.com/ManuelPCMX/ProyectoIntegradorFinal';
const PAGINAS = [
  ['01-liberacion-bloqueada', '/actions/runs/49821232713'],
  ['02-correccion-exitosa', '/actions/runs/49821747220'],
  ['03-liberacion-v1.0.0', '/actions/runs/49827124020'],
  ['04-rollback', '/actions/runs/49827672476'],
  ['05-release-v1.0.0', '/releases/tag/v1.0.0'],
  ['06-revision-pr-28', '/pull/28'],
  ['07-liberacion-v1.0.1', '/actions/runs/50124158939'],
  ['08-release-v1.0.1', '/releases/tag/v1.0.1'],
  ['09-rollback-v1.0.1', '/actions/runs/50124722529'],
  ['10-liberacion-v1.1.0', '/actions/runs/50357328439'],
  ['11-release-v1.1.0', '/releases/tag/v1.1.0'],
  ['12-rollback-v1.1.0', '/actions/runs/50358144081'],
  ['13-liberacion-v1.1.1', '/actions/runs/50447279868'],
  ['14-release-v1.1.1', '/releases/tag/v1.1.1'],
  ['15-rollback-v1.1.1', '/actions/runs/50447936507'],
  ['16-navegadores-v1.1.1', '/actions/runs/50446663431'],
  ['17-continuidad-v1.1.1', '/actions/runs/50447933097'],
  ['18-mes-simulado-v1.1.1', '/actions/runs/50452043825'],
];
// Uso: node capturar-ci.js [texto]. Si se indica, solo captura las páginas cuyo nombre lo contiene.
const filtro = process.argv[2] || '';
(async () => {
  const navegador = await abrirNavegador('Chrome');
  const pagina = await navegador.newPage();
  await pagina.setViewport({ width: 1300, height: 1000 });
  for (const [nombre, ruta] of PAGINAS.filter(([n]) => n.includes(filtro))) {
    const r = await pagina.goto(REPO + ruta, { waitUntil: 'networkidle2', timeout: 60000 });
    await new Promise((ok) => setTimeout(ok, 2500));
    if (ruta.includes('/pull/')) await pagina.evaluate(() => [...document.querySelectorAll('h2')].find((h) => h.textContent.includes('Revisión técnica'))?.scrollIntoView());
    await pagina.screenshot({ path: path.join(__dirname, '..', '02_Gestion_CI_CD', 'Evidencias_de_Ejecucion', `${nombre}.png`) });
    console.log(r.status(), nombre);
  }
  await navegador.close();
})().catch((e) => { console.error(e); process.exit(1); });
