// The raclette table with a plate and a little pan per guest: small ones for children, green ones for vegetarians, and a
// bigger pan for the very hungry. More than one grill needs a long table instead of the round one. New guests are served
// from the grill, and now and then somebody shakes their pan. A tap on a guest brings them another pan, a tap elsewhere
// sends a wave around the table.
import { GRILL } from './art.js';
import { EASE, buzz, fit, hop, isCalm, make, picture, play, wait } from './motion.js';
import { MAX_PEOPLE, PEOPLE_PER_GRILL, grillsFor, peopleOf } from './plan.js';

const WIDTH = 358, FLAT = 0.64, PLATE = 28;
const MIDDLE = { x: 179, y: 132 };

/** The line the plates stand on, before it is seen at an angle: round, or around a long table. */
function ring(long) {
  const c = long ? 44 : 128, dx = (long ? 151 : 138) - c, dy = (long ? 102 : 128) - c, arc = (c * Math.PI) / 2;
  const length = 4 * (dx + dy + arc);
  /** Clockwise from the middle of the far side, `part` of the way around. */
  const at = (part) => {
    let d = part * length;
    const bend = (x, y, quarter) => { const a = ((quarter - 1) * Math.PI) / 2 + d / c; return [x + c * Math.cos(a), y + c * Math.sin(a)]; };
    const legs = [
      [dx, () => [d, -dy - c]], [arc, () => bend(dx, -dy, 0)], [2 * dy, () => [dx + c, d - dy]], [arc, () => bend(dx, dy, 1)],
      [2 * dx, () => [dx - d, dy + c]], [arc, () => bend(-dx, dy, 2)], [2 * dy, () => [-dx - c, dy - d]], [arc, () => bend(-dx, -dy, 3)],
      [Infinity, () => [d - dx, -dy - c]],
    ];
    for (const [size, point] of legs) {
      if (d < size) { const [x, y] = point(); return { x: MIDDLE.x + x, y: MIDDLE.y + y * FLAT }; }
      d -= size;
    }
  };
  return { length, at };
}
const ROUND = ring(false), LONG = ring(true);

const top = (cls, y, h, rx, ry) => `<svg class="top ${cls}" viewBox="0 0 358 276" aria-hidden="true"><rect x="1" y="${y + 20}" width="356" height="${h}" rx="${rx}" ry="${ry}" fill="#7A4B26"/><rect class="wood" x="1" y="${y}" width="356" height="${h}" rx="${rx}" ry="${ry}"/><rect x="11" y="${y + 8}" width="336" height="${h - 16}" rx="${rx - 10}" ry="${ry - 8}" fill="none" stroke="#fff" stroke-opacity=".25" stroke-width="3"/><path d="M40 92H95M250 70H305M60 196H115M236 210H291" stroke="#5A3010" stroke-opacity=".18" stroke-width="4" stroke-linecap="round"/></svg>`;
/** Food on the grill: centre, size, and for the meat a stand-in for when only vegetarians come. */
const ON_GRILL = [['mushroom', 38, 26, 35], ['tomato', 98, 22, 33], ['bacon', 68, 30, 38, 'onion'], ['pepper', 128, 34, 36], ['shrimp', 46, 45, 30, 'broccoli'], ['corn', 100, 44, 29]];
const grillFood = ([id, x, y, d, instead], i) =>
  `<div class="food" style="left:${x - d / 2}px;top:${y - d / 2}px;width:${d}px;height:${d}px"><div class="sizzle" style="animation-delay:-${(i * 0.17).toFixed(2)}s">${instead ? `<div class="meat">${picture(id)}</div><div class="instead">${picture(instead)}</div>` : picture(id)}</div></div>`;
const wisp = (i) => `<svg class="wisp" style="left:${39 + 34 * i}px;animation-delay:-${i}s" viewBox="-12 -36 24 40" aria-hidden="true"><path d="M0 0C-9-10 9-18 0-32" fill="none" stroke="#fff" stroke-opacity=".75" stroke-width="4.5" stroke-linecap="round"/></svg>`;
const GRILL_BOX = `<div class="grill"><div class="glow"></div><svg class="device" viewBox="0 0 170 122" aria-hidden="true">${GRILL}</svg>${ON_GRILL.map(grillFood).join('')}${[0, 1, 2].map(wisp).join('')}</div>`;
const SEAT = `<div class="seat"><div class="plate"><svg viewBox="-36 -36 72 72" aria-hidden="true"><ellipse cx="2.2" cy="7.5" rx="28" ry="16.8" fill="#2B0F1B" fill-opacity=".25"/><ellipse class="rim" cy="3.6" rx="28" ry="18"/><ellipse cy="3.6" rx="28" ry="18" fill-opacity=".3"/><ellipse class="rim" rx="28" ry="18"/><ellipse rx="20.7" ry="12.3" fill="#fff"/></svg></div><div class="carry"><div class="portion">${picture('minipan')}<div class="melt">${picture('minicheese')}<div class="green">${picture('broccoli')}</div></div></div></div></div>`;

const grillScale = (row, people) => ({ 1: people <= 2 ? 0.7 : people <= 4 ? 0.85 : 1, 2: 0.7, 3: 0.47 })[row] ?? 0.36;

export function tableScene(box) {
  box.innerHTML = `<div class="art">${top('round', 16, 232, 178, 116)}${top('long', 30, 204, 66, 44)}</div><button class="hit" type="button"></button>`;
  fit(box, WIDTH);
  const art = box.firstElementChild, hit = box.lastElementChild;
  const grills = Array.from({ length: grillsFor(MAX_PEOPLE) }, () => art.appendChild(make(GRILL_BOX)));
  const slots = grills.map((el) => [...el.querySelectorAll('.slot')]);
  const seats = Array.from({ length: MAX_PEOPLE }, () => {
    const el = art.appendChild(make(SEAT));
    return { el, carry: el.querySelector('.carry'), turn: 0, taken: false, x: 0, y: 0, scale: 1 };
  });
  let people = 0, row = [], open = false, shaker = 0, timer;

  /** The grills hold a pan for everybody who still waits for theirs, as far as there is room. */
  function fillSlots() {
    const waiting = seats.filter((seat) => seat.taken && !seat.el.classList.contains('served')).length;
    slots.forEach((places, grill) => places.forEach((el, i) => el.classList.toggle('on', grill < row.length && i * row.length + grill < waiting)));
  }

  /** The way from the nearest grill to the plate, or back, in the seat's own units. */
  function carry(seat, back) {
    const from = row.reduce((a, b) => (Math.abs(b.x - seat.x) < Math.abs(a.x - seat.x) ? b : a));
    const dx = (from.x - seat.x) / seat.scale, dy = (from.y - seat.y) / seat.scale;
    return play(seat.carry, 'carry', (t) => {
      const s = back ? 1 - t : t;
      return { transform: `translate(${dx * (1 - s)}px,${dy * (1 - s) - (26 / seat.scale) * Math.sin(s * Math.PI)}px) scale(${0.6 + 0.4 * s})` };
    }, { duration: back ? 420 : 520, easing: EASE });
  }

  async function bringPan(seat, turn) {
    seat.el.classList.add('served');
    fillSlots();
    await carry(seat);
    if (seat.turn === turn) seat.el.classList.add('melted');
  }
  async function arrive(seat, delay) {
    const turn = ++seat.turn;
    await wait(delay);
    if (seat.turn !== turn) return;
    seat.el.classList.add('here');
    await wait(240);
    if (seat.turn === turn) await bringPan(seat, turn);
  }
  function leave(seat) {
    seat.turn++;
    seat.carry.getAnimations().forEach((a) => a.cancel());
    seat.el.classList.remove('here', 'served', 'melted');
  }
  async function refill(seat) {
    if (isCalm()) return;
    const turn = ++seat.turn;
    seat.el.classList.add('here', 'served');
    seat.el.classList.remove('melted');
    await wait(180);
    if (seat.turn === turn) await carry(seat, true);
    if (seat.turn === turn) await bringPan(seat, turn);
  }

  const shake = (seat, options) => play(seat.carry, 'shake', (t) => ({
    transform: `translateY(${-12.6 * Math.sin(t * Math.PI)}px) rotate(${9 * Math.sin(t * 3 * Math.PI)}deg)`,
  }), { duration: 800, easing: EASE, ...options });

  function wave() {
    const all = 1800, each = all / (people + 5);
    seats.slice(0, people).forEach((seat, i) => seat.el.classList.contains('melted') && shake(seat, { duration: each * 5, delay: each * i }));
    grills.slice(0, row.length).forEach((g) => g.querySelectorAll('.food').forEach((el, i) =>
      play(el, 'hop', (t) => ({ transform: `translateY(${-13 * hop(t)}px)` }), { duration: all * 0.4, delay: all * i * 0.05 }, 10)));
  }

  hit.addEventListener('click', (e) => {
    buzz();
    const scale = WIDTH / hit.clientWidth, away = (s) => Math.hypot(e.offsetX * scale - s.x, e.offsetY * scale - s.y);
    const guest = seats.slice(0, people).reduce((a, b) => (away(b) < away(a) ? b : a));
    // detail is 0 for the keyboard and screen readers
    if (e.detail && away(guest) < Math.max(20, PLATE * guest.scale) * 1.15) refill(guest);
    else wave();
  });

  function seatGuests(delay = () => 0) {
    seats.forEach((seat, i) => {
      const taken = i < people;
      if (taken === seat.taken) return;
      seat.taken = taken;
      if (taken) arrive(seat, delay(i));
      else leave(seat);
    });
    fillSlots();
  }

  return {
    update(plan, t) {
      people = peopleOf(plan);
      const long = people > PEOPLE_PER_GRILL, count = grillsFor(people), line = long ? LONG : ROUND;
      box.classList.toggle('is-long', long);
      box.classList.toggle('meatless', plan.vegetarians === people);
      row = grills.map((el, i) => {
        const size = Math.max(count, i + 1), scale = grillScale(size, people);
        const x = MIDDLE.x + (i - (size - 1) / 2) * (170 * scale + 7);
        el.style.transform = `translate(${x - 85}px,72px) scale(${i < count ? scale : 0})`;
        el.classList.toggle('off', i >= count);
        return { x, y: 133 + 27 * scale };
      }).slice(0, count);
      seats.forEach((seat, i) => {
        const places = Math.max(people, i + 1), at = line.at((i + 0.5) / places);
        const full = long ? Math.min(20, (LONG.length / places) * 0.43) : PLATE, child = i >= plan.adults;
        Object.assign(seat, at, { scale: (child ? full * 0.82 : full) / PLATE });
        seat.el.style.transform = `translate(${at.x.toFixed(1)}px,${at.y.toFixed(1)}px) scale(${seat.scale.toFixed(3)})`;
        seat.el.style.zIndex = at.y < MIDDLE.y + 0.5 ? 1 : 3;
        seat.el.dataset.kind = i < plan.vegetarians ? 'veggie' : child ? 'child' : 'adult';
        seat.el.classList.toggle('hungry', !child && i >= plan.adults - plan.hungry);
      });
      box.setAttribute('aria-label', t.table);
      hit.setAttribute('aria-label', t.anotherRound);
      if (open) seatGuests();
    },
    /** The guests arrive one after the other. */
    start() {
      open = true;
      seatGuests((i) => 250 + i * Math.min(80, 1200 / people));
      timer = setInterval(() => {
        if (document.hidden || isCalm()) return;
        shaker = (shaker + 1 + Math.floor(people / 3)) % people;
        if (seats[shaker].el.classList.contains('melted')) shake(seats[shaker]);
      }, 3000);
    },
    stop() {
      open = false;
      clearInterval(timer);
      seats.forEach((seat) => { leave(seat); seat.taken = false; });
      fillSlots();
    },
  };
}
