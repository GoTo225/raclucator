// Uses the whole app in a real browser: npm run check. Pictures of what it saw are in browser/shots afterwards.
// The app is served from a subfolder, as on GitHub Pages.
import assert from 'node:assert/strict';
import { after, before, describe, it } from 'node:test';
import { serve } from '../tools/serve.js';
import { evening, sleep, startBrowser } from './browser.js';

let browser, server;
before(async () => { [browser, server] = await Promise.all([startBrowser(), serve(0, '/some/folder/')]); });
after(async () => { await browser?.stop(); await server?.stop(); });

/** One visit to the app. It also fails when the console has an error or another server is asked for something. */
const check = (name, options, visit) => it(name, async () => {
  const page = await browser.open(options.url ?? server.url, options);
  try {
    await visit(page);
    assert.deepEqual(page.problems, []);
  } finally {
    await page.close();
  }
});
const listIsOpen = () => document.documentElement.classList.contains('list-open');
const listIsClosed = () => !document.documentElement.classList.contains('list-open');
/** Whether the list is on top at these places, each a part of its width and height. */
const listIsOnTop = (page, places) => page.js((places) => {
  // the browser looks through inert elements, though people still see them
  const inert = $$('[inert]');
  inert.forEach((el) => { el.inert = false; });
  const r = $('#list').getBoundingClientRect();
  const onTop = places.every(([x, y]) => $('#list').contains(document.elementFromPoint(r.x + r.width * x, r.y + r.height * y)));
  inert.forEach((el) => { el.inert = true; });
  return onTop;
}, places);
const saved = () => JSON.parse(localStorage['raclucator-plan']);

describe('Raclucator', { concurrency: 4 }, () => {
  check('a first visit starts with the guests', {}, async (page) => {
    await page.until('the guests sheet', () => $('#guests').open);
    for (let i = 0; i < 2; i++) await page.tap('.counter:nth-child(4) .more');
    await page.until('1.2 kg of cheese for two very hungry adults', () => $('.chip').textContent.startsWith('1.2 kg'));
    await page.until('two bigger pans', () => $$('.seat.here.hungry').length === 2);
    await page.until('six served guests', () => $$('.seat.melted').length === 6);
    await page.shot('guests');
    await page.tap('#table', 0.5, 0.9);
    await page.until('another round', () => $('#table').getAnimations({ subtree: true }).some((a) => ['carry', 'shake'].includes(a.id)) || $$('.seat.here:not(.melted)').length > 0);
    await page.tap('#close-guests');
    await page.until('the sheet closes', () => !$('#guests').open);
    await page.until('the table rests when nobody sees it', () => !$('#table').getAnimations({ subtree: true }).some((a) => a.playState === 'running'));
  });

  check('the pan reacts to taps', { plan: evening() }, async (page) => {
    await sleep(2500);
    await page.shot('pan');
    await page.tap('#pan .hit', 0.4, 0.4);
    await page.until('a toss', () => $('#pan').getAnimations({ subtree: true }).some((a) => a.id === 'toss'));
    await page.tap('#pan .hit', 329 / 390, 265 / 330);
    await page.until('the potatoes hop', () => $('#pan').getAnimations({ subtree: true }).some((a) => a.id === 'hop'));
    await page.tap('.tile:nth-child(2)');
    await page.until('a second cheese', () => JSON.parse(localStorage['raclucator-plan']).picks.includes('smoked'));
  });

  check('the question to the guests goes to WhatsApp', { plan: evening() }, async (page) => {
    await page.tap('#ask');
    const message = await page.js(() => window.opened);
    assert.ok(message.startsWith('https://wa.me/?text=🧀'), message);
    assert.match(message, /1\. Raclette.*\(1 kg\)/);
  });

  check('the list opens by dragging, and nothing covers it', { plan: evening() }, async (page) => {
    const [x, y] = await page.place('#grab', 0.2, 0.3);
    await page.mouse('mousePressed', x, y);
    for (let i = 1; i < 9; i++) { await page.mouse('mouseMoved', x, y - i * 40); await sleep(16); }
    await page.mouse('mouseReleased', x, y - 320);
    await page.until('the list opens', listIsOpen);
    await page.place('#list');
    assert.ok(await listIsOnTop(page, [[0.2, 0.05], [0.5, 0.15], [0.5, 0.3], [0.5, 0.5], [0.5, 0.8]]), 'something covers the list');
  });

  check('a pull that is held and let go does not open the list', { plan: evening() }, async (page) => {
    const [x, y] = await page.place('#grab', 0.2, 0.3);
    await page.mouse('mousePressed', x, y);
    for (let i = 1; i < 6; i++) await page.mouse('mouseMoved', x, y - i * 10);
    await sleep(400);
    await page.mouse('mouseReleased', x, y - 50);
    await sleep(400);
    assert.ok(await page.js(listIsClosed));
  });

  check('ticks are shared, and still there after a restart', { plan: evening({ hungry: 2 }) }, async (page) => {
    await page.tap('#toggle-list');
    await page.until('the list opens', listIsOpen);
    await page.tap('.item:nth-child(1)');
    await page.tap('.item:nth-child(3)');
    await page.until('two ticks', () => $$('.item[aria-checked=true]').length === 2);
    await sleep(500);
    await page.shot('list');
    await page.js(() => { Object.defineProperty(navigator, 'share', { value: async ({ text }) => { window.shared = text; }, configurable: true }); });
    await page.tap('#share');
    await page.until('the shared list has ticks', () => window.shared?.includes('✓'));
    await page.reload();
    assert.ok(await page.js(listIsOpen), 'it opens on the list');
    assert.equal(await page.js(() => $$('.item[aria-checked=true]').length), 2);
    assert.equal((await page.js(saved)).hungry, 2);
  });

  check('the list works with the keyboard, and the pan rests under it', { plan: evening() }, async (page) => {
    await page.until('steam', () => $('.steam').getAnimations()[0]?.playState === 'running');
    await page.js(() => $('#toggle-list').focus());
    await page.key('Enter', 13, '\r');
    await page.until('the list opens', listIsOpen);
    await page.until('the steam rests', () => $('.steam').getAnimations()[0]?.playState === 'paused');
    await page.key('Enter', 13, '\r');
    await page.until('Enter closes it', listIsClosed);
    await page.tap('#toggle-list');
    await page.until('the list opens again', listIsOpen);
    await page.key('Escape', 27);
    await page.until('Escape closes it', listIsClosed);
  });

  check('sharing says when it is not possible', { language: 'de-DE', plan: evening() }, async (page) => {
    await page.js(() => {
      Object.defineProperty(navigator, 'share', { value: () => Promise.reject(new DOMException('no', 'NotAllowedError')), configurable: true });
      Object.defineProperty(navigator, 'clipboard', { value: undefined, configurable: true });
      $('#share').click();
    });
    await page.until('the note', () => $('#toast').textContent === 'Teilen geht hier nicht');
  });

  check('food that nobody here eats is named', { language: 'de-DE', plan: evening({ vegetarians: 0, picks: ['blue', 'vegan', 'smokedTofu'], done: ['blue'] }) }, async (page) => {
    assert.equal(await page.js(() => $('.spare').textContent), 'Für diese Gäste nicht nötig: Räuchertofu');
    await page.shot('not-needed');
  });

  check('the grill holds only the pans that nobody has yet', { plan: evening() }, async (page) => {
    const inTheGrill = () => $$('.slot.on').length;
    await page.js(() => {
      window.most = 0;
      (function look() { window.most = Math.max(window.most, $$('.slot.on').length); requestAnimationFrame(look); })();
    });
    await page.tap('#open-guests');
    await page.until('six served guests', () => $$('.seat.melted').length === 6);
    assert.equal(await page.js(() => window.most), 3, 'full before the guests are served');
    assert.equal(await page.js(inTheGrill), 0, 'empty when everybody has a pan');
    await page.js(() => { window.most = 0; });
    await page.tap('.counter:nth-child(1) .more');
    await page.until('a seventh guest', () => $$('.seat.melted').length === 7);
    assert.equal(await page.js(() => window.most), 1, 'one for the new guest');
    assert.equal(await page.js(inTheGrill), 0);
    await page.shot('grill');
  });

  check('26 guests are the most, with four grills', { plan: evening({ adults: 20, children: 6, vegetarians: 5, hungry: 4 }) }, async (page) => {
    await page.tap('#open-guests');
    await page.until('26 served guests', () => $$('.seat.melted').length === 26);
    assert.equal(await page.js(() => $$('.grill:not(.off)').length), 4);
    assert.equal(await page.js(() => $('.counter .more').ariaDisabled), 'true');
    await page.shot('party');
  });

  check('with only vegetarians, it asks whether the meat may go', { plan: evening({ adults: 2, children: 0 }) }, async (page) => {
    await page.tap('#open-guests');
    await page.tap('.counter:nth-child(3) .more');
    await page.until('two vegetarians', () => JSON.parse(localStorage['raclucator-plan']).vegetarians === 2);
    await sleep(300);
    assert.equal(await page.js(() => $('#meat').open), false, 'not while the sheet is open');
    await page.key('Escape', 27);
    await page.until('the question', () => $('#meat').open);
    await page.shot('meat');
    await page.tap('#remove-meat');
    await page.until('the question closes', () => !$('#meat').open);
    assert.ok(!(await page.js(saved)).picks.some((food) => ['bacon', 'salami'].includes(food)));
  });

  check('changed amounts count, are kept, and can be reset', { language: 'de-DE', plan: evening({ hungry: 1, vegetarians: 0 }) }, async (page) => {
    await page.tap('#open-settings');
    for (let i = 0; i < 5; i++) await page.tap('#amounts .counter:first-child .more');
    await page.js(() => $('#portions').scrollIntoView());
    await page.tap('#portions .counter:last-child .more');
    await page.until('250 g for 4 + 1 + 0.6 portions', () => $('#amount').textContent === '1,4 kg');
    await page.shot('settings');
    await page.js(() => $$('#languages input')[1].click());
    await page.until('English', () => document.documentElement.lang === 'en' && $('#settings-title').textContent === 'Settings');
    await page.key('Escape', 27);
    await page.until('Escape closes the settings', () => !$('#settings').open);
    await page.reload();
    assert.equal(await page.js(() => $('#amount').textContent), '1.4 kg');
    await page.tap('#open-settings');
    await page.js(() => $('#reset').scrollIntoView());
    await page.tap('#reset');
    await page.until('the usual amounts', () => $('#amount').textContent === '1.1 kg' && $('#reset').disabled);
    await page.tap('#close-settings');
    await page.until('the settings close', () => !$('#settings').open);
  });

  const crowded = evening({ picks: ['gouda', 'camembert', 'salad', 'garlicSauce', 'cranberries', 'cocktailSauce', 'herbQuark', 'bread', 'gherkins', 'pearlOnions', 'potatoes', 'bacon', 'prawns', 'salmon', 'spinach', 'olives', 'eggs'] });
  for (const calm of [false, true]) check(`the pan shrinks while scrolling${calm ? ', also with less motion' : ''}`, { calm, plan: crowded }, async (page) => {
    await page.tap('#tabs label:nth-of-type(4)');
    await page.until('the sides', () => $$('.tile').length > 9);
    await page.js(() => { $('main').scrollTop = 9999; });
    await page.until('55 % of its width', () => Math.round($('#pan').getBoundingClientRect().width) === Math.round(390 * 0.55));
    await page.shot(calm ? 'scrolled-calm' : 'scrolled');
    assert.ok(await page.js(() => Math.abs($('#pan').getBoundingClientRect().top - $('main').getBoundingClientRect().top) <= 1), 'the pan stays at the top');
    assert.ok(await page.js(() => $('.tile:last-child').getBoundingClientRect().bottom <= $('#grab').getBoundingClientRect().top), 'the last tile is under the bar');
    if (calm) return;
    await page.tap('#pan .hit', 329 / 390, 265 / 330);
    await page.until('the small potatoes hop', () => $('#pan').getAnimations({ subtree: true }).some((a) => a.id === 'hop'));
    await page.js(() => $('.tile').focus());
    await page.until('a focused tile shows', () => $('.tile').getBoundingClientRect().top >= $('#tabs').getBoundingClientRect().bottom);
    await page.tap('#tabs label:nth-of-type(1)');
    await page.until('another tab starts at its first food', () => Math.abs($('.tile').getBoundingClientRect().top - $('#tabs').getBoundingClientRect().bottom - 8) < 14);
  });

  check('a phone held sideways has room for the pan and the list', { width: 844, height: 390, language: 'de-DE', plan: evening() }, async (page) => {
    await page.place('#pan');
    assert.ok(await page.js(() => {
      const pan = $('#pan').getBoundingClientRect();
      return pan.top >= $('main').getBoundingClientRect().top - 1 && pan.bottom <= $('#grab').getBoundingClientRect().top + 1;
    }), 'the pan is cut off');
    await page.tap('#tabs label:nth-of-type(2)');
    await page.until('the vegetables', () => $('#tabs label:nth-of-type(2) input')?.checked ?? true);
    await sleep(200);
    assert.ok(await page.js(() => $$('.tile').every((tile) => { tile.focus(); return tile.getBoundingClientRect().bottom <= $('#grab').getBoundingClientRect().top + 1; })), 'a focused tile is under the bar');
    await page.shot('sideways');
    await page.tap('#toggle-list');
    await page.until('room for the list', () => $('#items').clientHeight > 180);
    await sleep(400);
    await page.shot('sideways-list');
  });

  check('a tiny phone with text twice as big has no sideways scrolling', { width: 320, height: 568, language: 'de-DE', plan: evening({ hungry: 1 }) }, async (page) => {
    await page.js(() => { document.documentElement.style.fontSize = '200%'; });
    await page.shot('big-text');
    await page.tap('#open-guests');
    await page.place('#guests');
    await page.shot('big-text-guests');
    assert.ok(await page.js(() => document.documentElement.scrollWidth <= 320 && $('#guests').scrollWidth <= 320));
  });

  check('a wide window in the dark, in German', { width: 1180, height: 760, scale: 1, dark: true, language: 'de-DE', plan: evening({ vegetarians: 0, hungry: 2 }) }, async (page) => {
    assert.equal(await page.js(() => document.documentElement.lang), 'de');
    assert.equal(await page.js(() => $('.who small').textContent), '2 sehr hungrig');
    await sleep(2500);
    await page.shot('wide-dark');
    await page.tap('#toggle-list');
    await page.place('#list');
    await page.shot('wide-dark-list');
  });

  check('the pan is as sharp on a big screen as when it rests', { width: 2560, height: 1300, scale: 1, plan: evening() }, async (page) => {
    /** How much the brightness changes from one pixel to the next, in the lower part of the pan where no steam is. */
    const sharpness = async () => {
      const { data } = await page.tell('Page.captureScreenshot', { format: 'png' });
      return page.js(async (data) => {
        const image = await createImageBitmap(await (await fetch(`data:image/png;base64,${data}`)).blob());
        const { x, y, width, height } = $('#pan').getBoundingClientRect();
        const canvas = new OffscreenCanvas(width, height / 2).getContext('2d');
        canvas.drawImage(image, -x, -y - height / 3);
        const pixels = canvas.getImageData(0, 0, width, height / 2).data;
        let sum = 0;
        for (let i = 4; i < pixels.length; i += 4) sum += (pixels[i + 1] - pixels[i - 3]) ** 2;
        return sum;
      }, data);
    };
    await sleep(3500);
    await page.shot('big-screen');
    const moving = await sharpness();
    await page.js(() => { $$('#pan *').forEach((el) => { el.style.animation = 'none'; }); });
    await sleep(300);
    const resting = await sharpness();
    assert.ok(moving > 0.95 * resting, `${Math.round((100 * moving) / resting)} % as sharp`);
  });

  check('with less motion, everything is there at once', { calm: true, plan: evening() }, async (page) => {
    await page.tap('#open-guests');
    await page.until('all guests', () => $$('.seat.melted').length === 6);
    assert.equal(await page.js(() => document.getAnimations().length), 0);
    await page.tap('#close-guests');
    await page.until('the sheet closes', () => !$('#guests').open);
  });

  check('every control has a name for screen readers', { plan: evening() }, async (page) => {
    const nameless = async () => (await page.tell('Accessibility.getFullAXTree')).nodes
      .filter((node) => !node.ignored && ['button', 'radio', 'checkbox', 'heading', 'region', 'dialog'].includes(node.role?.value) && !node.name?.value).map((node) => node.role.value);
    assert.deepEqual(await nameless(), []);
    await page.tap('#open-settings');
    assert.deepEqual(await nameless(), [], 'in the settings');
    await page.tap('#close-settings');
    await page.until('the settings close', () => !$('#settings').open);
    await page.tap('#toggle-list');
    await page.until('the list opens', listIsOpen);
    assert.deepEqual(await nameless(), [], 'in the list');
  });

  check('an empty pan has nothing to ask', { plan: evening({ picks: [] }) }, async (page) => {
    assert.ok(await page.js(() => $('#ask').disabled));
    await page.shot('empty');
  });

  check('it offers to install itself, once', { language: 'de-DE' }, async (page) => {
    // Chrome sends this only to people who have used the page for a while
    const chromeAllowsIt = () => page.js(() => {
      const event = new Event('beforeinstallprompt', { cancelable: true });
      event.prompt = async () => { window.prompted = (window.prompted ?? 0) + 1; };
      dispatchEvent(event);
    });
    assert.ok(await page.js(() => $('#offer').hidden && $('#install').hidden), 'not when the browser cannot');
    await chromeAllowsIt();
    assert.ok(await page.js(() => $('#offer').hidden), 'the guests come first');
    await page.tap('#close-guests');
    await page.until('the offer', () => !$('#offer').hidden);
    await page.place('#offer');
    await page.shot('install');
    await page.tap('#toggle-list');
    await page.until('the list opens', listIsOpen);
    await page.place('#list');
    assert.ok(await page.js(() => $('#offer').inert));
    assert.ok(await listIsOnTop(page, [[0.5, 0.7], [0.5, 0.8], [0.5, 0.9]]), 'the offer covers the list');
    await page.tap('#toggle-list');
    await page.until('the list closes', listIsClosed);
    await page.place('#list');
    await page.tap('#no-install');
    await page.until('the offer goes', () => $('#offer').hidden && !window.prompted);
    await page.reload();
    await chromeAllowsIt();
    assert.ok(await page.js(() => $('#offer').hidden), 'it asks only once');
    await page.tap('#open-settings');
    await page.tap('#install button');
    await page.until('the button in the settings works', () => window.prompted === 1 && $('#install').hidden);
  });

  check('iPhones get a hint how to install', { iphone: true, language: 'de-DE', plan: evening() }, async (page) => {
    await page.tap('#open-settings');
    assert.ok(await page.js(() => !$('#install').hidden && $('#install button').hidden && $('#install small').textContent.includes('Home-Bildschirm')));
  });

  it('it can be installed, and works without the server', async () => {
    const own = await serve(0, '/some/folder/');
    const page = await browser.open(own.url, { plan: evening() });
    try {
      const { installabilityErrors } = await page.tell('Page.getInstallabilityErrors');
      assert.deepEqual(installabilityErrors.filter(({ errorId }) => errorId !== 'in-incognito'), []);
      await page.js(async () => { await navigator.serviceWorker.ready; });
      await own.stop();
      await page.reload();
      await page.until('list, font and design', () => $$('.item').length > 0 && document.fonts.check('800 20px Bricolage') && getComputedStyle($('#list')).position === 'fixed');
      await page.shot('offline');
      assert.deepEqual(page.problems, []);
    } finally {
      await page.close();
      await own.stop();
    }
  });
});
