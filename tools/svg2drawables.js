// Turns the illustrations in design/app-design.dc.html, and the icon in design/app-icon.svg, into Android vector drawables.
// Run from the project root: node tools/svg2drawables.js
const fs = require('fs');
const html = fs.readFileSync('design/app-design.dc.html', 'utf8');
const OUT = 'app/src/main/res/drawable/';

// ---- a small XML reader, enough for our own SVG ----
function parse(xml) {
  const root = { tag: 'root', at: {}, kids: [] }, stack = [root];
  for (const m of xml.matchAll(/<(\/?)([\w-]+)((?:\s+[\w:-]+="[^"]*")*)\s*(\/?)>/g)) {
    if (m[1]) { stack.pop(); continue; }
    const node = { tag: m[2], at: Object.fromEntries([...m[3].matchAll(/([\w:-]+)="([^"]*)"/g)].map((a) => [a[1], a[2]])), kids: [] };
    stack.at(-1).kids.push(node);
    if (!m[4]) stack.push(node);
  }
  return root.kids;
}
const symbols = Object.fromEntries(parse(html.match(/<defs>([\s\S]*?)<\/defs>/)[1]).map((n) => [n.at.id, n]));

const f = (n) => String(+(+n).toFixed(2));
const nums = (s) => s.match(/-?(?:\d+\.\d+|\.\d+|\d+)/g).map(Number);
const colour = (c, current) => {
  if (c === 'currentColor') c = current;
  let h = c.slice(1);
  if (h.length === 3) h = [...h].map((x) => x + x).join('');
  return '#' + (h.length === 8 ? h.slice(6) + h.slice(0, 6) : h).toUpperCase();
};

// ---- skewed shapes: a VectorDrawable group cannot skew, so bake the matrix into the path ----
function bake(d, [a, b, c, e, tx, ty]) {
  const pt = (x, y) => f(a * x + c * y + tx) + ' ' + f(b * x + e * y + ty);
  let x = 0, y = 0, out = '';
  for (const [, cmd, args] of d.matchAll(/([MLHVCZ])([^MLHVCZ]*)/g)) {
    const v = args.trim() ? nums(args) : [];
    if (cmd === 'Z') out += 'Z';
    else if (cmd === 'H') for (const n of v) out += 'L' + pt(x = n, y);
    else if (cmd === 'V') for (const n of v) out += 'L' + pt(x, y = n);
    else {
      const step = cmd === 'C' ? 6 : 2;
      for (let i = 0; i < v.length; i += step) {
        out += (cmd === 'M' && i ? 'L' : cmd);
        for (let j = 0; j < step; j += 2) out += (j ? ' ' : '') + pt(x = v[i + j], y = v[i + j + 1]);
      }
    }
  }
  return out;
}
function rectPath(at) {
  const [x, y, w, h] = ['x', 'y', 'width', 'height'].map((k) => +(at[k] ?? 0));
  const r = Math.min(+(at.rx ?? 0), w / 2, h / 2), k = r * 0.4477;
  return `M${f(x + r)} ${f(y)}H${f(x + w - r)}C${f(x + w - k)} ${f(y)} ${f(x + w)} ${f(y + k)} ${f(x + w)} ${f(y + r)}V${f(y + h - r)}C${f(x + w)} ${f(y + h - k)} ${f(x + w - k)} ${f(y + h)} ${f(x + w - r)} ${f(y + h)}H${f(x + r)}C${f(x + k)} ${f(y + h)} ${f(x)} ${f(y + h - k)} ${f(x)} ${f(y + h - r)}V${f(y + r)}C${f(x)} ${f(y + k)} ${f(x + k)} ${f(y)} ${f(x + r)} ${f(y)}Z`;
}
const ellipsePath = (cx, cy, rx, ry) => `M${f(cx - rx)} ${f(cy)}A${rx} ${ry} 0 1 1 ${f(cx + rx)} ${f(cy)}A${rx} ${ry} 0 1 1 ${f(cx - rx)} ${f(cy)}Z`;

const PAINT = ['fill', 'stroke', 'stroke-width', 'stroke-linecap', 'stroke-linejoin', 'fill-opacity', 'stroke-opacity'];
function emit(node, inherited, current, pad) {
  const paint = { ...inherited };
  for (const k of PAINT) if (node.at[k] !== undefined) paint[k] = node.at[k];
  let d, wrap = [], matrix;
  for (const [, op, args] of (node.at.transform ?? '').matchAll(/(\w+)\(([^)]*)\)/g)) {
    const v = nums(args);
    if (op === 'matrix') matrix = v;
    if (op === 'translate') wrap.push(`android:translateX="${f(v[0])}" android:translateY="${f(v[1] ?? 0)}"`);
    if (op === 'scale') wrap.push(`android:scaleX="${f(v[0])}" android:scaleY="${f(v[1] ?? v[0])}"`);
    if (op === 'rotate') wrap.push(`android:rotation="${f(v[0])}"` + (v.length > 1 ? ` android:pivotX="${v[1]}" android:pivotY="${v[2]}"` : ''));
  }
  const n = (k) => +(node.at[k] ?? 0);
  if (node.tag === 'path') d = node.at.d;
  if (node.tag === 'rect') d = rectPath(node.at);
  if (node.tag === 'circle') d = ellipsePath(n('cx'), n('cy'), n('r'), n('r'));
  if (node.tag === 'ellipse') d = ellipsePath(n('cx'), n('cy'), n('rx'), n('ry'));
  let inner = '', p = pad + '    '.repeat(wrap.length);
  if (d) {
    if (matrix) d = bake(d, matrix);
    const fill = paint.fill ?? '#000000', o = [`android:pathData="${d}"`];
    if (fill !== 'none') { o.push(`android:fillColor="${colour(fill, current)}"`); if (paint['fill-opacity']) o.push(`android:fillAlpha="${paint['fill-opacity']}"`); }
    if (paint.stroke && paint.stroke !== 'none') {
      o.push(`android:strokeColor="${colour(paint.stroke, current)}"`, `android:strokeWidth="${f((paint['stroke-width'] ?? 1) * (matrix ? 0.8 : 1))}"`);
      if (paint['stroke-linecap']) o.push(`android:strokeLineCap="${paint['stroke-linecap']}"`);
      if (paint['stroke-linejoin']) o.push(`android:strokeLineJoin="${paint['stroke-linejoin']}"`);
      if (paint['stroke-opacity']) o.push(`android:strokeAlpha="${paint['stroke-opacity']}"`);
    }
    inner = `${p}<path ${o.join(' ')} />\n`;
  } else if (node.tag === 'use') inner = emit(symbols[node.at.href.slice(1)], paint, current, p);
  else inner = node.kids.map((k) => emit(k, paint, current, p)).join('');
  for (let i = wrap.length - 1; i >= 0; i--) { const q = pad + '    '.repeat(i); inner = `${q}<group ${wrap[i]}>\n${inner}${q}</group>\n`; }
  return inner;
}
function write(name, w, h, vw, vh, body) {
  fs.writeFileSync(OUT + name + '.xml', `<!-- Generated by tools/svg2drawables.js -->\n<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="${w}dp" android:height="${h}dp" android:viewportWidth="${vw}" android:viewportHeight="${vh}">\n${body}</vector>\n`);
}
const group = (attrs, body) => `    <group ${attrs}>\n${body}    </group>\n`;

// ---- foods ----
const cheeses = { raclette: '#FFC93C', smoked: '#E8A040', mozzarella: '#FFF6DF', goat: '#F7EBCB', blue: '#F5E9BE', vegan: '#FFDF85', gouda: '#FFB53C', camembert: '#FFF9EC', mountain: '#F2D27A' };
const food = (id, current) => group('android:translateX="24" android:translateY="24"', emit(symbols[id], {}, current, '        '));
for (const [k, c] of Object.entries(cheeses)) write('food_' + k, 48, 48, 48, 48, food(k === 'blue' ? 'i-blue' : 'i-cheese', c));
for (const id of Object.keys(symbols)) if (!['i-cheese', 'i-blue'].includes(id)) write('food_' + id.slice(2), 48, 48, 48, 48, food(id));

// ---- pan and grill ----
const svgs = [...html.matchAll(/<svg viewBox="([^"]+)"[^>]*>([\s\S]*?)<\/svg>/g)].map((m) => ({ box: m[1], body: m[2] }));
const panSvg = svgs.find((s) => s.box === '0 0 390 330' && s.body.includes('matrix(') && !s.body.includes('{{'));
const pan = parse(panSvg.body).map((n) => emit(n, {}, '#000000', '    ')).join('');
write('pan', 390, 330, 390, 330, pan);
// the food on the grill sizzles, so the app draws it itself
write('grill', 170, 122, 170, 122, parse(svgs.find((s) => s.box === '0 0 170 122').body).filter((n) => n.kids[0]?.tag !== 'use').map((n) => emit(n, {}, '#000000', '    ')).join(''));

// ---- icons: tinted by the app ----
const icons = svgs.filter((s) => s.box === '0 0 24 24').map((s) => s.body);
const settings = '<path d="M4 7H9M15 7H20M4 17H11M17 17H20"/><circle cx="12" cy="7" r="2.700"/><circle cx="14" cy="17" r="2.700"/>';
const poll = '<path d="M6 4H18Q20.500 4 20.500 6.500V14Q20.500 16.500 18 16.500H12L7.500 20.500V16.500H6Q3.500 16.500 3.500 14V6.500Q3.500 4 6 4Z"/><path d="M8.500 10.500L11 13L15.500 8"/>';
const chevron = '<path d="M7 14L12 9L17 14"/>';
[['ic_share', icons[0]], ['ic_chevron_up', chevron], ['ic_poll', poll], ['ic_settings', settings], ['ic_back', '<path d="M14.500 6L8.500 12L14.500 18"/>']].forEach(([name, svg]) => write(name, 24, 24, 24, 24, parse(svg).map((n) => emit(n, { fill: 'none', stroke: '#000000', 'stroke-width': '2.2', 'stroke-linecap': 'round', 'stroke-linejoin': 'round' }, '#000000', '    ')).join('')));

// ---- launcher icon: a pan full of happy cheese ----
const iconSvg = fs.readFileSync('design/app-icon.svg', 'utf8').match(/<g id="foreground">([\s\S]*)<\/g>\s*<\/svg>/)[1];
const icon = parse(iconSvg);
const iconArt = (nodes) => nodes.map((n) => emit(n, {}, '#000000', '    ')).join('');
write('ic_launcher_foreground', 108, 108, 108, 108, iconArt(icon));
// one colour for themed icons: cheese with a cut-out face, its drips and the handle
const slope = (dy) => [0.95, 0.2, -0.25, 0.72, 0, dy];
const drips = icon[0].kids.filter((n) => n.at.fill === '#FFCB45').at(-1);
const face = 'M-15 -4.500C-14.500 -12 -6.500 -11.500 -6 -4.500L-9 -4.500C-9.500 -8 -11.500 -8.500 -12 -4.500ZM4 -2C4.500 -9.500 12.500 -9 13 -2L10 -2C9.500 -5.500 7.500 -6 7 -2ZM-7 0C-6 9 4 10 5.500 1.500Z';
const solid = (d, extra = '') => `    <path android:pathData="${d}" android:fillColor="#FFFFFF"${extra} />\n`;
const mono = solid(bake(rectPath({ x: -24.5, y: -24.5, width: 49, height: 49, rx: 13 }), slope(-5)) + face, ' android:fillType="evenOdd"')
  + solid(bake(rectPath({ x: 28, y: -6, width: 20, height: 12, rx: 6 }), slope(2.5))) + emit(drips, { fill: '#FFFFFF' }, '', '    ').replace('#FFCB45', '#FFFFFF');
write('ic_launcher_monochrome', 108, 108, 108, 108, group('android:translateX="49" android:translateY="51" android:scaleX="0.82" android:scaleY="0.82"', mono));
