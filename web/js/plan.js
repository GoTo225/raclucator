// The calculation, the same as model/RaclettePlan.kt in the Android app. A plan is plain data and never changes.

/** Foods of one kind share this many grams per adult between them, unless the formula says otherwise. */
export const GRAMS = { cheese: 200, potatoes: 250, vegetables: 180, meat: 120, tofu: 100, pickles: 60, bread: 60, eggs: 60, salad: 40, dip: 60, topping: 20 };

/** How much everybody eats. grams has only what differs from the usual, child and hungry are percent of an adult's portion. */
export const DEFAULT_FORMULA = Object.freeze({ grams: Object.freeze({}), child: 50, hungry: 150 });
export const STEP = 10;
export const RANGE = { grams: [10, 500], child: [10, 100], hungry: [100, 300] };

const food = (tab, portion, symbol, color) => ({ tab, portion, symbol, color });

/** In shopping list order. */
export const FOODS = {
  raclette: food('cheese', 'cheese', 'cheese', '#FFC93C'),
  smoked: food('cheese', 'cheese', 'cheese', '#E8A040'),
  mozzarella: food('cheese', 'cheese', 'cheese', '#FFF6DF'),
  goat: food('cheese', 'cheese', 'cheese', '#F7EBCB'),
  blue: food('cheese', 'cheese', 'blue', '#F5E9BE'),
  vegan: food('cheese', 'cheese', 'cheese', '#FFDF85'),
  gouda: food('cheese', 'cheese', 'cheese', '#FFB53C'),
  camembert: food('cheese', 'cheese', 'cheese', '#FFF9EC'),
  mountain: food('cheese', 'cheese', 'cheese', '#F2D27A'),
  potatoes: food('sides', 'potatoes', 'potato'),
  gherkins: food('sides', 'pickles', 'gherkin'),
  pearlOnions: food('sides', 'pickles', 'pearl'),
  bread: food('sides', 'bread', 'bread'),
  herbQuark: food('sides', 'dip', 'quark'),
  pineapple: food('sides', 'vegetables', 'pineapple'),
  eggs: food('sides', 'eggs', 'egg'),
  pears: food('sides', 'vegetables', 'pear'),
  salad: food('sides', 'salad', 'lettuce'),
  garlicSauce: food('sides', 'dip', 'garlicdip'),
  cocktailSauce: food('sides', 'dip', 'cocktail'),
  cranberries: food('sides', 'dip', 'cranberry'),
  friedOnions: food('sides', 'topping', 'friedonion'),
  tortillaChips: food('sides', 'bread', 'chips'),
  smokyBbq: food('sides', 'dip', 'bbqsmoky'),
  honeyBbq: food('sides', 'dip', 'bbqhoney'),
  chilliBbq: food('sides', 'dip', 'bbqchili'),
  mushrooms: food('vegetables', 'vegetables', 'mushroom'),
  peppers: food('vegetables', 'vegetables', 'pepper'),
  sweetcorn: food('vegetables', 'vegetables', 'corn'),
  tomatoes: food('vegetables', 'vegetables', 'tomato'),
  redOnions: food('vegetables', 'vegetables', 'onion'),
  broccoli: food('vegetables', 'vegetables', 'broccoli'),
  zucchini: food('vegetables', 'vegetables', 'zucchini'),
  springOnions: food('vegetables', 'vegetables', 'spring'),
  spinach: food('vegetables', 'vegetables', 'spinach'),
  kidneyBeans: food('vegetables', 'vegetables', 'beans'),
  jalapenos: food('vegetables', 'pickles', 'jalapeno'),
  olives: food('vegetables', 'pickles', 'olive'),
  miniCorn: food('vegetables', 'pickles', 'minicorn'),
  bacon: food('meat', 'meat', 'bacon'),
  ham: food('meat', 'meat', 'ham'),
  salami: food('meat', 'meat', 'salami'),
  chicken: food('meat', 'meat', 'chicken'),
  prawns: food('meat', 'meat', 'shrimp'),
  smokedTofu: food('meat', 'tofu', 'tofu'),
  beef: food('meat', 'meat', 'beef'),
  mince: food('meat', 'meat', 'mince'),
  cabanossi: food('meat', 'meat', 'cabanossi'),
  tuna: food('meat', 'meat', 'tuna'),
  salmon: food('meat', 'meat', 'salmon'),
  veggieSausages: food('meat', 'tofu', 'veggiesausage'),
  maultaschen: food('meat', 'meat', 'maultaschen'),
  veggieMaultaschen: food('meat', 'tofu', 'veggiemaultaschen'),
  baconBits: food('meat', 'meat', 'baconbits'),
};
export const ORDER = Object.keys(FOODS);
export const TABS = ['cheese', 'vegetables', 'meat', 'sides'];
export const MAX_PEOPLE = 26;
export const PEOPLE_PER_GRILL = 8;
/** Keeps 200.00000001 from being rounded up to 210. */
const ROUNDING_SLACK = 1e-6;

export const DEFAULT_PLAN = Object.freeze({
  adults: 4, children: 2, vegetarians: 1, hungry: 0, formula: DEFAULT_FORMULA,
  picks: ['raclette', 'potatoes', 'gherkins', 'pearlOnions', 'mushrooms', 'peppers', 'sweetcorn', 'bacon', 'salami'],
  done: [],
});

const clamp = (n, min, max) => Math.min(max, Math.max(min, n));
const inShopOrder = (foods) => ORDER.filter((id) => foods.includes(id));

export const isCheese = (id) => FOODS[id].portion === 'cheese';
export const peopleOf = (plan) => plan.adults + plan.children;
export const grillsFor = (people) => Math.ceil(people / PEOPLE_PER_GRILL);

function eatersOf(plan, id) {
  const { portion } = FOODS[id];
  if (portion === 'meat') return peopleOf(plan) - plan.vegetarians;
  return portion === 'tofu' ? plan.vegetarians : peopleOf(plan);
}

export const gramsPerAdult = (formula, portion) => formula.grams[portion] ?? GRAMS[portion];

/** Grams to buy, rounded up to the next 10 g. */
export function gramsOf(plan, id) {
  const { portion } = FOODS[id];
  const portions = plan.adults + (plan.children * plan.formula.child + plan.hungry * (plan.formula.hungry - 100)) / 100;
  const share = eatersOf(plan, id) / peopleOf(plan) / plan.picks.filter((p) => FOODS[p].portion === portion).length;
  return Math.ceil((gramsPerAdult(plan.formula, portion) * portions * share) / 10 - ROUNDING_SLACK) * 10;
}

function hintFor(plan, id, grams) {
  const { portion } = FOODS[id];
  if (portion === 'cheese') return { kind: 'slices', count: Math.ceil(grams / 25) };
  if (portion === 'potatoes') return { kind: 'potatoes', count: Math.ceil(grams / 80) };
  if (portion === 'eggs') return { kind: 'eggs', count: Math.ceil(grams / 60) };
  return { kind: 'perPerson', count: Math.round(grams / eatersOf(plan, id)) };
}

export const shoppingList = (plan) =>
  inShopOrder(plan.picks)
    .map((id) => ({ id, grams: gramsOf(plan, id) }))
    .filter(({ grams }) => grams > 0)
    .map(({ id, grams }) => ({ id, grams, hint: hintFor(plan, id, grams), done: plan.done.includes(id) }));

export const cheeseGrams = (plan) => plan.picks.filter(isCheese).reduce((sum, id) => sum + gramsOf(plan, id), 0);

/** Something is in the basket and something is still missing: the app then opens on the list. */
/** Picked, but nobody who is coming eats it. */
export const notNeeded = (plan) => inShopOrder(plan.picks).filter((id) => gramsOf(plan, id) === 0);

/** What is in the basket is no longer enough when more of it is needed than before. */
export const withoutTooLittle = (plan, before) => ({ ...plan, done: plan.done.filter((id) => gramsOf(plan, id) <= gramsOf(before, id)) });

export function isShopping(plan) {
  const list = shoppingList(plan);
  return list.some((i) => i.done) && list.some((i) => !i.done);
}

/** Meat that was picked although everybody is vegetarian. It is not on the shopping list. */
export const unwantedMeat = (plan) =>
  plan.vegetarians === peopleOf(plan) ? plan.picks.filter((id) => FOODS[id].portion === 'meat') : [];

/** What is in the pan by group, numbered from 1, for the guests to choose from. */
export function poll(plan) {
  const groups = new Map();
  inShopOrder(plan.picks).forEach((id, i) => {
    const { tab } = FOODS[id];
    if (!groups.has(tab)) groups.set(tab, []);
    groups.get(tab).push({ number: i + 1, id });
  });
  return groups;
}

export function withGuests(plan, change) {
  const next = { ...plan, ...change };
  const adults = clamp(next.adults, 1, MAX_PEOPLE);
  const children = clamp(next.children, 0, MAX_PEOPLE - adults);
  return { ...next, adults, children, vegetarians: clamp(next.vegetarians, 0, adults + children), hungry: clamp(next.hungry, 0, adults) };
}

export const without = (plan, foods) => ({
  ...plan, picks: plan.picks.filter((id) => !foods.includes(id)), done: plan.done.filter((id) => !foods.includes(id)),
});
export const toggle = (plan, id) => (plan.picks.includes(id) ? without(plan, [id]) : { ...plan, picks: [...plan.picks, id] });
export const toggleDone = (plan, id) => ({
  ...plan, done: plan.done.includes(id) ? plan.done.filter((d) => d !== id) : [...plan.done, id],
});

/** The formula with other grams for some kinds, or other percentages, all kept in range. */
export function withFormula(plan, change) {
  const { child, hungry, grams } = { ...plan.formula, ...change, grams: { ...plan.formula.grams, ...change.grams } };
  const changed = Object.entries(grams).map(([portion, g]) => [portion, clamp(g, ...RANGE.grams)]).filter(([portion, g]) => g !== GRAMS[portion]);
  return { ...plan, formula: { grams: Object.fromEntries(changed), child: clamp(child, ...RANGE.child), hungry: clamp(hungry, ...RANGE.hungry) } };
}
export const isUsual = ({ grams, child, hungry }) => !Object.keys(grams).length && child === DEFAULT_FORMULA.child && hungry === DEFAULT_FORMULA.hungry;

/** A saved plan, with whatever is broken or unknown replaced by the default. */
export function planFrom(saved) {
  const foods = (list, fallback) => (Array.isArray(list) ? [...new Set(list)].filter((id) => Object.hasOwn(FOODS, id)) : fallback);
  const count = (n, fallback) => (Number.isInteger(n) ? n : fallback);
  const d = DEFAULT_PLAN, f = saved?.formula;
  const grams = Object.fromEntries(Object.keys(GRAMS).map((portion) => [portion, count(f?.grams?.[portion], GRAMS[portion])]));
  const { formula } = withFormula(d, { grams, child: count(f?.child, DEFAULT_FORMULA.child), hungry: count(f?.hungry, DEFAULT_FORMULA.hungry) });
  return withGuests({
    formula,
    picks: foods(saved?.picks, d.picks),
    done: foods(saved?.done, d.done),
  }, {
    adults: count(saved?.adults, d.adults), children: count(saved?.children, d.children), vegetarians: count(saved?.vegetarians, d.vegetarians),
    hungry: count(saved?.hungry, d.hungry),
  });
}
