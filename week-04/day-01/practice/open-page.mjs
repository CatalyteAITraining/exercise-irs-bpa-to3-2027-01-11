// Gives out the folder page/ at http://localhost:8080/, so that a browser can open it: node open-page.mjs
// It also answers two made-up requests about notes, for the afternoon. It keeps the notes in memory only.
// It needs no package. Stop it with Ctrl+C. You don't need to read it.
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';

const types = { html: 'text/html; charset=utf-8', css: 'text/css; charset=utf-8', js: 'text/javascript; charset=utf-8' };
const notes = [
  { noteId: 2, workerNo: 'W15', text: 'Asked for <b>page 2</b>' },
  { noteId: 1, workerNo: 'W07', text: 'Called back, no answer' },
];

async function answerForNotes(request, response) {
  const answer = (status, body) => response.writeHead(status, { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' }).end(JSON.stringify(body));
  if (request.method === 'GET') return answer(200, notes);
  const chunks = [];
  for await (const chunk of request) chunks.push(chunk);
  let sent = null;
  try { sent = JSON.parse(Buffer.concat(chunks).toString()); } catch { /* not JSON */ }
  const fields = ['text', 'workerNo'].filter((name) => typeof sent?.[name] !== 'string' || sent[name].trim() === '');
  if (fields.length > 0) return answer(400, { status: 400, code: 'CHECK_THE_FIELDS', fields });
  const note = { noteId: notes.length + 1, workerNo: sent.workerNo, text: sent.text };
  notes.unshift(note);
  return answer(201, note);
}

createServer(async (request, response) => {
  const path = request.url.split('?')[0];
  if (path === '/api/notes') return answerForNotes(request, response);
  const name = path === '/' ? 'index.html' : path.slice(1);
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
}).listen(8080, process.env.WEB_HOST ? undefined : 'localhost', () => {
  console.log('Morning page:   http://localhost:8080/');
  console.log('Afternoon page: http://localhost:8080/notes.html');
});
