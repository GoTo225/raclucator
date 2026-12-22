// Drives Chrome without a window, over its DevTools protocol.
import { spawn } from 'node:child_process';
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { chrome } from '../tools/chrome.js';

export const sleep = (ms) => new Promise((done) => setTimeout(done, ms));
const SHOTS = fileURLToPath(new URL('./shots/', import.meta.url));

export async function startBrowser() {
  const profile = mkdtempSync(join(tmpdir(), 'raclucator-check-'));
  const process = spawn(chrome, ['--headless=new', '--remote-debugging-port=0', `--user-data-dir=${profile}`, '--no-first-run', '--hide-scrollbars', '--lang=en-US', 'about:blank'], { stdio: ['ignore', 'ignore', 'pipe'] });
  const ended = new Promise((done) => process.once('exit', done));
  const address = await new Promise((done, failed) => {
    let said = '';
    process.stderr.on('data', (text) => { const found = (said += text).match(/ws:\/\/\S+/); if (found) done(found[0]); });
    process.once('error', failed);
    process.once('exit', () => failed(new Error(`Chrome did not start: ${said}`)));
  });
  const socket = new WebSocket(address);
  await new Promise((done, failed) => { socket.onopen = done; socket.onerror = failed; });

  let last = 0;
  const waiting = new Map(), listeners = new Map();
  socket.onmessage = ({ data }) => {
    const message = JSON.parse(data);
    if (!message.id) return listeners.get(message.sessionId)?.(message);
    const { done, failed } = waiting.get(message.id);
    waiting.delete(message.id);
    if (message.error) failed(new Error(message.error.message)); else done(message.result);
  };
  const send = (method, params = {}, sessionId) => new Promise((done, failed) => {
    waiting.set(++last, { done, failed });
    socket.send(JSON.stringify({ id: last, method, params, sessionId }));
  });

  /** Opens the app like a new person would. With a plan, like somebody who has used it before. */
  async function open(url, { width = 390, height = 844, scale = 1.5, dark = false, calm = false, language = 'en-US', iphone = false, plan } = {}) {
    const { browserContextId } = await send('Target.createBrowserContext');
    const { targetId } = await send('Target.createTarget', { url: 'about:blank', browserContextId });
    const { sessionId } = await send('Target.attachToTarget', { targetId, flatten: true });
    const tell = (method, params) => send(method, params, sessionId);
    const problems = [];
    let loaded;
    listeners.set(sessionId, ({ method, params }) => {
      if (method === 'Page.loadEventFired') loaded?.();
      if (method === 'Runtime.exceptionThrown') problems.push(params.exceptionDetails.exception?.description ?? params.exceptionDetails.text);
      if (method === 'Runtime.consoleAPICalled' && ['error', 'warning'].includes(params.type)) problems.push(JSON.stringify(params.args.map((arg) => arg.value)));
      if (method === 'Log.entryAdded' && ['error', 'warning'].includes(params.entry.level)) problems.push(`${params.entry.text} ${params.entry.url ?? ''}`);
      if (method === 'Network.requestWillBeSent' && !params.request.url.startsWith(url) && !/^(data|about|blob):/.test(params.request.url)) problems.push(`Asked another server: ${params.request.url}`);
    });
    for (const domain of ['Page', 'Runtime', 'Log', 'Network']) await tell(`${domain}.enable`);
    await tell('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: scale, mobile: width < 600 });
    await tell('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-color-scheme', value: dark ? 'dark' : 'light' }, { name: 'prefers-reduced-motion', value: calm ? 'reduce' : 'no-preference' }] });
    const before = (source) => tell('Page.addScriptToEvaluateOnNewDocument', { source });
    await before(`
      window.$ = (query) => document.querySelector(query);
      window.$$ = (query) => [...document.querySelectorAll(query)];
      window.open = (address) => { window.opened = decodeURIComponent(address); };
      Object.defineProperty(navigator, 'language', { get: () => ${JSON.stringify(language)} });
      ${iphone ? "Object.defineProperty(navigator, 'standalone', { get: () => false });" : ''}
      ${plan ? `localStorage['raclucator-plan'] ??= ${JSON.stringify(JSON.stringify(plan))};` : ''}`);

    const load = async (method, params) => {
      const arrived = new Promise((done) => { loaded = done; });
      await tell(method, params);
      await arrived;
      await page.until('the app starts', () => document.documentElement.classList.contains('ready'));
    };
    const page = {
      problems, tell,
      reload: () => load('Page.reload'),
      close: async () => { listeners.delete(sessionId); await send('Target.disposeBrowserContext', { browserContextId }); },
      /** Runs a function in the page. It sees only the arguments, not what is around it here. */
      async js(run, ...args) {
        const { result, exceptionDetails } = await tell('Runtime.evaluate', { expression: `(${run})(...${JSON.stringify(args)})`, awaitPromise: true, returnByValue: true });
        if (exceptionDetails) throw new Error(`${exceptionDetails.exception?.description ?? exceptionDetails.text}\nin ${run}`);
        return result.value;
      },
      /** Waits for something to become true in the page. */
      async until(what, run, ...args) {
        for (const end = Date.now() + 10_000; Date.now() < end; await sleep(50)) if (await page.js(run, ...args)) return;
        throw new Error(`Waited in vain: ${what}`);
      },
      /** The middle of an element, or another part of it, once it no longer moves. */
      place: (query, x = 0.5, y = 0.5) => page.js(async (query, x, y) => {
        let before, still = 0;
        for (let i = 0; i < 120 && still < 4; i++) {
          const r = $(query).getBoundingClientRect(), now = [r.x + r.width * x, r.y + r.height * y];
          still = String(now) === String(before) ? still + 1 : 0;
          before = now;
          await new Promise(requestAnimationFrame);
        }
        return before;
      }, query, x, y),
      mouse: (type, x, y) => tell('Input.dispatchMouseEvent', { type, x, y, button: 'left', buttons: type === 'mouseReleased' ? 0 : 1, clickCount: 1 }),
      async tap(query, x, y) {
        const at = await page.place(query, x, y);
        await page.mouse('mousePressed', ...at);
        await page.mouse('mouseReleased', ...at);
      },
      async key(key, code, text) {
        await tell('Input.dispatchKeyEvent', { type: 'keyDown', key, code: key, windowsVirtualKeyCode: code, text });
        await tell('Input.dispatchKeyEvent', { type: 'keyUp', key, code: key, windowsVirtualKeyCode: code });
      },
      async picture(file) {
        writeFileSync(file, Buffer.from((await tell('Page.captureScreenshot', { format: 'png' })).data, 'base64'));
      },
      /** A picture to look at afterwards, in browser/shots. */
      async shot(name) {
        mkdirSync(SHOTS, { recursive: true });
        await page.picture(join(SHOTS, `${name}.png`));
      },
    };
    await load('Page.navigate', { url });
    return page;
  }

  return {
    open,
    async stop() {
      await send('Browser.close').catch(() => {});
      await ended;
      rmSync(profile, { recursive: true, force: true, maxRetries: 10, retryDelay: 200 });
    },
  };
}

/** A usual evening, with whatever is different. */
export const evening = (different) => ({
  adults: 4, children: 2, vegetarians: 1, hungry: 0, done: [],
  picks: ['raclette', 'potatoes', 'gherkins', 'pearlOnions', 'mushrooms', 'peppers', 'sweetcorn', 'bacon', 'salami'], ...different,
});
