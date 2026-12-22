// All texts, as in the Android app's strings.xml.
const count = (n, one, other) => `${n} ${n === 1 ? one : other}`;

const en = {
  appName: 'Raclucator', whoIsComing: 'Who’s coming?',
  adults: ['Adults', 'Full portion'], children: (percent) => ['Children', percent === 50 ? 'Half portion' : `${percent} % of a portion`], vegetarians: ['Vegetarian', 'Out of everyone above'],
  fewer: (what) => `Fewer: ${what}`, more: (what) => `More: ${what}`,
  hungry: (percent) => ['Very hungry', percent === 150 ? 'Adults with 1½ portions' : `Adults with ${percent} % of a portion`], hungryCount: (n) => `${n} very hungry`, normalAppetite: 'Normal appetite',
  tabs: { cheese: 'Cheese', vegetables: 'Veg', meat: 'Meat', sides: 'Sides' }, ingredients: 'Ingredients',
  panEmpty: 'Tap something tasty', pan: (foods) => (foods ? `Raclette pan with ${foods}` : 'Empty raclette pan'), shakePan: 'Shake the pan',
  table: 'Raclette table with a plate and a little pan for each guest', anotherRound: 'Another round for everyone',
  listTitle: 'Shopping list', listEmpty: 'Fill your pan first. The list writes itself.',
  inBasket: (n, all) => `${n} of ${all} in the basket`, shareList: 'Share list', copied: 'List copied', notNeeded: (foods) => `Not needed for these guests: ${foods}`, shareFailed: 'Sharing does not work here',
  summary: (people, grills) => `for ${count(people, 'person', 'people')} around ${grills === 1 ? 'one grill' : `${grills} grills`}`,
  forPeople: (n) => `for ${count(n, 'person', 'people')}`,
  hint: { slices: (n) => `≈ ${count(n, 'slice', 'slices')}`, potatoes: (n) => `≈ ${count(n, 'small waxy one', 'small waxy ones')}`, eggs: (n) => `≈ ${count(n, 'egg', 'eggs')}`, perPerson: (n) => `${n} g per person` },
  guests: (n) => count(n, 'guest', 'guests'), vegetarianCount: (n) => `${n} vegetarian`, changeGuests: (a, b) => `Change guests: ${a}, ${b}`,
  askGuests: 'Ask the guests on WhatsApp', pollQuestion: '🧀 Raclette night! What should go into the pan?', pollAnswer: 'Reply with the numbers you like.',
  meatTitle: 'Everyone is vegetarian', meatText: (foods) => `Take the meat out of the pan? If you keep it, it stays picked (${foods}), but not on the shopping list.`,
  meatRemove: 'Remove meat', meatKeep: 'Keep', done: 'Done', fillPan: 'Fill the pan',
  amountOfCheese: (amount) => `${amount} cheese`, ofCheese: 'of cheese', nothingToBuy: 'Nothing to buy yet', allInBasket: 'All in the basket',
  thingsToBuy: (n) => count(n, 'thing to buy', 'things to buy'), showList: 'Show shopping list', hideList: 'Back to the pan',
  food: {
    raclette: 'Raclette', smoked: 'Smoked cheese', mozzarella: 'Mozzarella', goat: 'Goat’s cheese', blue: 'Blue cheese', vegan: 'Vegan cheese', potatoes: 'Potatoes', gherkins: 'Gherkins',
    pearlOnions: 'Pearl onions', bread: 'Bread', herbQuark: 'Herb quark', pineapple: 'Pineapple', mushrooms: 'Mushrooms', peppers: 'Peppers',
    sweetcorn: 'Sweetcorn', tomatoes: 'Tomatoes', redOnions: 'Red onions', broccoli: 'Broccoli', bacon: 'Bacon', ham: 'Ham', salami: 'Salami',
    chicken: 'Chicken', prawns: 'Prawns', smokedTofu: 'Smoked tofu',
    gouda: 'Gouda', camembert: 'Camembert', mountain: 'Alpine cheese', eggs: 'Eggs', pears: 'Pears', salad: 'Salad', garlicSauce: 'Garlic sauce', cocktailSauce: 'Cocktail sauce',
    cranberries: 'Cranberries', zucchini: 'Courgette', springOnions: 'Spring onions', spinach: 'Spinach', kidneyBeans: 'Kidney beans', jalapenos: 'Jalapeños', olives: 'Olives',
    beef: 'Beef', mince: 'Mince', cabanossi: 'Cabanossi', tuna: 'Tuna', salmon: 'Salmon', veggieSausages: 'Veggie sausage',
    miniCorn: 'Mini corn cobs', friedOnions: 'Fried onions', tortillaChips: 'Tortilla chips', smokyBbq: 'Smoky BBQ', honeyBbq: 'Honey BBQ', chilliBbq: 'Chilli BBQ', maultaschen: 'Maultaschen', veggieMaultaschen: 'Veggie Maultaschen', baconBits: 'Diced bacon',
  },
  installTitle: 'Raclucator as an app', installNote: 'Starts from your home screen and works offline.', install: 'Install app', notNow: 'Not now',
  installHint: 'Tap Share in your browser, then “Add to Home Screen”.',
  settings: 'Settings', back: 'Back', language: 'Language', amounts: 'Amounts per adult', amountsNote: 'Everything you pick of one kind shares its amount.',
  portion: {
    cheese: ['Cheese'], potatoes: ['Potatoes'], vegetables: ['Vegetables and fruit'], meat: ['Meat and fish', 'Not for vegetarians'], tofu: ['Meat-free alternatives', 'Only for vegetarians'],
    pickles: ['Pickles and olives'], bread: ['Bread and chips'], eggs: ['Eggs', 'One egg is about 60 g'], salad: ['Salad'], dip: ['Sauces and dips'], topping: ['Fried onions'],
  },
  portions: 'Portions', portionsNote: 'Compared with one adult', child: ['Child'], hungryAdult: ['Very hungry adult'], reset: 'Back to the usual amounts',
};

const de = {
  appName: 'Raclucator', whoIsComing: 'Wer kommt?',
  adults: ['Erwachsene', 'Ganze Portion'], children: (percent) => ['Kinder', percent === 50 ? 'Halbe Portion' : `${percent} % einer Portion`], vegetarians: ['Vegetarisch', 'Von allen oben'],
  fewer: (what) => `Weniger: ${what}`, more: (what) => `Mehr: ${what}`,
  hungry: (percent) => ['Sehr hungrig', percent === 150 ? 'Erwachsene mit 1½ Portionen' : `Erwachsene mit ${percent} % einer Portion`], hungryCount: (n) => `${n} sehr hungrig`, normalAppetite: 'Normaler Hunger',
  tabs: { cheese: 'Käse', vegetables: 'Gemüse', meat: 'Fleisch', sides: 'Beilagen' }, ingredients: 'Zutaten',
  panEmpty: 'Tipp auf etwas Leckeres', pan: (foods) => (foods ? `Raclette-Pfännchen mit ${foods}` : 'Leeres Raclette-Pfännchen'), shakePan: 'Pfännchen schütteln',
  table: 'Raclette-Tisch mit Teller und Pfännchen für jeden Gast', anotherRound: 'Noch eine Runde für alle',
  listTitle: 'Einkaufsliste', listEmpty: 'Füll zuerst dein Pfännchen. Die Liste schreibt sich dann selbst.',
  inBasket: (n, all) => `${n} von ${all} im Korb`, shareList: 'Liste teilen', copied: 'Liste kopiert', notNeeded: (foods) => `Für diese Gäste nicht nötig: ${foods}`, shareFailed: 'Teilen geht hier nicht',
  summary: (people, grills) => `für ${count(people, 'Person', 'Personen')} an ${grills === 1 ? 'einem Gerät' : `${grills} Geräten`}`,
  forPeople: (n) => `für ${count(n, 'Person', 'Personen')}`,
  hint: { slices: (n) => `≈ ${count(n, 'Scheibe', 'Scheiben')}`, potatoes: (n) => `≈ ${n} kleine, festkochend`, eggs: (n) => `≈ ${count(n, 'Ei', 'Eier')}`, perPerson: (n) => `${n} g pro Person` },
  guests: (n) => count(n, 'Gast', 'Gäste'), vegetarianCount: (n) => `${n} vegetarisch`, changeGuests: (a, b) => `Gäste ändern: ${a}, ${b}`,
  askGuests: 'Gäste per WhatsApp fragen', pollQuestion: '🧀 Raclette-Abend! Was soll ins Pfännchen?', pollAnswer: 'Antworte mit den Nummern, die du magst.',
  meatTitle: 'Alle sind vegetarisch', meatText: (foods) => `Soll das Fleisch aus dem Pfännchen? Wenn du es behältst, bleibt es ausgewählt (${foods}), steht aber nicht auf der Einkaufsliste.`,
  meatRemove: 'Fleisch entfernen', meatKeep: 'Behalten', done: 'Fertig', fillPan: 'Pfännchen füllen',
  amountOfCheese: (amount) => `${amount} Käse`, ofCheese: 'Käse', nothingToBuy: 'Noch nichts zu kaufen', allInBasket: 'Alles im Korb',
  thingsToBuy: (n) => count(n, 'Sache zu kaufen', 'Sachen zu kaufen'), showList: 'Einkaufsliste zeigen', hideList: 'Zurück zum Pfännchen',
  food: {
    raclette: 'Raclette', smoked: 'Räucherkäse', mozzarella: 'Mozzarella', goat: 'Ziegenkäse', blue: 'Blauschimmelkäse', vegan: 'Veganer Käse', potatoes: 'Kartoffeln',
    gherkins: 'Gewürzgurken', pearlOnions: 'Silberzwiebeln', bread: 'Brot', herbQuark: 'Kräuterquark', pineapple: 'Ananas', mushrooms: 'Champignons',
    peppers: 'Paprika', sweetcorn: 'Mais', tomatoes: 'Tomaten', redOnions: 'Rote Zwiebeln', broccoli: 'Brokkoli', bacon: 'Speck', ham: 'Schinken',
    salami: 'Salami', chicken: 'Hähnchen', prawns: 'Garnelen', smokedTofu: 'Räuchertofu',
    gouda: 'Gouda', camembert: 'Camembert', mountain: 'Bergkäse', eggs: 'Eier', pears: 'Birnen', salad: 'Feldsalat', garlicSauce: 'Knoblauchsauce', cocktailSauce: 'Cocktailsauce',
    cranberries: 'Preiselbeeren', zucchini: 'Zucchini', springOnions: 'Lauchzwiebeln', spinach: 'Spinat', kidneyBeans: 'Kidneybohnen', jalapenos: 'Jalapeños', olives: 'Oliven',
    beef: 'Rinderfilet', mince: 'Hackfleisch', cabanossi: 'Cabanossi', tuna: 'Thunfisch', salmon: 'Lachs', veggieSausages: 'Veggie-Wurst',
    miniCorn: 'Mini-Maiskolben', friedOnions: 'Röstzwiebeln', tortillaChips: 'Tortilla-Chips', smokyBbq: 'BBQ rauchig', honeyBbq: 'BBQ Honig', chilliBbq: 'BBQ Chili', maultaschen: 'Maultaschen', veggieMaultaschen: 'Veggie-Maultaschen', baconBits: 'Speckwürfel',
  },
  installTitle: 'Raclucator als App', installNote: 'Startet vom Startbildschirm und geht auch ohne Internet.', install: 'App installieren', notNow: 'Nicht jetzt',
  installHint: 'Tippe im Browser auf „Teilen“ und dann auf „Zum Home-Bildschirm“.',
  settings: 'Einstellungen', back: 'Zurück', language: 'Sprache', amounts: 'Mengen pro Erwachsenem', amountsNote: 'Alles Ausgewählte einer Art teilt sich die Menge.',
  portion: {
    cheese: ['Käse'], potatoes: ['Kartoffeln'], vegetables: ['Gemüse und Obst'], meat: ['Fleisch und Fisch', 'Nicht für Vegetarier'], tofu: ['Vegetarische Alternativen', 'Nur für Vegetarier'],
    pickles: ['Eingelegtes und Oliven'], bread: ['Brot und Chips'], eggs: ['Eier', 'Ein Ei wiegt etwa 60 g'], salad: ['Salat'], dip: ['Saucen und Dips'], topping: ['Röstzwiebeln'],
  },
  portions: 'Portionen', portionsNote: 'Im Vergleich zu einem Erwachsenen', child: ['Kind'], hungryAdult: ['Sehr hungriger Erwachsener'], reset: 'Übliche Mengen wiederherstellen',
};

export const TEXTS = { en, de };
export const LANGUAGES = { de: 'Deutsch', en: 'English' };

/** "300 g", or from a kilo on "1.3 kg", rounded up. */
export const weight = (grams, lang) =>
  grams < 1000 ? `${grams} g` : `${(Math.ceil(grams / 100) / 10).toLocaleString(lang, { maximumFractionDigits: 1 })} kg`;
