// A small server for trying the app on this computer: npm start [port]
import { readFile } from 'node:fs/promises';
import { createServer } from 'node:http';
import { extname } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = new URL('../', import.meta.url);
const TYPES = { '.html': 'text/html', '.css': 'text/css', '.js': 'text/javascript', '.svg': 'image/svg+xml', '.png': 'image/png', '.ttf': 'font/ttf', '.webmanifest': 'application/manifest+json' };

/** Serves the app below the path base. Port 0 takes any free one. Resolves to its address and a way to stop it. */
export async function serve(port, base = '/') {
  const server = createServer(async (request, response) => {
    try {
      const { pathname } = new URL(request.url, 'http://localhost');
      if (!pathname.startsWith(base)) throw new Error('outside the base path');
      const path = pathname.slice(base.length) || 'index.html';
      const file = new URL(path, root);
      if (!file.href.startsWith(root.href)) throw new Error('outside this folder');
      const body = await readFile(fileURLToPath(file));
      response.writeHead(200, { 'Content-Type': TYPES[extname(path)] ?? 'application/octet-stream', 'Cache-Control': 'no-cache' }).end(body);
    } catch {
      response.writeHead(404).end('Not found');
    }
  });
  await new Promise((done, failed) => server.once('error', failed).listen(port, 'localhost', done));
  return {
    url: `http://localhost:${server.address().port}${base}`,
    stop: () => new Promise((done) => { server.close(done); server.closeAllConnections(); }),
  };
}

if (process.argv[1] === fileURLToPath(import.meta.url)) console.log((await serve(Number(process.argv[2]) || 8080)).url);
