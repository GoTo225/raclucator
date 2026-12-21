// The two texts that leave the app: the question to the guests, and the shopping list.
import { gramsOf, peopleOf, poll, shoppingList } from './plan.js';
import { TEXTS, weight } from './text.js';

/** WhatsApp lets nobody fill in one of its own polls, so this is a message with numbered choices. */
export function pollMessage(plan, lang) {
  const t = TEXTS[lang];
  const line = ({ number, id }) => {
    const grams = gramsOf(plan, id);
    return `${number}. ${t.food[id]}${grams ? ` (${weight(grams, lang)})` : ''}`;
  };
  const groups = [...poll(plan)].map(([tab, foods]) => `*${t.tabs[tab]}*\n${foods.map(line).join('\n')}`);
  return [t.pollQuestion, ...groups, t.pollAnswer].join('\n\n');
}

export function listMessage(plan, lang) {
  const t = TEXTS[lang];
  const lines = shoppingList(plan).map((i) => `${i.done ? '✓' : '•'} ${weight(i.grams, lang)} ${t.food[i.id]}`);
  return `Raclette ${t.forPeople(peopleOf(plan))}\n\n${lines.join('\n')}`;
}
