// Takes the pictures in screens/ for the README and the browser's install dialog: npm run screens
import { fileURLToPath } from 'node:url';
import { serve } from '../tools/serve.js';
import { evening, sleep, startBrowser } from './browser.js';

const [browser, server] = await Promise.all([startBrowser(), serve(0)]);
const phone = { width: 390, height: 844, scale: 2 };
async function take(name, options, tap) {
  const page = await browser.open(server.url, options);
  if (tap) await page.tap(tap);
  // until everybody is served and the cheese has melted
  await sleep(4500);
  await page.picture(fileURLToPath(new URL(`../screens/${name}.png`, import.meta.url)));
  await page.close();
}
await Promise.all([
  take('guests', { ...phone, plan: evening() }, '#open-guests'),
  take('pan', { ...phone, plan: evening({ picks: ['raclette', 'blue', 'potatoes', 'gherkins', 'pearlOnions', 'garlicSauce', 'smokyBbq', 'chilliBbq', 'mushrooms', 'peppers', 'sweetcorn', 'bacon', 'salami', 'friedOnions'] }) }),
  take('list', { ...phone, plan: evening({ done: ['raclette', 'gherkins'] }) }),
  take('party', { ...phone, dark: true, plan: evening({ adults: 18, children: 6, vegetarians: 5, hungry: 3 }) }, '#open-guests'),
  take('settings', { ...phone, plan: evening() }, '#open-settings'),
  take('wide', { width: 1280, height: 800, scale: 1, plan: evening({ picks: ['raclette', 'potatoes', 'bread', 'gherkins', 'salad', 'herbQuark', 'mushrooms', 'broccoli', 'peppers', 'salmon'] }) }),
]);
await Promise.all([browser.stop(), server.stop()]);
