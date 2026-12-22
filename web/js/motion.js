// Small helpers around the Web Animations API. Only transform and opacity are ever animated.
const calm = matchMedia('(prefers-reduced-motion: reduce)');
export const isCalm = () => calm.matches;
export const wait = (ms) => new Promise((done) => setTimeout(done, isCalm() ? 0 : ms));

/** Half a wave for the part of t between from and to: up and down again, and still outside of it. */
export const hop = (t, from = 0, to = 1) => Math.sin(Math.min(1, Math.max(0, (t - from) / (to - from))) * Math.PI);

export const EASE = 'cubic-bezier(.42,0,.58,1)';
export const STRETCHY = 'cubic-bezier(.3,1.35,.5,1)';

/** Plays frame(t) for t from 0 to 1. Resolves when it is over, also when something else takes its place. */
export function play(el, name, frame, options, steps = 24) {
  el.getAnimations().forEach((a) => a.id === name && a.cancel());
  if (isCalm()) return Promise.resolve();
  const animation = el.animate(Array.from({ length: steps + 1 }, (_, i) => frame(i / steps)), options);
  animation.id = name;
  return animation.finished.catch(() => {});
}

export const buzz = () => navigator.vibrate?.(10);

/** An element from markup. */
export function make(markup) {
  const t = document.createElement('template');
  t.innerHTML = markup;
  return t.content.firstElementChild;
}
export const picture = (symbol, color = '') =>
  `<svg viewBox="-24 -24 48 48" aria-hidden="true"${color && ` style="color:${color}"`}><use href="#i-${symbol}"/></svg>`;
export const setPicture = (svg, symbol) => svg.firstElementChild.setAttribute('href', `#i-${symbol}`);

/** Scales the drawing, made in design units, to the size of its box. With zoom, because browsers may stretch a transformed one like a photo. */
export function fit(box, width) {
  const inner = box.firstElementChild;
  new ResizeObserver(([entry]) => { inner.style.zoom = entry.contentRect.width / width; }).observe(box);
}
