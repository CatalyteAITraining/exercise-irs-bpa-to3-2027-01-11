// Supplied. You don't change this file, and on a machine of your own it does nothing.
//
// On a Google Cloud Workstation your browser is on another machine. It opens this screen at an address such as
// https://5173-<workstation>.cloudworkstations.dev, through a gateway of Google's. That needs two things:
// 1. Vite must answer at that address. The workstation puts its own name in WEB_HOST.
// 2. The gateway reads the header "Authorization" itself, so ours may not come through. The page sends it under
//    another name, X-Desk-Authorization, and Vite gives it its own name back before the service sees it.

import { readFileSync } from 'node:fs';
import { join } from 'node:path';

// Runs in the browser, before the screen's own code.
const renameOnTheWayOut = `
if (location.hostname !== 'localhost') {
  const plainFetch = window.fetch;
  window.fetch = (input, options) => {
    const request = new Request(input, options);
    const token = request.headers.get('Authorization');
    if (token && new URL(request.url).origin === location.origin) {
      request.headers.delete('Authorization');
      request.headers.set('X-Desk-Authorization', token);
    }
    return plainFetch(request);
  };
}`;

// Runs in Vite, before a request is passed on. Only a call to the service gets its header back.
function renameOnTheWayIn(request, response, next) {
  const token = request.headers['x-desk-authorization'];
  delete request.headers['x-desk-authorization'];
  if (token && request.url.startsWith('/api/')) request.headers.authorization = token;
  next();
}

// The script goes into the page only while Vite serves it, because only Vite can undo it. A build never holds it.
const scriptTag = `<script>${renameOnTheWayOut}</script>`;

function servePreviewPage(server) {
  const page = join(server.config.root, server.config.build.outDir, 'index.html');
  return (request, response, next) => {
    if (!['/', '/index.html'].includes(request.url.split('?')[0])) return next();
    response.setHeader('Content-Type', 'text/html; charset=utf-8');
    response.end(readFileSync(page, 'utf8').replace('<head>', `<head>${scriptTag}`));
  };
}

export default function workstation() {
  const name = process.env.WEB_HOST;
  return {
    name: 'workstation',
    config: () => (name ? { server: { host: true, allowedHosts: [`5173-${name}`] } } : {}),
    transformIndexHtml: (html, { server }) => (server ? html.replace('<head>', `<head>${scriptTag}`) : html),
    configureServer: (server) => { server.middlewares.use(renameOnTheWayIn); },
    configurePreviewServer: (server) => { server.middlewares.use(renameOnTheWayIn).use(servePreviewPage(server)); },
  };
}
