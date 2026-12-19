// Genera 05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx y 03_Ingenieria_de_Requisitos/Backlog.xlsx
// a partir de datos-calidad.js y del TSV de resultados del pipeline.
// Uso: node generar-registro-calidad.js   (después, abrir en Excel recalcula las fórmulas)
const path = require('path');
const ExcelJS = require('exceljs');
const d = require('./datos-calidad');

const AZUL = 'FF1F3A5F';
const FUENTE = 'Arial';
const borde = { style: 'thin', color: { argb: 'FFD0D7DE' } };
const TONOS = {
  verde: ['FFE3F4E8', 'FF1B5E34'], ambar: ['FFFFF3D6', 'FF7A4B00'], rojo: ['FFFBE3E1', 'FF8C1D18'], gris: ['FFEDEFF2', 'FF44505C'],
};
const COLOR_DE = {
  Aprobada: 'verde', Verificado: 'verde', Implementado: 'verde', Cerrado: 'verde', Controlado: 'verde', Terminada: 'verde', Aceptado: 'verde',
  Parcial: 'ambar', Abierto: 'ambar', Pospuesto: 'ambar', Pendiente: 'ambar', 'Aceptado con guía': 'ambar',
  'No ejecutada': 'gris', 'No verificado': 'gris', Fallida: 'rojo', 'No aceptado': 'rojo',
};

function libro(titulo) {
  const wb = new ExcelJS.Workbook();
  wb.title = titulo;
  wb.creator = 'SIGSOP-Lab';
  wb.calcProperties.fullCalcOnLoad = true;
  return wb;
}

/** Crea una hoja con título, nota, encabezados, filas, filtro y paneles fijos. Los datos empiezan en la fila 5. */
function hoja(wb, nombre, titulo, nota, columnas, filas) {
  const ws = wb.addWorksheet(nombre, {
    views: [{ state: 'frozen', xSplit: 1, ySplit: 4, showGridLines: false }],
    pageSetup: { orientation: 'landscape', paperSize: 1, fitToPage: true, fitToWidth: 1, fitToHeight: 0, printTitlesRow: '4:4' },
  });
  ws.columns = columnas.map(([, ancho]) => ({ width: ancho }));
  ws.mergeCells(1, 1, 1, columnas.length);
  ws.getCell(1, 1).value = titulo;
  ws.getCell(1, 1).font = { name: FUENTE, size: 14, bold: true, color: { argb: AZUL } };
  ws.getRow(1).height = 24;
  ws.mergeCells(2, 1, 2, columnas.length);
  ws.getCell(2, 1).value = nota;
  ws.getCell(2, 1).font = { name: FUENTE, size: 9, color: { argb: 'FF44505C' } };
  ws.getCell(2, 1).alignment = { wrapText: true, vertical: 'top' };
  const anchoTotal = columnas.reduce((t, c) => t + c[1], 0);
  ws.getRow(2).height = 13 * Math.ceil(nota.length / (anchoTotal * 1.05)) + 4;
  const encabezado = ws.getRow(4);
  columnas.forEach(([texto], i) => {
    const c = encabezado.getCell(i + 1);
    c.value = texto;
    c.font = { name: FUENTE, size: 10, bold: true, color: { argb: 'FFFFFFFF' } };
    c.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: AZUL } };
    c.alignment = { wrapText: true, vertical: 'middle' };
  });
  encabezado.height = 30;
  filas.forEach((fila, n) => {
    const r = ws.getRow(5 + n);
    let lineas = 1;
    fila.forEach((valor, i) => {
      const c = r.getCell(i + 1);
      c.value = valor;
      const texto = textoDe(valor);
      c.font = { name: FUENTE, size: 9, bold: i === 0 };
      c.alignment = { wrapText: true, vertical: 'top' };
      c.border = { bottom: borde };
      if (valor && valor.hyperlink) c.font = { name: FUENTE, size: 9, underline: true, color: { argb: 'FF0B57D0' } };
      tono(c, texto);
      const ancho = columnas[i][1] * 1.02;
      lineas = Math.max(lineas, texto.split('\n').reduce((t, l) => t + Math.max(1, Math.ceil(l.length / ancho)), 0));
    });
    r.height = Math.min(400, 12.5 * lineas + 5);
  });
  if (filas.length) ws.autoFilter = { from: { row: 4, column: 1 }, to: { row: 4 + filas.length, column: columnas.length } };
  return ws;
}

function textoDe(v) {
  if (v == null) return '';
  if (typeof v === 'object') return String(v.text ?? v.result ?? '');
  return String(v);
}

function tono(celda, texto) {
  const t = TONOS[COLOR_DE[texto]];
  if (!t) return;
  celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: t[0] } };
  celda.font = { name: FUENTE, size: 9, bold: true, color: { argb: t[1] } };
}

const enlace = (texto, url) => ({ text: texto, hyperlink: url });
const issue = (n) => enlace(`#${n}`, `${d.REPO}/issues/${n}`);
const run = (n) => enlace(`Ejecución ${n}`, `${d.REPO}/actions/runs/${n}`);
const referencia = (t) => (t.startsWith('http') ? enlace(t.replace(`${d.REPO}/`, ''), t) : t);
const f = (formula, result) => ({ formula, result });

const resultados = d.resultadosDeCi();
const todas = [
  ...resultados.map((r) => ({ ...r, evidencia: 'Evidencias/resultados-pruebas-v1.1.1-ci.txt', detalle: `Cumple lo esperado (${r.ms} ms)`, modo: 'Automática' })),
  ...d.pruebasExternas,
].sort((a, b) => a.id.localeCompare(b.id));
const estadoDe = Object.fromEntries(todas.map((p) => [p.id, p.resultado]));
const requisitosDe = (cp) => Object.entries(d.trazabilidad).filter(([, t]) => t[3].split(', ').includes(cp)).map(([r]) => r).join(', ') || 'Calidad interna';

function registro() {
  const wb = libro('Registro de calidad de SIGSOP-Lab');
  const V = `SIGSOP-Lab ${d.VERSION} (commit ${d.COMMIT}), 18/12/2026.`;

  hoja(wb, '1 Requisitos', 'Requisitos', `${V} Estado de implementación y de verificación de cada requisito. «Verificado» exige una prueba aprobada que cubra todo el criterio.`,
    [['ID', 9], ['Tipo', 13], ['Nombre', 20], ['Descripción', 42], ['Origen', 15], ['Prioridad', 10], ['Criterio de aceptación', 46], ['Implementación', 15], ['Verificación', 14], ['Observaciones', 34]],
    d.requisitos.map((r) => [r.id, r.tipo, r.nombre, r.descripcion, r.origen, r.prioridad, r.criterio, r.implementacion, r.verificacion, r.observacion]));
  const finReq = 4 + d.requisitos.length;

  hoja(wb, '2 Trazabilidad', 'Matriz de trazabilidad', 'Requisito ↔ caso de uso ↔ diseño ↔ componentes ↔ implementación ↔ pruebas. La última columna se calcula: «Sí» si la fila tiene diseño, componente, implementación y prueba.',
    [['Requisito', 11], ['Nombre', 24], ['Caso de uso', 13], ['Diseño', 28], ['Componentes', 42], ['Implementación (issue / PR)', 22], ['Casos de prueba', 34], ['¿Trazado?', 11]],
    d.requisitos.map((r, i) => {
      const [cu, dis, comp, cps, ref] = d.trazabilidad[r.id];
      const n = 5 + i;
      return [r.id, r.nombre, cu, dis, comp, ref, cps, f(`IF(COUNTBLANK(D${n}:G${n})=0,"Sí","No")`, 'Sí')];
    }));

  hoja(wb, '3 Casos de uso', 'Casos de uso', 'Especificación resumida. El diagrama y la especificación completa están en Casos_de_Uso.pdf.',
    [['ID', 8], ['Nombre', 20], ['Actores', 22], ['Requisitos', 14], ['Precondiciones', 28], ['Flujo principal', 60], ['Flujos alternos', 52], ['Postcondiciones', 32]],
    d.casosDeUso.map((c) => [c.id, c.nombre, c.actores, c.requisitos, c.pre, c.flujo.map((p, i) => `${i + 1}. ${p}`).join('\n'), c.alternos.join('\n'), c.post]));

  hoja(wb, '4 Casos de prueba', 'Casos de prueba', 'Diseño de las pruebas. Los casos automatizados están en 03_Software/tests/java/sigsop/pruebas.',
    [['ID', 8], ['Tipo', 14], ['Caso', 46], ['Requisitos', 18], ['Entradas', 38], ['Procedimiento', 38], ['Resultado esperado', 40], ['Modo', 13]],
    todas.map((p) => [p.id, p.tipo, p.nombre, requisitosDe(p.id), ...d.pruebas[p.id], p.modo]));

  hoja(wb, '5 Resultados', 'Resultados de las pruebas', `${V} Los automáticos provienen del pipeline (ejecución ${d.RUN.liberacion}). Las pruebas no ejecutadas se declaran como tales.`,
    [['ID', 8], ['Caso', 50], ['Estado', 14], ['Resultado obtenido', 46], ['Evidencia', 48]],
    todas.map((p) => [p.id, p.nombre, p.resultado, p.detalle, referencia(p.evidencia)]));
  const finRes = 4 + todas.length;

  const filasAuto = [
    ['Construcción', 'Compilación con -Xlint:all -Werror en JDK 17 y 21', 'scripts/construir.sh', 'Cada push a main, PR y etiqueta', run(d.RUN.liberacion), 'Aprobada'],
    ['Pruebas', `${resultados.length} casos unitarios, de integración, funcionales, de seguridad y de aceptación`, 'scripts/probar.sh', 'Cada push a main, PR y etiqueta', run(d.RUN.liberacion), 'Aprobada'],
    ['Carga', 'CP-41: 50 usuarios concurrentes', 'scripts/prueba-carga.sh', 'Cada push a main, PR y etiqueta', run(d.RUN.liberacion), 'Aprobada'],
    ['Calidad', 'Lint, doclint, búsqueda de secretos, dependencias y métricas', 'scripts/verificar-calidad.sh', 'Cada push a main, PR y etiqueta', run(d.RUN.liberacion), 'Aprobada'],
    ['CodeQL', 'Análisis estático de seguridad y calidad', '.github/workflows/ci-cd.yml', 'Cada push a main, PR y etiqueta', run(d.RUN.liberacion), 'Aprobada'],
    ['Despliegue', 'CP-44: paquete liberado, salud y prueba de humo', 'scripts/desplegar.sh --humo', 'Cada etiqueta vX.Y.Z', run(d.RUN.liberacion), 'Aprobada'],
    ['Rollback', 'CP-45: 1.1.1 a 1.0.1', 'scripts/revertir.sh', 'A petición (desplegar.yml)', run(d.RUN.rollback), 'Aprobada'],
    ['Navegadores', 'CP-42: dos versiones de Chrome, Edge y Firefox', 'herramientas/verificar-responsivo.js', 'Cada PR que cambia el producto', run(d.RUN.navegadores), 'Aprobada'],
    ['Continuidad', 'CP-70: falla provocada y mantenimiento, 60 minutos', 'scripts/ensayo-continuidad.sh', 'A petición; la versión de 3 minutos, en cada push a main, PR y etiqueta', run(d.RUN.continuidad), 'Aprobada'],
    ['Mes simulado', 'CP-49: un mes con incidentes supuestos', 'scripts/simular-mes.sh', 'A petición', run(d.RUN.mes), 'Aprobada'],
    ['Bloqueo controlado', 'La etiqueta v0.9.0-rc.1 contenía DEF-05: CP-46 falló y no se empaquetó ni se liberó', 'scripts/probar.sh', 'Evidencia de fallo', run(d.RUN.bloqueo), 'Fallida'],
    ['Corrección', 'La misma suite después de corregir DEF-05', 'scripts/probar.sh', 'Evidencia de corrección', run(d.RUN.correccion), 'Aprobada'],
  ];
  hoja(wb, '6 Automatización', 'Pruebas automatizadas y ejecuciones de CI/CD', 'El fallo de «Bloqueo controlado» es real e intencional: demuestra que una versión defectuosa no se libera.',
    [['Control', 20], ['Qué comprueba', 56], ['Script', 34], ['Cuándo se ejecuta', 32], ['Ejecución', 24], ['Estado', 13]], filasAuto);

  hoja(wb, '7 Defectos', 'Defectos y limitaciones conocidas', 'Severidad: Crítica (impide el uso o expone datos sin alternativa), Alta, Media o Baja. DEF-05 se corrigió antes de liberar.',
    [['ID', 9], ['Issue', 8], ['Tipo', 14], ['Descripción', 46], ['Severidad', 11], ['Detectado por', 34], ['Solución', 36], ['Prueba posterior', 32], ['Estado', 11]],
    d.defectos.map((x) => [x.id, issue(x.issue), x.tipo, x.descripcion, x.severidad, x.deteccion, x.solucion, x.verificacion, x.estado]));
  const finDef = 4 + d.defectos.length;

  hoja(wb, '8 Cambios', 'Gestión de cambios', 'Cambios evaluados durante el proyecto, con su justificación, impacto y referencia.',
    [['ID', 8], ['Cambio', 40], ['Justificación', 42], ['Impacto', 48], ['Estado', 14], ['Referencia', 28]],
    d.cambios.map((c) => [c.id, c.cambio, c.justificacion, c.impacto, c.estado, referencia(c.referencia)]));

  hoja(wb, '9 Riesgos técnicos', 'Riesgos técnicos', 'Probabilidad e impacto estimados por el autor. La verificación cita pruebas o ejecuciones reales.',
    [['ID', 8], ['Riesgo', 42], ['Probabilidad', 12], ['Impacto', 10], ['Mitigación', 46], ['Verificación', 42], ['Estado', 16]],
    d.riesgos.map((r) => [r.id, r.riesgo, r.probabilidad, r.impacto, r.mitigacion, r.verificacion, r.estado]));

  const aceptar = { Aprobada: 'Aceptado', 'No ejecutada': 'Pendiente', Parcial: 'Pendiente', Fallida: 'No aceptado' };
  hoja(wb, '10 Aceptación', 'Aceptación', 'El resultado se calcula con el estado de la prueba citada en «5 Resultados». Es una aceptación técnica del autor, más la prueba de usabilidad con 5 personas (CP-48).',
    [['ID', 8], ['Requisitos', 16], ['Escenario', 46], ['Resultado esperado', 44], ['Prueba', 10], ['Estado de la prueba', 14], ['Aceptación', 14]],
    d.aceptacion.map((a, i) => {
      const n = 5 + i;
      const est = estadoDe[a.prueba];
      return [a.id, a.requisitos, a.escenario, a.esperado, a.prueba,
        f(`INDEX('5 Resultados'!$C$5:$C$${finRes},MATCH(E${n},'5 Resultados'!$A$5:$A$${finRes},0))`, est),
        f(`IF(F${n}="Aprobada","Aceptado",IF(F${n}="Fallida","No aceptado","Pendiente"))`, aceptar[est])];
    }));

  // ---------------------------------------------------------------- indicadores
  const REQ = (col) => `'1 Requisitos'!$${col}$5:$${col}$${finReq}`;
  const RES = `'5 Resultados'!$C$5:$C$${finRes}`;
  const DEF = (col) => `'7 Defectos'!$${col}$5:$${col}$${finDef}`;
  const cuenta = (lista, p) => lista.filter(p).length;
  const rf = d.requisitos.filter((r) => r.tipo === 'Funcional');
  const rnf = d.requisitos.filter((r) => r.tipo === 'No funcional');
  const ejecutadas = cuenta(todas, (p) => p.resultado !== 'No ejecutada');
  const aprobadas = cuenta(todas, (p) => p.resultado === 'Aprobada');
  const indicadores = [
    ['Implementación funcional', 'RF implementados ÷ RF totales', f(`COUNTIFS(${REQ('B')},"Funcional",${REQ('H')},"Implementado")`, cuenta(rf, (r) => r.implementacion === 'Implementado')), f(`COUNTIF(${REQ('B')},"Funcional")`, rf.length), 1, 'Los 10 requisitos funcionales están en la versión 1.1.1. RF-05 y RF-08 se entregan con el alcance definido en CC-02 y CC-03.'],
    ['Cobertura de trazabilidad', 'Requisitos y reglas trazados ÷ totales', f(`COUNTIF('2 Trazabilidad'!$H$5:$H$${finReq},"Sí")`, d.requisitos.length), f(`COUNTA('2 Trazabilidad'!$A$5:$A$${finReq})`, d.requisitos.length), 1, 'Cada requisito tiene diseño, componente, implementación y caso de prueba. Que un caso exista no significa que se haya ejecutado.'],
    ['Ejecución de pruebas', 'Pruebas ejecutadas ÷ planeadas', f(`COUNTA(${RES})-COUNTIF(${RES},"No ejecutada")`, ejecutadas), f(`COUNTA(${RES})`, todas.length), 0.95, 'Se ejecutaron todas. CP-49 es una simulación.'],
    ['Aprobación de pruebas', 'Pruebas aprobadas ÷ ejecutadas', f(`COUNTIF(${RES},"Aprobada")`, aprobadas), f('C7', ejecutadas), 0.95, 'Ninguna falló con la versión vigente.'],
    ['Verificación no funcional', 'RNF verificados ÷ RNF totales', f(`COUNTIFS(${REQ('B')},"No funcional",${REQ('I')},"Verificado")`, cuenta(rnf, (r) => r.verificacion === 'Verificado')), f(`COUNTIF(${REQ('B')},"No funcional")`, rnf.length), 0.8, 'Los cinco están verificados. La disponibilidad lo está por simulación: el mes y sus incidentes son supuestos.'],
  ];
  const ws = hoja(wb, '11 Indicadores', 'Indicadores de calidad', 'Todas las cifras son fórmulas sobre las hojas anteriores. Si el denominador es 0, el resultado es «No aplica». Las metas (azul) son decisión del autor y se pueden editar.',
    [['Indicador', 28], ['Fórmula', 34], ['Numerador', 12], ['Denominador', 13], ['Resultado', 12], ['Meta', 10], ['Cumple', 11], ['Interpretación', 70]],
    indicadores.map(([nombre, formula, num, den, meta, texto], i) => {
      const n = 5 + i;
      const r = den.result === 0 ? 'No aplica' : num.result / den.result;
      return [nombre, formula, num, den, f(`IF(D${n}=0,"No aplica",C${n}/D${n})`, r), meta, f(`IF(D${n}=0,"No aplica",IF(E${n}>=F${n},"Sí","No"))`, r >= meta ? 'Sí' : 'No'), texto];
    }));
  const criticos = 5 + indicadores.length;
  const filaCriticos = ws.getRow(criticos);
  ['Defectos críticos pendientes', 'Severidad Crítica y estado Abierto', f(`COUNTIFS(${DEF('E')},"Crítica",${DEF('I')},"Abierto")`, 0), 'No aplica', f(`C${criticos}`, 0), 0, f(`IF(E${criticos}<=F${criticos},"Sí","No")`, 'Sí'), 'No es un cociente, por eso no tiene denominador. Hubo uno, DEF-08, corregido en la 1.1.1.']
    .forEach((v, i) => { const c = filaCriticos.getCell(i + 1); c.value = v; c.font = { name: FUENTE, size: 9, bold: i === 0 }; c.alignment = { wrapText: true, vertical: 'top' }; c.border = { bottom: borde }; });
  filaCriticos.height = 30;
  for (let n = 5; n <= criticos; n++) {
    ws.getRow(n).height = 32;
    if (n < criticos) { ws.getCell(`E${n}`).numFmt = '0.0%'; ws.getCell(`F${n}`).numFmt = '0.0%'; }
    ws.getCell(`E${n}`).font = { name: FUENTE, size: 11, bold: true };
    ws.getCell(`F${n}`).font = { name: FUENTE, size: 9, color: { argb: 'FF0000FF' } };
    ['C', 'D', 'E', 'F', 'G'].forEach((c) => { ws.getCell(`${c}${n}`).alignment = { horizontal: 'center', vertical: 'top' }; });
  }
  ws.autoFilter = undefined;
  ws.addConditionalFormatting({ ref: `G5:G${criticos}`, rules: [
    { type: 'containsText', operator: 'containsText', text: 'Sí', priority: 1, style: { font: { bold: true, color: { argb: TONOS.verde[1] } }, fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: TONOS.verde[0] } } } },
    { type: 'containsText', operator: 'containsText', text: 'No', priority: 2, style: { font: { bold: true, color: { argb: TONOS.rojo[1] } }, fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: TONOS.rojo[0] } } } },
  ] });
  return wb.xlsx.writeFile(path.join(d.RAIZ, '05_Pruebas_y_Calidad', 'Registro_de_Calidad.xlsx'));
}

function backlog() {
  const wb = libro('Backlog de SIGSOP-Lab');
  const it = { 1: 'Iteración 1', 2: 'Iteración 2' };
  hoja(wb, 'Historias', 'Historias de usuario', 'Puntos estimados por el autor con la serie de Fibonacci. Todas están desde la versión 1.0.0.',
    [['ID', 9], ['Issue', 8], ['Historia', 66], ['Requisito', 11], ['Prioridad', 11], ['Puntos', 9], ['Iteración', 13], ['Estado', 12]],
    d.historias.map((h) => [h.id, issue(h.issue), h.historia, h.requisito, h.prioridad, h.puntos, it[h.iteracion], 'Terminada']));
  hoja(wb, 'Tareas técnicas', 'Tareas técnicas', 'Trabajo de infraestructura, calidad, documentación y entrega.',
    [['ID', 9], ['Issue', 8], ['Tarea', 60], ['Iteración', 13], ['Estado', 13]],
    d.tareas.map((t) => [t.id, issue(t.issue), t.tarea, `Iteración ${t.iteracion}`, t.estado]));
  hoja(wb, 'Pendientes', 'Trabajo abierto para compañeros y versiones futuras', 'Para participar, comente en el issue y siga CONTRIBUTING.md.',
    [['ID', 9], ['Issue', 8], ['Tarea', 60], ['Prioridad', 11], ['Estado', 12]],
    d.pendientes.map((p) => [p.id, issue(p.issue), p.tarea, p.prioridad, 'Abierto']));
  const finH = 4 + d.historias.length;
  const suma = (p) => d.historias.filter(p).reduce((t, h) => t + h.puntos, 0);
  const ws = hoja(wb, 'Resumen', 'Resumen por iteración', 'Calculado con la hoja Historias.',
    [['Iteración', 16], ['Historias', 12], ['Puntos', 12], ['Terminadas', 13], ['Avance', 12]],
    ['Iteración 1', 'Iteración 2'].map((nombre, i) => {
      const n = 5 + i;
      const k = d.historias.filter((h) => it[h.iteracion] === nombre);
      return [nombre, f(`COUNTIF(Historias!$G$5:$G$${finH},A${n})`, k.length), f(`SUMIF(Historias!$G$5:$G$${finH},A${n},Historias!$F$5:$F$${finH})`, suma((h) => it[h.iteracion] === nombre)),
        f(`COUNTIFS(Historias!$G$5:$G$${finH},A${n},Historias!$H$5:$H$${finH},"Terminada")`, k.length), f(`IF(B${n}=0,"No aplica",D${n}/B${n})`, 1)];
    }).concat([['Total', f('SUM(B5:B6)', d.historias.length), f('SUM(C5:C6)', suma(() => true)), f('SUM(D5:D6)', d.historias.length), f('IF(B7=0,"No aplica",D7/B7)', 1)]]));
  [5, 6, 7].forEach((n) => { ws.getCell(`E${n}`).numFmt = '0.0%'; });
  ws.getRow(7).eachCell((c) => { c.font = { name: FUENTE, size: 9, bold: true }; });
  ws.autoFilter = undefined;
  return wb.xlsx.writeFile(path.join(d.RAIZ, '01_Documentacion_Tecnica', '03_Ingenieria_de_Requisitos', 'Backlog.xlsx'));
}

(async () => {
  require('fs').mkdirSync(path.join(d.RAIZ, '01_Documentacion_Tecnica', '03_Ingenieria_de_Requisitos'), { recursive: true });
  await registro();
  await backlog();
  console.log(`Registro_de_Calidad.xlsx: ${d.requisitos.length} requisitos, ${todas.length} pruebas. Backlog.xlsx: ${d.historias.length} historias.`);
})();
