// Convierte las fuentes Markdown de los entregables en PDF, con portada, índice y numeración.
// Cada PDF tiene su fuente .md en la misma carpeta. Las tablas {{nombre}} salen de datos-calidad.js.
// Uso: node generar-pdf.js [texto del nombre]   (sin argumentos genera todos)
const fs = require('fs');
const path = require('path');
const { pathToFileURL } = require('url');
const { marked } = require('marked');
const { abrirNavegador } = require('./navegador');
const d = require('./datos-calidad');

const CARPETAS = ['01_Documentacion_Tecnica', '02_Gestion_CI_CD', '04_Manual_de_Usuario', '07_Colaboracion_Tecnica'];
const celda = (v) => String(v ?? '').replace(/\|/g, '\\|').replace(/\n/g, '<br>');
const tabla = (encabezados, filas) => [encabezados, encabezados.map(() => '---'), ...filas].map((f) => `| ${f.map(celda).join(' | ')} |`).join('\n');
const issue = (n) => `[#${n}](${d.REPO}/issues/${n})`;
const enlace = (t) => (t.startsWith('http') ? `[${t.replace(`${d.REPO}/`, '').replace('https://github.com/', '')}](${t})` : t);

const ficha = (r) => `### ${r.id} · ${r.nombre}\n\n${tabla(['Atributo', 'Contenido'], [
  ['Descripción', r.descripcion], ['Origen', r.origen], ['Prioridad', r.prioridad], ['Criterio de aceptación', r.criterio],
  ['Estado', `${r.implementacion} · ${r.verificacion}${r.observacion ? `. ${r.observacion}` : ''}`], ['Pruebas', d.trazabilidad[r.id][3]],
])}`;
const deTipo = (t) => d.requisitos.filter((r) => r.tipo === t).map(ficha).join('\n\n');
const todas = () => [...d.resultadosDeCi(), ...d.pruebasExternas].sort((a, b) => a.id.localeCompare(b.id));

const TABLAS = {
  'requisitos-funcionales': () => deTipo('Funcional'),
  'requisitos-no-funcionales': () => deTipo('No funcional'),
  'reglas-de-negocio': () => deTipo('Regla de negocio'),
  'requisitos-resumen': () => tabla(['ID', 'Nombre', 'Prioridad', 'Implementación', 'Verificación'], d.requisitos.map((r) => [r.id, r.nombre, r.prioridad, r.implementacion, r.verificacion])),
  trazabilidad: () => tabla(['Requisito', 'Caso de uso', 'Diseño', 'Componentes', 'Pruebas'], d.requisitos.map((r) => { const t = d.trazabilidad[r.id]; return [r.id, t[0], t[1], t[2], t[3]]; })),
  'casos-de-uso': () => d.casosDeUso.map((c) => `### ${c.id} · ${c.nombre}\n\n![${c.id} · ${c.nombre}](${diagramaDe(c.id)})\n\n${tabla(['Elemento', 'Contenido'], [
    ['Actores', c.actores], ['Requisitos', c.requisitos], ['Precondiciones', c.pre], ['Flujo principal', c.flujo.map((p, i) => `${i + 1}. ${p}`).join('\n')],
    ['Flujos alternos', c.alternos.join('\n')], ['Postcondiciones', c.post]])}`).join('\n\n'),
  historias: () => tabla(['ID', 'Issue', 'Historia', 'Requisito', 'Puntos', 'Iteración'], d.historias.map((h) => [h.id, issue(h.issue), h.historia, h.requisito, h.puntos, h.iteracion])),
  defectos: () => tabla(['ID', 'Issue', 'Descripción', 'Severidad', 'Solución', 'Estado'], d.defectos.map((x) => [x.id, issue(x.issue), x.descripcion, x.severidad, x.solucion, x.estado])),
  cambios: () => tabla(['ID', 'Cambio', 'Justificación', 'Impacto', 'Estado', 'Referencia'], d.cambios.map((c) => [c.id, c.cambio, c.justificacion, c.impacto, c.estado, enlace(c.referencia)])),
  riesgos: () => tabla(['ID', 'Riesgo', 'Prob.', 'Impacto', 'Mitigación', 'Verificación', 'Estado'], d.riesgos.map((r) => [r.id, r.riesgo, r.probabilidad, r.impacto, r.mitigacion, r.verificacion, r.estado])),
  aceptacion: () => {
    const estado = Object.fromEntries(todas().map((p) => [p.id, p.resultado]));
    return tabla(['ID', 'Escenario', 'Resultado esperado', 'Prueba', 'Resultado'], d.aceptacion.map((a) => [a.id, a.escenario, a.esperado, a.prueba, estado[a.prueba]]));
  },
  resultados: () => tabla(['ID', 'Tipo', 'Caso', 'Estado'], todas().map((p) => [p.id, p.tipo, p.nombre, p.resultado])),
  pendientes: () => tabla(['ID', 'Issue', 'Tarea', 'Prioridad'], d.pendientes.map((p) => [p.id, issue(p.issue), p.tarea, p.prioridad])),
};

/** Ruta, desde Casos_de_Uso.md, del diagrama propio de un caso de uso; falla si no existe. */
function diagramaDe(id) {
  const carpeta = '04_Diseno_de_Software/Diagramas_UML/casos_de_uso';
  const archivo = fs.readdirSync(path.join(d.RAIZ, '01_Documentacion_Tecnica', carpeta)).find((f) => f.startsWith(id.toLowerCase() + '_') && f.endsWith('.png'));
  if (!archivo) throw new Error(`Falta el diagrama de ${id}`);
  return `../${carpeta}/${archivo}`;
}

const ESTILO = `
@page { size: Letter; margin: 22mm 19mm 20mm; }
@page portada { margin: 0; }
@page apaisada { size: Letter landscape; margin: 12mm 14mm 14mm; }
* { box-sizing: border-box; }
html { font: 10.5pt/1.5 "Segoe UI", Arial, sans-serif; color: #1d2733; }
body { margin: 0; }
h1, h2, h3, h4 { color: #1f3a5f; line-height: 1.25; break-after: avoid; }
h2 { font-size: 17pt; margin: 22pt 0 8pt; padding-bottom: 4pt; border-bottom: 1.5pt solid #1f3a5f; }
h3 { font-size: 12.5pt; margin: 16pt 0 6pt; }
h4 { font-size: 11pt; margin: 12pt 0 4pt; }
p { margin: 0 0 7pt; orphans: 3; widows: 3; }
ul, ol { margin: 0 0 8pt; padding-left: 18pt; } li { margin-bottom: 2.5pt; }
a { color: #0b57d0; text-decoration: none; overflow-wrap: anywhere; }
table { width: 100%; border-collapse: collapse; margin: 6pt 0 12pt; font-size: 8.8pt; line-height: 1.4; }
th { background: #1f3a5f; color: #fff; text-align: left; font-weight: 600; }
th, td { padding: 4pt 6pt; vertical-align: top; border-bottom: .6pt solid #d0d7de; overflow-wrap: break-word; }
td:first-child { font-weight: 600; } thead { display: table-header-group; } tr { break-inside: avoid; }
table.corta { break-inside: avoid; } .id { white-space: nowrap; }
tbody tr:nth-child(even) { background: #f6f8fa; }
code { font: 8.8pt Consolas, monospace; background: #eef1f4; padding: 0 2.5pt; border-radius: 2pt; overflow-wrap: anywhere; }
pre { background: #f4f6f8; border-left: 2.5pt solid #1f3a5f; padding: 7pt 9pt; white-space: pre-wrap; break-inside: avoid; margin: 5pt 0 11pt; line-height: 1.4; }
pre code { background: none; padding: 0; font-size: 8.3pt; }
img { display: block; max-width: 100%; max-height: 190mm; margin: 6pt auto; }
p.figura img[src$=".png"] { max-width: 84%; max-height: 165mm; }
section.apaisada { page: apaisada; break-before: page; break-after: page; } section.apaisada h2, section.apaisada h3 { margin-top: 0; } section.apaisada p.figura img { max-width: 100%; max-height: 152mm; }
p.figura { break-inside: avoid; text-align: center; margin: 8pt 0 12pt; font-size: 8.8pt; color: #44505c; }
blockquote { margin: 6pt 0 11pt; padding: 7pt 11pt; background: #fff8e5; border-left: 2.5pt solid #c98a00; break-inside: avoid; } blockquote p:last-child { margin: 0; }
.portada { page: portada; height: 278mm; padding: 34mm 24mm 22mm; display: flex; flex-direction: column; break-after: page; border-left: 9mm solid #1f3a5f; }
.portada .institucion { font-size: 11pt; color: #44505c; } .portada h1 { font-size: 30pt; margin: 48mm 0 6mm; } .portada .sub { font-size: 14pt; color: #44505c; }
.portada dl { margin-top: auto; display: grid; grid-template-columns: 34mm 1fr; gap: 2mm 4mm; font-size: 10.5pt; } .portada dt { color: #44505c; } .portada dd { margin: 0; font-weight: 600; }
.indice { break-after: page; } .indice h2 { margin-top: 0; } .indice ol { list-style: none; padding: 0; } .indice ol.larga { columns: 2; column-gap: 10mm; } .indice li { margin: 0 0 4pt; } .indice li.n3 { padding-left: 14pt; font-size: 9.5pt; } .indice a { color: #1d2733; }
`;

function aHtml(archivo) {
  const crudo = fs.readFileSync(archivo, 'utf8').replace(/\r\n/g, '\n');
  const m = crudo.match(/^---\n([\s\S]*?)\n---\n/);
  if (!m) return null;
  const meta = Object.fromEntries(m[1].split('\n').map((l) => { const i = l.indexOf(':'); return [l.slice(0, i).trim(), l.slice(i + 1).trim()]; }));
  const texto = crudo.slice(m[0].length).replace(/\{\{([\w-]+)\}\}/g, (_, n) => {
    if (!TABLAS[n]) throw new Error(`${archivo}: tabla desconocida ${n}`);
    return TABLAS[n]();
  });
  const titulos = [];
  const vistos = new Map();
  const renderer = new marked.Renderer();
  renderer.heading = (html, nivel) => {
    const plano = html.replace(/<[^>]+>/g, '');
    const base = plano.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
    const n = vistos.get(base) || 0; vistos.set(base, n + 1);
    const id = n ? `${base}-${n}` : base;
    if (nivel === 2 || nivel === 3) titulos.push([nivel, plano, id]);
    return `<h${nivel} id="${id}">${html}</h${nivel}>\n`;
  };
  // Una imagen sola en su párrafo es una figura: el texto alternativo es también el pie.
  // Con el título "apaisada" ocupa una página horizontal junto con su encabezado y el párrafo siguiente.
  let figura = 0;
  renderer.paragraph = (html) => {
    const img = html.trim().match(/^<img src="([^"]+)" alt="([^"]*)"([^>]*)>$/);
    if (!img) return `<p>${html}</p>\n`;
    figura++;
    const svg = img[1].replace(/\.png$/, '.svg');
    if (fs.existsSync(path.resolve(path.dirname(archivo), decodeURI(svg)))) img[1] = svg;
    const ruta = path.resolve(path.dirname(archivo), decodeURI(img[1]));
    if (!fs.existsSync(ruta)) throw new Error(`${archivo}: no existe la imagen ${img[1]}`);
    return `<p class="figura${img[3].includes('title="apaisada"') ? ' ancha' : ''}"><img src="${pathToFileURL(ruta)}" alt="${img[2]}">Figura ${figura}. ${img[2]}</p>\n`;
  };
  // En el PDF los enlaces a archivos del repositorio apuntan a GitHub.
  const carpeta = path.relative(d.RAIZ, path.dirname(archivo)).split(path.sep).join('/');
  renderer.link = (href, titulo, html) => {
    const url = /^(https?:|mailto:|#)/.test(href) ? href : `${d.REPO}/blob/main/${path.posix.normalize(`${carpeta}/${href}`)}`;
    return `<a href="${url}">${html}</a>`;
  };
  // Tablas cortas sin partir y los identificadores (RF-01, CP-35…) siempre en una línea.
  renderer.table = (cabecera, filas) => `<table${(filas.match(/<tr>/g) || []).length <= 8 ? ' class="corta"' : ''}><thead>${cabecera}</thead><tbody>${filas}</tbody></table>\n`;
  const cuerpo = marked.parse(texto, { renderer, gfm: true })
    .replace(/(<h[23] id="[^"]*">[^\n]*<\/h[23]>\n)?<p class="figura ancha">[^\n]*<\/p>\n(<p>[^\n]*<\/p>\n)?/g, (s) => `<section class="apaisada">${s}</section>\n`)
    .replace(/(^|[\s(>;])((?:RF|RNF|RN|DD|CU|CP|HU|EA|OE|DEF|MEJ|COL|CC|SC|R|S|N|C|T)-\d{1,2})(?![\w-])(?![^<]*>)/gm, '$1<span class="id">$2</span>');
  const nivelMaximo = meta.indice === 'secciones' ? 2 : 3;
  const entradas = titulos.filter(([n]) => n <= nivelMaximo);
  const indice = meta.indice === 'no' ? '' : `<nav class="indice"><h2>Contenido</h2><ol${entradas.length > 34 ? ' class="larga"' : ''}>${entradas.map(([n, t, id]) => `<li class="n${n}"><a href="#${id}">${t}</a></li>`).join('')}</ol></nav>`;
  const portada = `<section class="portada"><div class="institucion">Centro Universitario Hidalguense · Ingeniería de Software<br>Proyecto Integrador Final</div>
<h1>${meta.titulo}</h1><div class="sub">${meta.subtitulo || 'SIGSOP-Lab · Gestión de solicitudes de soporte técnico de laboratorios'}</div>
<dl><dt>Autor</dt><dd>José Manuel Carpio Peña</dd><dt>Docente</dt><dd>Erick Renato Vega Ceron</dd><dt>Versión</dt><dd>SIGSOP-Lab ${d.VERSION}</dd><dt>Fecha</dt><dd>18 de diciembre de 2026</dd><dt>Repositorio</dt><dd>${d.REPO.replace('https://', '')}</dd></dl></section>`;
  return { meta, html: `<!doctype html><html lang="es"><head><meta charset="utf-8"><title>${meta.titulo}</title><style>${ESTILO}</style></head><body>${portada}${indice}<main>${cuerpo}</main></body></html>` };
}

function fuentes(dir) {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((e) => {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) return fuentes(p);
    return e.name.endsWith('.md') && fs.readFileSync(p, 'utf8').startsWith('---') ? [p] : [];
  });
}

(async () => {
  const filtro = process.argv[2] || '';
  const cache = path.join(__dirname, '.cache');
  fs.mkdirSync(cache, { recursive: true });
  const navegador = await abrirNavegador('Chrome');
  try {
    for (const archivo of CARPETAS.map((c) => path.join(d.RAIZ, c)).filter(fs.existsSync).flatMap(fuentes).filter((a) => a.includes(filtro))) {
      const doc = aHtml(archivo);
      if (!doc) continue;
      const temporal = path.join(cache, 'documento.html');
      fs.writeFileSync(temporal, doc.html);
      const pagina = await navegador.newPage();
      await pagina.goto(pathToFileURL(temporal).href, { waitUntil: 'networkidle0' });
      const pie = `<div style="font:7.5pt Arial;color:#5b6773;width:100%;padding:0 19mm;display:flex;justify-content:space-between"><span>SIGSOP-Lab ${d.VERSION} · ${doc.meta.titulo}</span><span><span class="pageNumber"></span> / <span class="totalPages"></span></span></div>`;
      await pagina.pdf({ path: archivo.replace(/\.md$/, '.pdf'), preferCSSPageSize: true, printBackground: true, displayHeaderFooter: true, headerTemplate: '<span></span>', footerTemplate: pie, outline: true });
      await pagina.close();
      console.log('PDF', path.relative(d.RAIZ, archivo).replace(/\.md$/, '.pdf'));
    }
  } finally {
    await navegador.close();
  }
})().catch((e) => { console.error(e.message); process.exit(1); });
