// Gives out the folder page/ at http://localhost:8080/, so that a browser can open it: node open-page.mjs
// It needs no package. Stop it with Ctrl+C.
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';

const types = { html: 'text/html; charset=utf-8', css: 'text/css; charset=utf-8', js: 'text/javascript; charset=utf-8' };

createServer(async (request, response) => {
  const name = request.url === '/' ? 'index.html' : request.url.slice(1).split('?')[0];
  try {
    if (!/^[\w-]+\.(html|css|js)$/.test(name)) throw new Error('not a file of the page');
    const file = await readFile(new URL(`page/${name}`, import.meta.url));
    // no-store: after a reload the browser asks for the files again, so you see your last change.
    response.writeHead(200, { 'Content-Type': types[name.split('.').pop()], 'Cache-Control': 'no-store' });
    response.end(file);
  } catch {
    response.writeHead(404).end('Not found');
  }
}).on('error', (e) => {
  console.log(e.code === 'EADDRINUSE' ? 'Port 8080 is in use. Stop the other program first.' : e.message);
  process.exitCode = 1;
}).listen(8080, process.env.WEB_HOST ? undefined : 'localhost', () => console.log('Your page: http://localhost:8080/'));
