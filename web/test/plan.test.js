// The same cases as RaclettePlanTest.kt in the Android app.
import assert from 'node:assert/strict';
import test from 'node:test';
import { pollMessage } from '../js/message.js';
import {
  DEFAULT_PLAN as plan, MAX_PEOPLE, ORDER, FOODS, cheeseGrams, gramsOf, grillsFor, isShopping, isUsual, peopleOf, planFrom, poll, shoppingList, toggle, toggleDone,
  unwantedMeat, withFormula, withGuests, without, notNeeded, withoutTooLittle,
} from '../js/plan.js';

const item = (p, id) => shoppingList(p).find((i) => i.id === id);
const portions = (p) => shoppingList(p).map((i) => FOODS[i.id].portion);

test('four adults and two children need one kilo of cheese', () => {
  assert.equal(cheeseGrams(plan), 1000);
  assert.deepEqual(item(plan, 'raclette').hint, { kind: 'slices', count: 40 });
  assert.equal(gramsOf(plan, 'potatoes'), 1250);
  assert.deepEqual(item(plan, 'potatoes').hint, { kind: 'potatoes', count: 16 });
});

test('foods of one kind share the portion', () => {
  assert.equal(gramsOf(plan, 'mushrooms'), 300);
  assert.equal(gramsOf(toggle(plan, 'tomatoes'), 'mushrooms'), 230);
  assert.equal(cheeseGrams(toggle(plan, 'goat')), 1000);
});

test('very hungry adults eat half a portion more', () => {
  assert.equal(cheeseGrams(withGuests(plan, { hungry: 2 })), 1200);
  assert.equal(withGuests(plan, { hungry: 99 }).hungry, 4);
  assert.equal(withGuests(withGuests(plan, { hungry: 4 }), { adults: 2 }).hungry, 2);
});

test('meat is only for the others and tofu only for vegetarians', () => {
  const withTofu = toggle(plan, 'smokedTofu');
  assert.equal(gramsOf(withTofu, 'bacon'), 250);
  assert.deepEqual(item(withTofu, 'bacon').hint, { kind: 'perPerson', count: 50 });
  assert.equal(gramsOf(withTofu, 'smokedTofu'), 90);
  assert.ok(!portions(withGuests(withTofu, { vegetarians: 6 })).includes('meat'));
  assert.ok(!portions(toggle(withGuests(plan, { vegetarians: 0 }), 'smokedTofu')).includes('tofu'));
});

test('guests stay in range', () => {
  assert.equal(withGuests(plan, { adults: 0 }).adults, 1);
  assert.equal(withGuests(plan, { children: -1 }).children, 0);
  assert.equal(withGuests(plan, { adults: 99 }).adults, MAX_PEOPLE);
  // fewer guests than vegetarians: the vegetarians follow
  assert.equal(withGuests(withGuests(plan, { vegetarians: 6 }), { adults: 1, children: 0 }).vegetarians, 1);
});

test('one grill for eight people', () => {
  assert.equal(grillsFor(8), 1);
  assert.equal(grillsFor(9), 2);
});

test('shopping starts with the first tick and ends with the last', () => {
  assert.equal(isShopping(plan), false);
  assert.equal(isShopping(toggleDone(plan, 'raclette')), true);
  assert.equal(isShopping({ ...plan, done: plan.picks }), false);
});

test('list follows shop order and forgets removed foods', () => {
  const foods = shoppingList(plan).map((i) => i.id);
  assert.deepEqual(foods, ORDER.filter((id) => foods.includes(id)));
  const removed = toggle(toggleDone(plan, 'bacon'), 'bacon');
  assert.equal(item(toggle(removed, 'bacon'), 'bacon').done, false);
  assert.deepEqual(shoppingList({ ...plan, picks: [] }), []);
});

test('the poll numbers everything in the pan once, group by group', () => {
  const groups = poll(plan);
  assert.deepEqual([...groups.keys()], ['cheese', 'sides', 'vegetables', 'meat']);
  const all = [...groups.values()].flat();
  assert.deepEqual(all.map((c) => c.number), plan.picks.map((_, i) => i + 1));
  assert.deepEqual(new Set(all.map((c) => c.id)), new Set(plan.picks));
});

test('meat is unwanted when everybody is vegetarian', () => {
  assert.deepEqual(unwantedMeat(plan), []);
  const veggie = withGuests(toggleDone(plan, 'bacon'), { vegetarians: 6 });
  assert.deepEqual(unwantedMeat(veggie), ['bacon', 'salami']);
  assert.ok(!portions(veggie).includes('meat'));
  const rest = without(veggie, unwantedMeat(veggie));
  assert.deepEqual(rest.picks, plan.picks.filter((id) => id !== 'bacon' && id !== 'salami'));
  assert.deepEqual(rest.done, []);
});

test('twenty-six guests fit, however many are children', () => {
  const party = withGuests(plan, { adults: 20, children: 6 });
  assert.equal(peopleOf(party), 26);
  assert.equal(grillsFor(peopleOf(party)), 4);
  assert.equal(peopleOf(withGuests(party, { children: 99 })), 26);
  assert.equal(peopleOf(withGuests(plan, { adults: 99 })), 26);
});

test('a saved plan comes back, and a broken one does not break the app', () => {
  const saved = toggleDone(withGuests(plan, { adults: 9 }), 'raclette');
  assert.deepEqual(planFrom(JSON.parse(JSON.stringify(saved))), saved);
  assert.deepEqual(planFrom(null), { ...plan });
  assert.deepEqual(planFrom({ adults: 'x', hungry: 1.5, picks: ['raclette', 'pizza', 'constructor'], done: 3 }), { ...plan, picks: ['raclette'] });
});

test('the question to the guests has the amounts, but no 0 g', () => {
  const four = planFrom({ adults: 4, children: 2, vegetarians: 0, picks: ['raclette', 'potatoes', 'smokedTofu'], done: [] });
  assert.equal(pollMessage(four, 'de'), `🧀 Raclette-Abend! Was soll ins Pfännchen?

*Käse*
1. Raclette (1 kg)

*Beilagen*
2. Kartoffeln (1,3 kg)

*Fleisch*
3. Räuchertofu

Antworte mit den Nummern, die du magst.`);
});

test('the formula can be changed and put back', () => {
  const more = withFormula(plan, { grams: { cheese: 250 }, child: 100, hungry: 200 });
  assert.equal(cheeseGrams(more), 1500);
  assert.equal(cheeseGrams(withGuests(more, { hungry: 1 })), 1750);
  assert.ok(isUsual(withFormula(withFormula(plan, { grams: { cheese: 250 } }), { grams: { cheese: 200 } }).formula));
  assert.equal(withFormula(plan, { grams: { bread: 9999 } }).formula.grams.bread, 500);
  assert.deepEqual(planFrom(JSON.parse(JSON.stringify(more))), more);
  assert.ok(isUsual(planFrom({ formula: { grams: { cheese: 'a lot', sand: 5 }, child: null } }).formula));
});

test('eggs are counted', () => {
  assert.deepEqual(item(toggle(plan, 'eggs'), 'eggs').hint, { kind: 'eggs', count: 5 });
});

test('a tick goes when more is needed, and stays when less is', () => {
  const bought = toggleDone(plan, 'raclette');
  assert.deepEqual(withoutTooLittle(withGuests(bought, { adults: 20 }), bought).done, []);
  assert.deepEqual(withoutTooLittle(withGuests(bought, { adults: 2 }), bought).done, ['raclette']);
  assert.deepEqual(withoutTooLittle(bought, plan).done, ['raclette']);
});

test('picked food that nobody eats is named', () => {
  assert.deepEqual(notNeeded(plan), []);
  assert.deepEqual(notNeeded(toggle(withGuests(plan, { vegetarians: 0 }), 'smokedTofu')), ['smokedTofu']);
});
