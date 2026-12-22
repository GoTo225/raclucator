import { SYMBOLS } from './art.js';
import { listMessage, pollMessage } from './message.js';
import { STRETCHY, isCalm, make, picture, play } from './motion.js';
import { panScene } from './pan.js';
import {
  DEFAULT_FORMULA, FOODS, GRAMS, MAX_PEOPLE, ORDER, RANGE, STEP, TABS, cheeseGrams, gramsPerAdult, grillsFor, isShopping, isUsual, peopleOf, planFrom, shoppingList,
  toggle, toggleDone, notNeeded, unwantedMeat, withFormula, withGuests, without, withoutTooLittle,
} from './plan.js';
import { tableScene } from './table.js';
import { LANGUAGES, TEXTS, weight } from './text.js';

const $ = (id) => document.getElementById(id);
const find = (id, q) => $(id).querySelector(q);
const root = document.documentElement;
$('symbols').innerHTML = `<defs>${SYMBOLS}</defs>`;

// ---- what is remembered ----
const storage = {
  get(key) { try { return JSON.parse(localStorage.getItem(`raclucator-${key}`)); } catch { return null; } },
  set(key, value) { try { localStorage.setItem(`raclucator-${key}`, JSON.stringify(value)); } catch { /* private mode: works, but forgets */ } },
};
const saved = storage.get('plan');
const welcomed = !!saved || !!storage.get('welcomed');
let plan = planFrom(saved);
let lang = storage.get('language') ?? (navigator.language.toLowerCase().startsWith('de') ? 'de' : 'en');
if (!Object.hasOwn(TEXTS, lang)) lang = 'en';
let tab = 'cheese';

function update(next) {
  plan = withoutTooLittle(next, plan);
  storage.set('plan', plan);
  render();
}

// ---- the fixed parts ----
const pan = panScene($('pan')), table = tableScene($('table'));

/** A row with a number between two buttons. look() says what to show, change(n) takes the new number. */
function counter(parent, look, change, step = 1) {
  const el = $(parent).appendChild(make(
    '<div class="counter" role="group"><div class="what"><b></b><small></small></div><div class="steps"><button class="less" type="button">−</button><output></output><button class="more" type="button">+</button></div></div>',
  ));
  const [less, more] = el.querySelectorAll('button'), output = el.querySelector('output'), small = el.querySelector('small');
  let shown;
  const button = (b, by) => b.addEventListener('click', () => {
    const { value, range: [min, max] } = look(TEXTS[lang]);
    const next = Math.min(max, Math.max(min, value + by));
    if (next !== value) change(next);
  });
  button(less, -step);
  button(more, step);
  return () => {
    const t = TEXTS[lang], { label: [name, note = ''], value, range: [min, max], text = `${value}` } = look(t);
    el.ariaLabel = name;
    say(el.querySelector('b'), name);
    say(small, note);
    small.hidden = !note;
    less.ariaLabel = t.fewer(name);
    more.ariaLabel = t.more(name);
    // aria-disabled keeps the focus on the button when the last step is reached
    less.ariaDisabled = value <= min;
    more.ariaDisabled = value >= max;
    if (shown !== undefined && shown !== value) slide(output, value > shown);
    shown = value;
    say(output, text);
  };
}
const guest = (key, range, label) => counter('counters', (t) => ({ label: label(t), value: plan[key], range: range() }), (n) => update(withGuests(plan, { [key]: n })));
const counters = [
  guest('adults', () => [1, MAX_PEOPLE - plan.children], (t) => t.adults),
  guest('children', () => [0, MAX_PEOPLE - plan.adults], (t) => t.children(plan.formula.child)),
  guest('vegetarians', () => [0, peopleOf(plan)], (t) => t.vegetarians),
  guest('hungry', () => [0, plan.adults], (t) => t.hungry(plan.formula.hungry)),
];
const percent = (key, label) => counter(
  'portions', (t) => ({ label: t[label], value: plan.formula[key], range: RANGE[key], text: `${plan.formula[key]} %` }), (n) => update(withFormula(plan, { [key]: n })), STEP,
);
const amounts = [
  ...Object.keys(GRAMS).map((portion) => counter('amounts', (t) => {
    const value = gramsPerAdult(plan.formula, portion);
    return { label: t.portion[portion], value, range: RANGE.grams, text: `${value} g` };
  }, (n) => update(withFormula(plan, { grams: { [portion]: n } })), STEP)),
  percent('child', 'child'), percent('hungry', 'hungryAdult'),
];

/** Buttons of which one is on. */
function choices(parent, ids, current, change) {
  ids.forEach((id) => {
    const el = $(parent).appendChild(make(`<label><input type="radio" name="${parent}" autocomplete="off"><span></span></label>`));
    el.firstElementChild.checked = id === current;
    el.addEventListener('change', () => change(id));
  });
}
choices('tabs', TABS, tab, (id) => { tab = id; renderTiles(); toTop(); });
choices('languages', Object.keys(LANGUAGES), lang, (id) => { lang = id; storage.set('language', lang); render(); });

const tiles = Object.fromEntries(ORDER.map((id) => {
  const el = make(`<button class="tile" type="button">${picture(FOODS[id].symbol, FOODS[id].color)}<span></span></button>`);
  el.addEventListener('click', () => update(toggle(plan, id)));
  return [id, el];
}));
const rows = Object.fromEntries(ORDER.map((id) => {
  const el = make(`<button class="item" type="button" role="checkbox"><span class="photo">${picture(FOODS[id].symbol, FOODS[id].color)}</span><span class="name"><b></b><small></small></span><strong></strong><span class="tick"><svg class="icon" viewBox="0 0 28 28" aria-hidden="true"><path d="M8.5 14.5L12.5 19L20.5 10"/></svg></span></button>`);
  el.addEventListener('click', () => update(toggleDone(plan, id)));
  return [id, el];
}));
const emptyList = make('<p class="empty-list"></p>');
const spare = document.createElement('p');
spare.className = 'spare';

// ---- drawing ----
const say = (el, text) => { if (el.textContent !== text) el.textContent = text; };
const swap = (parent, children) => {
  if (children.length !== parent.children.length || children.some((c, i) => c !== parent.children[i])) parent.replaceChildren(...children);
};
const slide = (el, up) => play(el, 'slide', (x) => ({ transform: `translateY(${(1 - x) * (up ? 0.6 : -0.6)}em)`, opacity: x }), { duration: 250, easing: STRETCHY }, 2);

function renderTiles() {
  swap($('tiles'), ORDER.filter((id) => FOODS[id].tab === tab).map((id) => tiles[id]));
  ORDER.forEach((id) => {
    say(tiles[id].lastElementChild, TEXTS[lang].food[id]);
    tiles[id].ariaPressed = plan.picks.includes(id);
  });
}

function renderGuests(t) {
  const people = peopleOf(plan);
  const title = t.guests(people);
  const note = plan.vegetarians ? t.vegetarianCount(plan.vegetarians) : plan.hungry ? t.hungryCount(plan.hungry) : t.normalAppetite;
  $('open-guests').ariaLabel = t.changeGuests(title, note);
  say(find('open-guests', 'b'), title);
  say(find('open-guests', 'small'), note);
  const plates = [plan.vegetarians > 0 && 'veggie', plan.vegetarians < plan.adults && 'adult', plan.children > 0 && 'child'].filter(Boolean);
  const mini = find('open-guests', '.mini');
  if (mini.dataset.plates !== plates.join()) {
    mini.dataset.plates = plates.join();
    mini.innerHTML = plates.map((kind) => `<i data-kind="${kind}">${picture(kind === 'veggie' ? 'broccoli' : 'cheese', FOODS.raclette.color)}</i>`).join('');
  }
  counters.forEach((draw) => draw());
  say($('guests-title'), t.whoIsComing);
  say(find('guests', '.chip'), t.amountOfCheese(weight(cheeseGrams(plan), lang)));
  say($('close-guests'), listOpen ? t.done : t.fillPan);
}

function renderSettings(t) {
  say($('settings-title'), t.settings);
  $('open-settings').ariaLabel = t.settings;
  $('close-settings').ariaLabel = t.back;
  say($('language-title'), t.language);
  $('languages').querySelectorAll('span').forEach((el, i) => { [el.lang, el.textContent] = Object.entries(LANGUAGES)[i]; });
  say($('amounts-title'), t.amounts);
  say($('amounts-note'), t.amountsNote);
  say($('portions-title'), t.portions);
  say($('portions-note'), t.portionsNote);
  say($('reset'), t.reset);
  $('reset').disabled = isUsual(plan.formula);
  amounts.forEach((draw) => draw());
}

function renderList(t) {
  const items = shoppingList(plan), done = items.filter((i) => i.done).length, left = items.length - done;
  const amount = weight(cheeseGrams(plan), lang);
  if ($('amount').textContent && $('amount').textContent !== amount) slide($('amount'), true);
  say($('amount'), amount);
  say(find('list', '.note b'), t.ofCheese);
  say(find('list', '.note span'), !items.length ? t.nothingToBuy : left ? t.thingsToBuy(left) : t.allInBasket);
  say($('for'), t.summary(peopleOf(plan), grillsFor(peopleOf(plan))));
  say($('basket-count'), t.inBasket(done, items.length));
  $('list').style.setProperty('--progress', items.length ? done / items.length : 0);
  say(find('list', 'h2'), t.listTitle);
  say(emptyList, t.listEmpty);
  const extra = notNeeded(plan);
  say(spare, t.notNeeded(extra.map((id) => t.food[id]).join(', ')));
  swap($('items'), plan.picks.length ? [...items.map((i) => rows[i.id]), ...(extra.length ? [spare] : [])] : [emptyList]);
  items.forEach((item) => {
    const el = rows[item.id];
    el.ariaChecked = item.done;
    say(el.querySelector('b'), t.food[item.id]);
    say(el.querySelector('small'), t.hint[item.hint.kind](item.hint.count));
    say(el.querySelector('strong'), weight(item.grams, lang));
  });
  $('share').hidden = !items.length;
  say(find('share', 'span'), t.shareList);
  $('share').ariaLabel = t.shareList;
  $('toggle-list').ariaLabel = listOpen ? t.hideList : t.showList;
}

function render() {
  const t = TEXTS[lang];
  root.lang = lang;
  document.title = t.appName;
  say(document.querySelector('h1'), t.appName);
  say(find('tabs', 'legend'), t.ingredients);
  $('tabs').querySelectorAll('label').forEach((el, i) => say(el.lastElementChild, t.tabs[TABS[i]]));
  $('list').ariaLabel = t.listTitle;
  $('ask').ariaLabel = t.askGuests;
  $('ask').title = t.askGuests;
  $('ask').disabled = plan.picks.length < 2;
  const meat = unwantedMeat(plan);
  if (meat.length) {
    find('meat', '.meats').innerHTML = meat.map((id) => picture(FOODS[id].symbol)).join('');
    say($('meat-text'), t.meatText(meat.map((id) => t.food[id]).join(', ')));
  }
  say($('meat-title'), t.meatTitle);
  say($('keep-meat'), t.meatKeep);
  say($('remove-meat'), t.meatRemove);
  renderGuests(t);
  renderSettings(t);
  renderList(t);
  renderTiles();
  pan.update(plan, t);
  table.update(plan, t);
}

// ---- the shopping list: its top line always peeks out ----
let listOpen = false, listWatcher;
const list = $('list'), grab = $('grab'), main = document.querySelector('main');

/** Escape, and the back gesture where the browser offers it. */
function watchClose(close) {
  if (!('CloseWatcher' in window)) return null;
  const watcher = new CloseWatcher();
  watcher.onclose = close;
  return watcher;
}
function openList(open) {
  list.style.transform = '';
  if (open === listOpen) return;
  listOpen = open;
  root.classList.toggle('list-open', open);
  $('basket').inert = !open;
  main.inert = open;
  $('offer').inert = open;
  $('toggle-list').ariaExpanded = open;
  if (open) listWatcher = watchClose(() => openList(false));
  else { listWatcher?.destroy(); listWatcher = null; }
  renderGuests(TEXTS[lang]);
  renderList(TEXTS[lang]);
}
addEventListener('keydown', (e) => {
  if (e.key === 'Escape' && !('CloseWatcher' in window) && !document.querySelector('dialog[open]')) openList(false);
});
new ResizeObserver(() => root.style.setProperty('--peek', `${grab.offsetHeight}px`)).observe(grab);
// where there is room for it, the pan stays in sight while the food scrolls
const roomy = new ResizeObserver(() => {
  main.classList.toggle('roomy', main.clientHeight - $('pan').offsetHeight - grab.offsetHeight >= 220);
  main.style.setProperty('--pan', `${$('pan').offsetHeight}px`);
  shrinkPan();
});
/** The part of the scrolling that makes the pan smaller, see .roomy in style.css. */
const shrinkRange = () => 0.45 * $('pan').offsetHeight;
/** For browsers without scroll animations, and for reduced motion. */
function shrinkPan() {
  main.style.setProperty('--shrink', 1 - 0.45 * Math.min(1, Math.max(0, main.scrollTop) / shrinkRange()));
}
main.addEventListener('scroll', shrinkPan, { passive: true });
/** Back to the first food, without changing the size of the pan. */
function toTop() {
  $('tiles').scrollTop = 0;
  if (main.classList.contains('roomy')) main.scrollTop = Math.min(main.scrollTop, shrinkRange());
}
[main, $('pan'), grab].forEach((el) => roomy.observe(el));
new ResizeObserver(() => root.style.setProperty('--top', `${$('top').offsetHeight}px`)).observe($('top'));

/** Pulls something by its handle. done(distance, speed) decides what happens on letting go; a tap calls tap. */
function drag(handle, { start, move, done, tap }) {
  let from = null, last, speed, moved, ended = -Infinity;
  handle.addEventListener('pointerdown', (e) => {
    if (e.button) return;
    from = e.clientY; last = e; speed = 0; moved = false;
    // a fast flick leaves the handle before the next event
    handle.setPointerCapture(e.pointerId);
    start?.();
  });
  handle.addEventListener('pointermove', (e) => {
    if (from === null || (!moved && Math.abs(e.clientY - from) < 6)) return;
    moved = true;
    speed = (e.clientY - last.clientY) / Math.max(1, e.timeStamp - last.timeStamp);
    last = e;
    move(e.clientY - from);
  });
  const end = (e) => {
    if (from === null) return;
    const distance = e.clientY - from;
    from = null;
    // held still before letting go: not a flick
    if (moved) { ended = e.timeStamp; done(distance, e.timeStamp - last.timeStamp > 100 ? 0 : speed); }
  };
  handle.addEventListener('pointerup', end);
  handle.addEventListener('pointercancel', end);
  // the click that follows a drag is not a tap
  handle.addEventListener('click', (e) => { if (e.timeStamp - ended > 50) tap?.(); });
}
let base = 0;
const room = () => list.offsetHeight - grab.offsetHeight;
drag(grab, {
  start() { base = listOpen ? 0 : room(); },
  move(dy) {
    list.classList.add('dragging');
    list.style.transform = `translateY(${Math.min(room(), Math.max(0, base + dy))}px)`;
  },
  done(dy, speed) {
    list.classList.remove('dragging');
    openList(Math.abs(speed) > 0.4 ? speed < 0 : listOpen ? dy < 90 : dy < -90);
  },
  tap() { openList(!listOpen); },
});

// ---- who is coming ----
const guests = $('guests');
// asked once when the guests become all vegetarian, not again every time their sheet closes
let knewAboutMeat = false;

function openGuests() {
  knewAboutMeat = unwantedMeat(plan).length > 0;
  root.classList.add('covered');
  guests.classList.remove('closing');
  guests.showModal();
  guests.scrollTop = 0;
  table.start();
}
async function closeGuests() {
  if (!guests.open || guests.classList.contains('closing')) return;
  guests.classList.add('closing');
  if (!isCalm()) await new Promise((done) => setTimeout(done, 240));
  guests.close();
}
guests.addEventListener('cancel', (e) => { if (e.target === guests && e.cancelable) { e.preventDefault(); closeGuests(); } });
guests.addEventListener('close', () => {
  guests.style.translate = '';
  table.stop();
  root.classList.remove('covered');
  storage.set('welcomed', true);
  renderInstall(TEXTS[lang]);
  if (unwantedMeat(plan).length && !knewAboutMeat) $('meat').showModal();
});
guests.addEventListener('click', (e) => { if (e.target === guests) closeGuests(); });
drag(find('guests', '.drag'), {
  move(dy) { guests.style.translate = `0 ${Math.max(0, dy)}px`; },
  done(dy, speed) { if (dy > 120 || speed > 0.5) closeGuests(); else guests.style.translate = ''; },
});
$('open-guests').addEventListener('click', openGuests);
$('close-guests').addEventListener('click', closeGuests);

$('keep-meat').addEventListener('click', () => $('meat').close());
$('remove-meat').addEventListener('click', () => { $('meat').close(); update(without(plan, unwantedMeat(plan))); });

// ---- settings ----
const settings = $('settings');
$('open-settings').addEventListener('click', () => {
  root.classList.add('covered');
  settings.classList.remove('closing');
  settings.showModal();
  settings.scrollTop = 0;
});
async function closeSettings() {
  if (settings.classList.contains('closing')) return;
  settings.classList.add('closing');
  if (!isCalm()) await new Promise((done) => setTimeout(done, 240));
  settings.close();
}
settings.addEventListener('cancel', (e) => { if (e.cancelable) { e.preventDefault(); closeSettings(); } });
settings.addEventListener('close', () => root.classList.remove('covered'));
$('close-settings').addEventListener('click', closeSettings);
$('reset').addEventListener('click', () => { update({ ...plan, formula: DEFAULT_FORMULA }); $('settings-title').focus(); });

// ---- installing ----
/** Chrome and Edge hand over their install dialog in this event, when the app can be installed and is not yet. */
let installEvent = null;
// iPhones and iPads have no such dialog, only their share menu
const viaShareMenu = navigator.standalone === false;

function renderInstall(t) {
  $('install').hidden = !installEvent && !viaShareMenu;
  say(find('install', 'h3'), t.installTitle);
  say(find('install', 'small'), installEvent ? t.installNote : t.installHint);
  say(find('install', 'button'), t.install);
  find('install', 'button').hidden = !installEvent;
  // asked once, and not before the guests are settled
  $('offer').hidden = !installEvent || !!storage.get('install-asked') || !(saved || storage.get('welcomed'));
  $('offer').ariaLabel = t.installTitle;
  say(find('offer', 'b'), t.installTitle);
  say(find('offer', 'small'), t.installNote);
  say($('no-install'), t.notNow);
  say($('yes-install'), t.install);
}
async function install() {
  const event = installEvent;
  storage.set('install-asked', true);
  // it can be used only once, the browser sends a new one if it may ask again
  installEvent = null;
  renderInstall(TEXTS[lang]);
  await event?.prompt();
}
addEventListener('beforeinstallprompt', (e) => {
  e.preventDefault();
  installEvent = e;
  renderInstall(TEXTS[lang]);
});
addEventListener('appinstalled', () => {
  installEvent = null;
  renderInstall(TEXTS[lang]);
});
$('yes-install').addEventListener('click', install);
find('install', 'button').addEventListener('click', install);
$('no-install').addEventListener('click', () => { storage.set('install-asked', true); renderInstall(TEXTS[lang]); });

// ---- sharing ----
$('ask').addEventListener('click', () => open(`https://wa.me/?text=${encodeURIComponent(pollMessage(plan, lang))}`, '_blank', 'noopener'));
$('share').addEventListener('click', async () => {
  const text = listMessage(plan, lang);
  try {
    if (navigator.share) return await navigator.share({ text });
  } catch (error) {
    // the person changed their mind
    if (error.name === 'AbortError') return;
  }
  try {
    await navigator.clipboard.writeText(text);
    toast(TEXTS[lang].copied);
  } catch {
    toast(TEXTS[lang].shareFailed);
  }
});
let toastTimer;
function toast(text) {
  $('toast').textContent = text;
  $('toast').classList.add('on');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => $('toast').classList.remove('on'), 2500);
}

// ---- start ----
$('basket').inert = true;
$('toggle-list').ariaExpanded = false;
render();
renderInstall(TEXTS[lang]);
if (isShopping(plan)) openList(true);
if (!welcomed) openGuests();
requestAnimationFrame(() => requestAnimationFrame(() => root.classList.add('ready')));
document.addEventListener('visibilitychange', () => root.classList.toggle('asleep', document.hidden));
if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js');
