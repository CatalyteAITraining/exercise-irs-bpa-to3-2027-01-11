// Signs in as one of the two people, as the screen does, and prints the token: node token.mjs robin
// With the word read after the name, it prints what the token says: node token.mjs robin read
import { createHash, randomBytes } from 'node:crypto';

const [name = 'robin', read] = process.argv.slice(2);
const server = 'http://localhost:9000';
const screen = 'http://localhost:5173/';
let cookie = '';

async function ask(path, options = {}) {
  const answer = await fetch(server + path, { ...options, redirect: 'manual', headers: { ...options.headers, cookie, accept: 'text/html' } });
  cookie = answer.headers.getSetCookie()[0]?.split(';')[0] ?? cookie;
  return answer;
}
// The server writes addresses as the browser sees them. Here only the path matters.
const pathOf = (answer) => { const to = new URL(answer.headers.get('location'), server); return to.pathname + to.search; };

try {
  const secret = randomBytes(32).toString('base64url');
  const authorize = '/sign-in/oauth2/authorize?' + new URLSearchParams({
    response_type: 'code', client_id: 'case-desk-screen', redirect_uri: screen, scope: 'openid profile',
    code_challenge: createHash('sha256').update(secret).digest('base64url'), code_challenge_method: 'S256',
  });
  await ask(authorize);
  const form = await (await ask('/sign-in/login')).text();
  const hidden = form.match(/name="_csrf"[^>]*value="([^"]+)"/)[1];
  const back = await ask('/sign-in/login', { method: 'POST', body: new URLSearchParams({ username: name, password: 'practice', _csrf: hidden }) });
  if (back.headers.get('location').includes('error')) throw new Error(`The sign-in server does not know ${name}.`);
  const code = new URLSearchParams(pathOf(await ask(pathOf(back))).split('?')[1]).get('code');
  const answer = await fetch(`${server}/sign-in/oauth2/token`, {
    method: 'POST',
    body: new URLSearchParams({ grant_type: 'authorization_code', code, redirect_uri: screen, client_id: 'case-desk-screen', code_verifier: secret }),
  });
  const token = (await answer.json()).access_token;
  console.log(read ? JSON.parse(Buffer.from(token.split('.')[1], 'base64url')) : token);
} catch (e) {
  console.error(e.message === 'fetch failed' ? 'The sign-in server does not answer. Start it first.' : e.message);
  process.exitCode = 1;
}
