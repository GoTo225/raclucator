// Makes the icons from ../design/app-icon.svg, the icon of the Android app. Needs Chrome or Edge (or set CHROME).
import { execFileSync } from 'node:child_process';
import { existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const chrome = [
  process.env.CHROME, 'C:/Program Files/Google/Chrome/Application/chrome.exe', 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome', '/usr/bin/google-chrome', '/usr/bin/chromium',
].find((path) => path && existsSync(path));
if (!chrome) throw new Error('Chrome not found. Set CHROME to its path.');

const source = readFileSync(new URL('../../design/app-icon.svg', import.meta.url), 'utf8');
const out = (name) => fileURLToPath(new URL(`../icons/${name}`, import.meta.url));
const crop = (box, attrs = '') => source.replace('viewBox="0 0 108 108"', `viewBox="${box}"${attrs}`);
// Android shows the middle 72 of 108. Browsers may cut a maskable icon to a circle of 80 %, which has to hold the safe 66.
const VISIBLE = '18 18 72 72', MASKABLE = '12.75 12.75 82.5 82.5';
writeFileSync(out('icon.svg'), crop(VISIBLE, ' style="border-radius:22%"'));

const work = mkdtempSync(join(tmpdir(), 'raclucator-icons-'));
for (const [name, size, box, radius] of [
  ['icon-192.png', 192, VISIBLE, '22%'], ['icon-512.png', 512, VISIBLE, '22%'], ['icon-maskable-512.png', 512, MASKABLE, 0], ['apple-touch-icon.png', 180, VISIBLE, 0],
]) {
  const page = join(work, 'icon.html');
  writeFileSync(page, `<!doctype html><style>body{margin:0}svg{display:block;width:${size}px;height:${size}px;border-radius:${radius}}</style>${crop(box)}`);
  execFileSync(chrome, ['--headless=new', '--disable-gpu', '--hide-scrollbars', '--force-device-scale-factor=1', '--default-background-color=00000000', `--user-data-dir=${join(work, 'profile')}`,
    `--window-size=${size},${size}`, `--screenshot=${out(name)}`, pathToFileURL(page).href], { stdio: 'ignore' });
}
rmSync(work, { recursive: true, force: true, maxRetries: 5, retryDelay: 200 });
