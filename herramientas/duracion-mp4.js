// Escribe la duración real en un MP4 fragmentado (mvhd, tkhd, mdhd y un mehd nuevo).
// node duracion-mp4.js <entrada.mp4> <salida.mp4>
const fs = require('fs');
const b = fs.readFileSync(process.argv[2]);
function hijos(s, e) {
  const r = []; let p = s;
  while (p + 8 <= e) { let sz = b.readUInt32BE(p); const t = b.toString('latin1', p + 4, p + 8); if (sz === 0) sz = e - p; r.push({ t, p, sz }); p += sz; }
  return r;
}
const top = hijos(0, b.length);
const moov = top.find((x) => x.t === 'moov');
const pistas = {}; // id -> { escala, fin, cajas }
for (const tr of hijos(moov.p + 8, moov.p + moov.sz).filter((x) => x.t === 'trak')) {
  const k = hijos(tr.p + 8, tr.p + tr.sz);
  const tkhd = k.find((x) => x.t === 'tkhd');
  const mdia = k.find((x) => x.t === 'mdia');
  const mdhd = hijos(mdia.p + 8, mdia.p + mdia.sz).find((x) => x.t === 'mdhd');
  if (b[tkhd.p + 8] !== 1 || b[mdhd.p + 8] !== 1) throw new Error('se esperaba versión 1');
  const id = b.readUInt32BE(tkhd.p + 8 + 4 + 16);
  pistas[id] = { escala: b.readUInt32BE(mdhd.p + 8 + 4 + 16), fin: 0, tkhd, mdhd };
}
const mvex = hijos(moov.p + 8, moov.p + moov.sz).find((x) => x.t === 'mvex');
const defDur = {};
for (const tx of hijos(mvex.p + 8, mvex.p + mvex.sz).filter((x) => x.t === 'trex')) defDur[b.readUInt32BE(tx.p + 12)] = b.readUInt32BE(tx.p + 20);
let absolutos = 0;
for (const mf of top.filter((x) => x.t === 'moof')) {
  for (const tf of hijos(mf.p + 8, mf.p + mf.sz).filter((x) => x.t === 'traf')) {
    const k = hijos(tf.p + 8, tf.p + tf.sz);
    const tfhd = k.find((x) => x.t === 'tfhd');
    const fl = b.readUIntBE(tfhd.p + 9, 3);
    if (fl & 1) absolutos++;
    const id = b.readUInt32BE(tfhd.p + 12);
    let q = tfhd.p + 16; if (fl & 1) q += 8; if (fl & 2) q += 4;
    let dd = defDur[id]; if (fl & 8) dd = b.readUInt32BE(q);
    const tfdt = k.find((x) => x.t === 'tfdt');
    const base = b[tfdt.p + 8] === 1 ? Number(b.readBigUInt64BE(tfdt.p + 12)) : b.readUInt32BE(tfdt.p + 12);
    let suma = 0;
    for (const tn of k.filter((x) => x.t === 'trun')) {
      const f = b.readUIntBE(tn.p + 9, 3); const n = b.readUInt32BE(tn.p + 12);
      let q2 = tn.p + 16; if (f & 1) q2 += 4; if (f & 4) q2 += 4;
      const tam = ((f & 0x100) ? 4 : 0) + ((f & 0x200) ? 4 : 0) + ((f & 0x400) ? 4 : 0) + ((f & 0x800) ? 4 : 0);
      for (let i = 0; i < n; i++) { suma += (f & 0x100) ? b.readUInt32BE(q2 + i * tam) : dd; }
    }
    pistas[id].fin = Math.max(pistas[id].fin, base + suma);
  }
}
if (absolutos) throw new Error('hay desplazamientos absolutos: no se puede insertar mehd');
const mv = moov.p + 8; // mvhd es la primera caja de moov
const mvhd = hijos(moov.p + 8, moov.p + moov.sz).find((x) => x.t === 'mvhd');
const escalaMov = b.readUInt32BE(mvhd.p + 8 + 4 + 16);
let total = 0;
for (const [id, t] of Object.entries(pistas)) {
  const seg = t.fin / t.escala; total = Math.max(total, seg);
  b.writeBigUInt64BE(BigInt(t.fin), t.mdhd.p + 8 + 4 + 16 + 4);
  b.writeBigUInt64BE(BigInt(Math.round(seg * escalaMov)), t.tkhd.p + 8 + 4 + 16 + 8);
  console.log('pista', id, 'segundos', seg.toFixed(3));
}
const durMov = BigInt(Math.round(total * escalaMov));
b.writeBigUInt64BE(durMov, mvhd.p + 8 + 4 + 16 + 4);
const mehd = Buffer.alloc(20);
mehd.writeUInt32BE(20, 0); mehd.write('mehd', 4, 'latin1'); mehd[8] = 1; mehd.writeBigUInt64BE(durMov, 12);
b.writeUInt32BE(moov.sz + 20, moov.p);
b.writeUInt32BE(mvex.sz + 20, mvex.p);
fs.writeFileSync(process.argv[3], Buffer.concat([b.subarray(0, mvex.p + 8), mehd, b.subarray(mvex.p + 8)]));
console.log('duracion total', total.toFixed(3), 's', void mv);
