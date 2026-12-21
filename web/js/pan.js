// The raclette pan, filled with what was picked. New food falls in, and cheese melts: it spreads over the food, runs over
// the front rim, stretches into drips, and one drop lands on the table. A tap tosses the pan, or makes a side dish hop.
import { PAN } from './art.js';
import { STRETCHY, buzz, fit, hop, picture, play, setPicture } from './motion.js';
import { FOODS, isCheese } from './plan.js';

const WIDTH = 390;
/** Spots inside the pan: along the handle, towards the viewer, rotation. */
const UNDER = [[-62, -62, -8], [-16, -66, 10], [30, -62, -6], [70, -54, 8], [-76, -22, 12], [-32, -24, -10], [14, -20, 6], [58, -14, -12], [84, -14, 8],
  [-74, 22, -6], [-28, 20, 10], [20, 24, -8], [64, 28, 12], [-50, 60, 6], [0, 62, -10], [44, 62, 8], [78, 54, -6]];
const TOP = [[66, -34, -10], [-26, -34, 8], [36, 12, 10], [70, 32, -8], [-44, 30, -12], [34, 56, 6]];
/** What stands beside the pan: centre, size, rotation. */
const BESIDE = {
  salad: [[222, 40, 74, 0]],
  bread: [[110, 38, 76, 8], [64, 64, 84, -10]],
  gherkins: [[301, 61, 78, 6], [340, 88, 76, -14]],
  pearlOnions: [[42, 252, 68, 0], [72, 286, 64, 12]],
  herbQuark: [[182, 284, 88, 0]],
  potatoes: [[329, 241, 74, 8], [277, 267, 78, -8], [333, 285, 78, 4]],
  garlicSauce: [[246, 299, 56, 0]],
  cranberries: [[23, 128, 50, 0]],
  cocktailSauce: [[23, 184, 54, 0]],
  smokyBbq: [[166, 28, 48, -6]],
  honeyBbq: [[150, 305, 48, 6]],
  chilliBbq: [[368, 146, 46, 5]],
};
const EDGE = { raclette: '#E09A12', smoked: '#A9621C', vegan: '#D9A42E', gouda: '#C97A14', mountain: '#C79A35' };
const plane = (y) => `matrix(.94 .2108 -.34 .5828 160 ${y})`;
const BLOB = 'M-96-52C-96-86-70-92-54-92H48C76-92 78-70 62-58C46-46 74-28 62-10C52 6 28-6 24 12C18 40 24 66 8 74C-2 80-6 92-20 94H-60C-84 90-96 72-96 48Z';
const svg = (cls, body) => `<svg class="${cls}" viewBox="0 0 390 330" aria-hidden="true">${body}</svg>`;

function stagePath() {
  let d = '';
  for (let i = 0; i <= 180; i++) {
    const a = (i / 180) * 2 * Math.PI, r = 1 + 0.05 * Math.cos(12 * a);
    d += `${i ? 'L' : 'M'}${(195 + 178 * r * Math.cos(a)).toFixed(1)} ${(165 + 152 * r * Math.sin(a)).toFixed(1)}`;
  }
  return d;
}

const CHEESE = svg('blob', `
<path d="${BLOB}" transform="${plane(139)}" fill="var(--edge)"/><path d="${BLOB}" transform="${plane(136)}" fill="var(--edge)"/>
<g transform="${plane(132)}"><path d="${BLOB}" fill="var(--cheese)"/>
<path d="M-76-44C-74-68-60-76-40-76H18M-78 34V-10M44-32L46-24M2 40L-2 56" fill="none" stroke="#fff" stroke-opacity=".65" stroke-width="7" stroke-linecap="round"/>
<g class="second"><path d="M-24-84H34C50-84 60-72 50-60C40-50 56-34 44-24C32-14 18-34 4-28C-10-22-14-34-26-38C-44-44-42-84-24-84Z" fill="var(--second)"/><path d="M-22-74H16" stroke="#fff" stroke-opacity=".8" stroke-width="6" stroke-linecap="round"/></g>
<g fill="#B8651B" fill-opacity=".42"><ellipse cx="-34" cy="-6" rx="15" ry="10"/><ellipse cx="30" cy="-58" rx="14" ry="9"/><ellipse cx="-14" cy="-50" rx="8" ry="6"/><ellipse cx="-54" cy="44" rx="11" ry="8"/><ellipse cx="38" cy="-14" rx="8" ry="6"/></g>
<g fill="var(--edge)" fill-opacity=".55"><circle cx="-2" cy="-22" r="6"/><circle cx="-60" cy="-28" r="7"/><circle cx="-22" cy="36" r="6"/><circle cx="48" cy="-40" r="4"/><circle cx="-38" cy="66" r="5"/></g>
<path class="veins" d="M-66 8l12 8M-20-76l14-4M34-36l8 10M-44-52l10 8M-66 56l6 10M-8 6l12-4M4 60l-10 8" fill="none" stroke="#40679B" stroke-width="7" stroke-linecap="round"/></g>`);
const PUDDLE = svg('puddle', '<ellipse cx="119" cy="294" rx="15" ry="6" fill="var(--edge)"/><ellipse cx="119" cy="292" rx="15" ry="6" fill="var(--cheese)"/><ellipse cx="113" cy="290" rx="4" ry="1.4" fill="#fff" fill-opacity=".6"/>');
const DROP = svg('drop', '<path d="M119 236C122 243 125 246 125 250A6 6 0 0 1 113 250C113 246 116 243 119 236Z" fill="var(--cheese)" stroke="var(--edge)" stroke-width="2"/>');
const DRIP = svg('drip', `<path d="M72 160C90 164 130 172 156 180C157 190 158 204 157 212C156 225 143 226 141 214C140 205 131 205 130 214C130 226 130 232 128 240C125 250 111 249 109 238C108 228 109 220 107 212C105 205 97 206 95 210C91 218 80 214 78 204C76 194 72 180 72 160Z" fill="var(--cheese)"/>
<path d="M157 200V212C156 225 143 226 141 214C140 205 131 205 130 214C130 226 130 232 128 240C125 250 111 249 109 238C108 228 109 220 107 212C105 205 97 206 95 210C91 218 80 214 78 204" fill="none" stroke="var(--edge)" stroke-width="3.5" stroke-linecap="round"/>
<path d="M117 214V234M148 196V208M86 190V202" fill="none" stroke="#fff" stroke-opacity=".7" stroke-width="5" stroke-linecap="round"/>`);

const pieces = (spots, side) => spots
  .map(([u, v, r], i) => ({ i, r, x: 160 + 0.94 * u - 0.34 * v, y: 138 + 0.62 * (0.34 * u + 0.94 * v) }))
  .sort((a, b) => a.y - b.y)
  .map(({ i, r, x, y }) => `<div class="piece" data-i="${i}" style="width:${side}px;height:${side}px;left:${(x - side / 2).toFixed(1)}px;top:${(y - side / 2).toFixed(1)}px"><div style="transform:rotate(${r}deg) scaleX(${i % 2 ? -1 : 1})">${picture('mushroom')}</div></div>`)
  .join('');
const side = ([x, y, d, r], symbol) => `<div class="side" style="width:${d}px;height:${d}px;left:${x - d / 2}px;top:${y - d / 2}px"><svg viewBox="-24 -24 48 48" aria-hidden="true"><ellipse cx="3" cy="13" rx="20" ry="7" fill="#0A2A20" fill-opacity=".22"/></svg><div><div style="transform:rotate(${r}deg)">${picture(symbol)}</div></div></div>`;

export function panScene(box) {
  box.innerHTML = `<div class="art">
${svg('stage', `<path d="${stagePath()}"/>`)}
${Object.entries(BESIDE).map(([id, places]) => `<div class="beside" data-id="${id}">${places.map((p) => side(p, FOODS[id].symbol)).join('')}</div>`).join('')}
<div class="move">${svg('', PAN)}</div>
<div class="move"><div class="in">${pieces(UNDER, 66)}${CHEESE}</div></div>
${PUDDLE}${DROP}
<div class="move">${DRIP}</div>
<div class="move"><div class="in">${pieces(TOP, 60)}</div></div>
<svg class="steam" viewBox="0 0 120 60" aria-hidden="true"><path d="M22 52C12 40 32 32 22 14M60 48C50 36 70 26 60 8M98 52C88 40 108 32 98 14" fill="none" stroke="#fff" stroke-opacity=".8" stroke-width="6" stroke-linecap="round"/></svg>
<p class="empty" aria-hidden="true"></p>
</div><button class="hit" type="button"></button>`;
  fit(box, WIDTH);
  const $ = (q) => box.querySelector(q), $$ = (q) => [...box.querySelectorAll(q)];
  const [under, top] = $$('.in').map((layer) => [...layer.querySelectorAll('.piece')].sort((a, b) => a.dataset.i - b.dataset.i));
  const hit = $('.hit');
  let picks = [];

  function fill(els, foods, offset, spots) {
    els.forEach((el, i) => {
      const id = foods.length && i < spots ? foods[(i + offset) % foods.length] : '';
      if (el.dataset.food === id) return;
      el.dataset.food = id;
      el.hidden = !id;
      if (!id) return;
      setPicture(el.querySelector('svg'), FOODS[id].symbol);
      play(el, 'fall', (t) => ({ opacity: Math.min(1, t * 3), transform: `translateY(${-70 * (1 - t)}px)` }), { duration: 550, delay: ((i * 7) % 10) * 30, easing: STRETCHY, fill: 'backwards' }, 8);
    });
  }

  function toss() {
    buzz();
    const time = { duration: 1000 };
    $$('.move').forEach((el) => play(el, 'toss', (t) => ({ transform: `translateY(${-14 * hop(t, 0, 0.5)}px) rotate(${5 * Math.sin(t * 6 * Math.PI) * (1 - t)}deg)` }), time, 36));
    const melted = box.classList.contains('melted');
    [...(melted ? [] : under), ...top].filter((el) => !el.hidden).forEach((el) => {
      const i = +el.dataset.i;
      play(el, 'leap', (t) => {
        const leap = hop(t, 0.05 + (i % 3) * 0.06, 0.65 + (i % 3) * 0.1);
        return { transform: `translateY(${-leap * (26 + ((i * 5) % 14))}px) rotate(${leap * (i % 2 ? -24 : 24)}deg)` };
      }, time);
    });
    if (!melted) return;
    play($('.drip'), 'stretch', (t) => ({ transform: `scaleY(${1 + 0.22 * hop(t, 0.1, 0.9)})` }), time);
    play($('.drop'), 'drop', (t) => ({ opacity: 1, transform: `translateY(${-6 + 8 * t + 40 * t * t}px)` }), { duration: 600, delay: 400 });
  }

  function hopBeside(id) {
    buzz();
    $$(`[data-id=${id}] .side > div`).forEach((el, i) => play(el, 'hop', (t) => {
      const up = hop(t, i * 0.15, 0.7 + i * 0.15);
      return { transform: `translateY(${-24 * up}px) rotate(${10 * up}deg)` };
    }, { duration: 650 }));
  }

  hit.addEventListener('click', (e) => {
    const scale = WIDTH / hit.clientWidth, x = e.offsetX * scale, y = e.offsetY * scale;
    // detail is 0 for the keyboard and screen readers
    const touched = e.detail && picks.find((id) => BESIDE[id]?.some(([sx, sy, d]) => Math.hypot(x - sx, y - sy) < d * 0.45));
    if (touched) hopBeside(touched);
    else toss();
  });

  return {
    update(plan, t) {
      picks = plan.picks;
      const cheeses = picks.filter(isCheese), inPan = picks.filter((id) => !isCheese(id) && !BESIDE[id]);
      const [main] = cheeses, second = cheeses.slice(1).find((id) => id !== 'blue');
      fill(under, inPan, 0, UNDER.length);
      fill(top, inPan, 1, Math.max(3, inPan.length));
      $$('.beside').forEach((el) => el.classList.toggle('on', picks.includes(el.dataset.id)));
      // the cheese keeps its colour while it pulls back
      if (main) {
        box.style.setProperty('--cheese', FOODS[main].color);
        box.style.setProperty('--edge', EDGE[main] ?? '#D3BB86');
      }
      if (second) box.style.setProperty('--second', FOODS[second].color);
      box.classList.toggle('melted', !!main);
      box.classList.toggle('two', !!second);
      box.classList.toggle('blue', cheeses.includes('blue'));
      box.classList.toggle('nothing', !cheeses.length && !inPan.length);
      $('.empty').textContent = t.panEmpty;
      box.setAttribute('aria-label', t.pan(picks.map((id) => t.food[id]).join(', ')));
      hit.setAttribute('aria-label', t.shakePan);
    },
  };
}
