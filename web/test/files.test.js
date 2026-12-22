import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import test from 'node:test';
import { FOODS } from '../js/plan.js';
import { TEXTS } from '../js/text.js';
import { stamped } from '../tools/stamp.js';

test('sw.js knows the current files (if not: npm run stamp)', () => {
  assert.equal(readFileSync(new URL('../sw.js', import.meta.url), 'utf8'), stamped());
});

test('both languages have the same texts, and a name for every food', () => {
  const shape = (x) => (x && typeof x === 'object' ? Object.fromEntries(Object.keys(x).sort().map((k) => [k, shape(x[k])])) : typeof x);
  assert.deepEqual(shape(TEXTS.de), shape(TEXTS.en));
  assert.deepEqual(Object.keys(TEXTS.en.food).sort(), Object.keys(FOODS).sort());
});

test('every picture named in the manifest is there, with the size it says', () => {
  const { icons, screenshots } = JSON.parse(readFileSync(new URL('../manifest.webmanifest', import.meta.url), 'utf8'));
  for (const { src, sizes } of [...icons, ...screenshots]) {
    const png = readFileSync(new URL(`../${src}`, import.meta.url));
    assert.equal(`${png.readUInt32BE(16)}x${png.readUInt32BE(20)}`, sizes, src);
  }
});
