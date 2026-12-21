// Writes the list of files and a version made from their contents into sw.js.
import { createHash } from 'node:crypto';
import { readFileSync, readdirSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const root = new URL('../', import.meta.url);
const inFolder = (name) => readdirSync(new URL(name, root)).filter((f) => !f.endsWith('.txt')).sort().map((f) => name + f);

/** sw.js as it should be. */
export function stamped() {
  const files = ['index.html', 'style.css', 'manifest.webmanifest', ...inFolder('js/'), ...inFolder('fonts/'), ...inFolder('icons/')];
  const hash = createHash('sha256');
  for (const file of files) {
    const body = readFileSync(new URL(file, root));
    // line endings must not change the version
    hash.update(file).update(/\.(png|ttf)$/.test(file) ? body : body.toString().replaceAll('\r\n', '\n'));
  }
  return readFileSync(new URL('sw.js', root), 'utf8')
    .replace(/^const VERSION = .*$/m, `const VERSION = '${hash.digest('hex').slice(0, 12)}';`)
    .replace(/^const FILES = .*$/m, `const FILES = ${JSON.stringify(['./', ...files.slice(1)])};`);
}

if (process.argv[1] === fileURLToPath(import.meta.url)) writeFileSync(new URL('sw.js', root), stamped());
