// Supplied, for check.mjs. The same file is in every exercise of the week. You don't need to read it.
import { spawn } from 'node:child_process';
import { createHash, createPublicKey, verify } from 'node:crypto';
import { cpSync, existsSync, mkdirSync, mkdtempSync, readFileSync, readdirSync, rmSync, writeFileSync } from 'node:fs';
import { createServer as createHttpServer, request as httpRequest } from 'node:http';
import { createRequire } from 'node:module';
import { createServer as openPort } from 'node:net';
import { tmpdir } from 'node:os';
import { basename, dirname, join } from 'node:path';
import { stripVTControlCharacters } from 'node:util';

export const HERE = import.meta.dirname;
const left = [];
const closing = [];
const debug = (...words) => { if (process.env.CHECK_DEBUG) console.error(...words); };

/** Adds a line to what is left, unless the test holds. The test may be a value or a function. Gives back whether it held. */
export async function look(line, test) {
  let good = false;
  try {
    good = await (typeof test === 'function' ? test() : test);
  } catch (e) {
    debug(`--- ${line}\n${e.stack}\n`);
  }
  if (!good) left.push(line);
  return Boolean(good);
}

/** Runs the whole check, tidies up, and prints what is left. The check may give back a line to print after Done. */
export async function run(check, done) {
  let more;
  try {
    more = await check();
  } catch (e) {
    debug(e);
    if (left.length === 0) left.push(`The check itself stopped: ${e.message.split('\n')[0]}`);
  }
  for (const close of closing.reverse()) await close().catch(() => {});
  if (left.length > 0) {
    console.log(`Not yet: ${left.length} left.`);
    for (const line of left) console.log(`- ${line}`);
  } else {
    console.log(`Done: ${done}`);
    if (more) console.log(more);
  }
  process.exit(left.length > 0 ? 1 : 0);
}

const atTheEnd = (close) => closing.push(close);

// ---- Files

export const read = (file) => (existsSync(join(HERE, file)) ? readFileSync(join(HERE, file), 'utf8').replaceAll('\r\n', '\n') : '');
export const wordsIn = (text = '') => text.split(/\s+/).filter((w) => /\w/.test(w)).length;

/** The rows of the first table under a heading, without the table's own heads. With no heading: the first table of the file. */
export function tableRows(text, heading) {
  const start = heading ? text.indexOf(heading) : 0;
  if (start < 0) return [];
  const lines = text.slice(start).split('\n');
  const first = lines.findIndex((l) => l.trim().startsWith('|'));
  if (first < 0) return [];
  const table = [];
  for (const line of lines.slice(first)) {
    if (!line.trim().startsWith('|')) break;
    table.push(line);
  }
  return table.slice(2).map((l) => l.trim().replace(/^\||\|$/g, '').split(/(?<!\\)\|/).map((cell) => cell.trim()));
}

/** What stands after a label such as "- File and line:", on its line and below it, up to the next label, heading or table. */
export function answerTo(text, label) {
  const start = text.indexOf(label);
  if (start < 0) return '';
  const rest = text.slice(start + label.length).split('\n');
  const end = rest.findIndex((l, i) => i > 0 && /^(#|\||- [A-Z][^\n]*:)/.test(l));
  return rest.slice(0, end < 0 ? undefined : end).join('\n').trim();
}

const mark = (text) => createHash('sha256').update(text).digest('hex').slice(0, 16);
/** The files that are no longer as they were supplied. */
export const changedFiles = (supplied) => Object.entries(supplied).filter(([file, hash]) => mark(read(file)) !== hash).map(([file]) => file);

/** Every text file under the exercise's folder, by name. Built and downloaded folders are left out. */
export function textFiles(folder = HERE, below = '') {
  const found = {};
  for (const one of readdirSync(join(folder, below), { withFileTypes: true })) {
    if (['target', 'node_modules', '.git', 'dist', 'test-results', 'playwright-report'].includes(one.name)) continue;
    const name = join(below, one.name);
    if (one.isDirectory()) Object.assign(found, textFiles(folder, name));
    else found[name.replaceAll('\\', '/')] = readFileSync(join(folder, name), 'utf8');
  }
  return found;
}

/** Runs a program and gives back what it said and how it ended. */
export async function say(command, args, options = {}) {
  const child = spawn(command, args, { cwd: HERE, ...options });
  let said = '';
  for (const stream of [child.stdout, child.stderr]) stream.on('data', (d) => { said += d; });
  const code = await new Promise((resolve) => { child.on('close', resolve); child.on('error', () => resolve(-1)); });
  return { code, said };
}

// ---- Java

let queue = Promise.resolve();
// A short run is quicker when Java does not spend time on making its code fast.
const QUICK = '-XX:TieredStopAtLevel=1 -XX:+UseSerialGC';

/**
 * Runs test classes on a copy of a Maven project, so nothing of yours is changed. Gives back { tests }, each test's name
 * with its error or null, or { stopped } with the reason why no test ran.
 *   project  the folder, such as 'service'        tests    the test classes, or none for all
 *   add      files to put in: { place: text }      change   { file: [old text, new text] }
 *   env      more environment variables            database false when no test needs one
 */
export async function runJava({ project = 'service', tests = [], add = {}, change = {}, env = {}, database = true }) {
  const copy = mkdtempSync(join(tmpdir(), 'desk-java-'));
  atTheEnd(async () => rmSync(copy, { recursive: true, force: true }));
  cpSync(join(HERE, project), copy, { recursive: true, filter: (from) => !['target', 'local.properties', 'node_modules'].includes(basename(from)) });
  for (const [file, text] of Object.entries(add)) {
    mkdirSync(dirname(join(copy, file)), { recursive: true });
    writeFileSync(join(copy, file), text);
  }
  for (const [file, [from, to]] of Object.entries(change)) {
    const text = readFileSync(join(copy, file), 'utf8').replaceAll('\r\n', '\n');
    if (!text.includes(from)) throw new Error(`${file} is not as it was supplied, so the check can't try it.`);
    writeFileSync(join(copy, file), text.replace(from, to));
  }
  const windows = process.platform === 'win32';
  const [command, first] = windows ? ['cmd.exe', ['/c', 'mvnw.cmd']] : ['sh', ['./mvnw']];
  const names = tests.length ? [`-Dtest=${tests.join(',')}`, '-Dsurefire.failIfNoSpecifiedTests=false'] : [];
  const go = () => say(command, [...first, '-q', 'test', '-Dmaven.test.failure.ignore=true', ...names], { cwd: copy, env: { ...process.env, JAVA_TOOL_OPTIONS: QUICK, ...env } });
  // The tests empty an ordinary test database, so two runs may not use it at the same time.
  let waiting;
  if (database && process.env.CASEDESK_TEST_DB) waiting = queue = queue.then(go, go);
  const { said } = await (waiting ?? go());
  const folder = join(copy, 'target/surefire-reports');
  const reports = existsSync(folder) ? readdirSync(folder).filter((f) => /^TEST-.*\.xml$/.test(f)) : [];
  const found = {};
  for (const file of reports) {
    const name = file.replace(/^TEST-/, '').replace(/\.xml$/, '').split('.').pop();
    for (const [, test, end] of readFileSync(join(folder, file), 'utf8').matchAll(/<testcase name="([^"]*)"[^>]*?(\/>|>[\s\S]*?<\/testcase>)/g)) {
      found[`${name}.${test}`] = /<(failure|error)/.test(end) ? end : null;
    }
  }
  if (reports.length === 0) {
    debug(said);
    const lines = said.split('\n');
    const error = lines.find((l) => /^\[ERROR\].*\.java/.test(l)) ?? lines.find((l) => l.startsWith('[ERROR]'));
    return { stopped: error ? error.replace(copy, '').replace('[ERROR]', '').trim() : null, tests: {} };
  }
  const start = Object.values(found).find((e) => /Failed to load ApplicationContext|ApplicationContext failure threshold/.test(e ?? ''));
  if (start) {
    debug(start);
    const why = [...(start + said).matchAll(/Caused by: [\w.$]+: (.*)/g)].map((m) => m[1]).filter((l) => !/ApplicationContext/.test(l)).pop()?.slice(0, 200) ?? '';
    return { stopped: /docker|container/i.test(why) ? `the tests have no database: ${why}` : `the service does not start: ${why}`, tests: found };
  }
  return { tests: found };
}

export const failedIn = ({ tests }) => Object.keys(tests).filter((name) => tests[name]);
/** The first words that a failed test said. */
export const whyFailed = (error) => (/message="([^"]*)"/.exec(error)?.[1] ?? '').replace(/&#10;[\s\S]*/, '').replaceAll('&lt;', '<').replaceAll('&gt;', '>').replaceAll('&quot;', '"').replaceAll('&amp;', '&').slice(0, 160);

// ---- The screen and the browser

/** True when something answers at this address on this machine. */
export const answers = (address) => fetch(address, { redirect: 'manual' }).then(() => true, () => false);
export const signInRuns = () => answers('http://localhost:9000/sign-in/oauth2/jwks');

const freePort = () => new Promise((resolve) => {
  const s = openPort().listen(0, () => { const { port } = s.address(); s.close(() => resolve(port)); });
});

/** True when the packages of the week are there. */
export const packages = () => import('@playwright/test').then(() => true, () => false);

/** Starts Vite on the folder screen/, on a free port, beside the one you may have running. Gives back its address. */
export async function startScreen(plugins = [], cache = '.check') {
  const { createServer } = await import('vite');
  const root = join(HERE, 'screen');
  const port = await freePort();
  const server = await createServer({
    root, plugins, configFile: join(root, 'vite.config.ts'), logLevel: 'silent', cacheDir: join(root, 'node_modules', cache),
    server: { host: 'localhost', port, strictPort: true, hmr: false },
  });
  atTheEnd(() => server.close());
  await server.listen();
  return `http://localhost:${port}`;
}

/** A browser without a window. */
export async function openBrowser(options = {}) {
  const { chromium } = await import('@playwright/test');
  try {
    const browser = await chromium.launch({ channel: process.env.PW_CHANNEL, ...options });
    atTheEnd(() => browser.close());
    return browser;
  } catch (e) {
    throw new Error(/Executable doesn't exist|is not found/.test(e.message)
      ? 'it needs a browser. Type once: npx playwright install --only-shell chromium. Or set PW_CHANNEL to chrome or msedge.'
      : `the browser does not start: ${e.message.split('\n')[0]}`);
  }
}

/** What the stand-in answers for the service. */
export const CASES = [
  { caseId: 2003, returnNo: 'R-3003', issue: 'math error', status: 'open', openedOn: '2026-09-07', balanceDue: 415.25 },
  { caseId: 2002, returnNo: 'R-3002', issue: 'late filing', status: 'on hold', openedOn: '2026-08-06', balanceDue: 77 },
  { caseId: 2001, returnNo: 'R-3001', issue: 'missing form', status: 'closed', openedOn: '2026-07-05', balanceDue: 3600 },
];

/** What a token says, when the practice sign-in server signed it for our screen and it has not run out. Or null. */
async function readToken(header) {
  const [head, body, signature] = (header ?? '').replace(/^Bearer /, '').split('.');
  if (!signature || !header.startsWith('Bearer ')) return null;
  const { keys } = await (await fetch('http://localhost:9000/sign-in/oauth2/jwks')).json();
  const says = JSON.parse(Buffer.from(body, 'base64url'));
  const good = [says.aud].flat().includes('case-desk-screen') && says.exp * 1000 > Date.now()
    && keys.some((jwk) => verify('RSA-SHA256', Buffer.from(`${head}.${body}`), createPublicKey({ key: jwk, format: 'jwk' }), Buffer.from(signature, 'base64url')));
  return good ? says : null;
}

/**
 * Stands between the check's browser and the programs. The browser asks for http://localhost:5173, and gets the screen
 * that the check started. The sign-in is the real one. The check answers for the service, so your database is not touched.
 */
export async function startStandIn(screen) {
  const desk = { cases: [...CASES], calls: [], forgets: false };
  const server = createHttpServer(async (request, response) => {
    const url = new URL(request.url);
    const chunks = [];
    for await (const chunk of request) chunks.push(chunk);
    const answer = (status, json) => response.writeHead(status, { 'Content-Type': status < 300 ? 'application/json' : 'application/problem+json' }).end(JSON.stringify(json));
    if (url.host !== 'localhost:5173') return answer(502, { why: 'The browser may ask the screen\'s address only.' });
    if (url.pathname.startsWith('/api/')) {
      const says = await readToken(request.headers.authorization).catch(() => null);
      desk.calls.push({ method: request.method, path: url.pathname, search: url.search, signedIn: Boolean(says) });
      if (!says) return answer(401, {});
      const [, , , id, what] = url.pathname.split('/');
      const one = desk.cases.find((c) => String(c.caseId) === id);
      if (url.pathname === '/api/cases' && request.method === 'GET') {
        const issue = (url.searchParams.get('issue') ?? '').toLowerCase();
        return answer(200, desk.cases.filter((c) => c.issue.toLowerCase().includes(issue)));
      }
      if (url.pathname === '/api/cases' && request.method === 'POST') {
        const sent = JSON.parse(Buffer.concat(chunks).toString() || '{}');
        if (!/^R-(100[1-6]|3\d{3})$/.test(sent.returnNo)) return answer(404, { code: 'RETURN_NOT_FOUND' });
        if (desk.cases.some((c) => c.returnNo === sent.returnNo && c.issue === sent.issue)) return answer(409, { code: 'DATABASE_RULE' });
        if (!sent.issue || !(sent.balanceDue >= 0 && sent.balanceDue <= 500000)) return answer(400, { code: 'CHECK_THE_FIELDS', fields: [sent.issue ? 'balanceDue' : 'issue'] });
        const made = { caseId: Math.max(...desk.cases.map((c) => c.caseId)) + 1, returnNo: sent.returnNo, issue: sent.issue, status: 'open', openedOn: '2027-02-08', balanceDue: Number(sent.balanceDue) };
        desk.cases = [made, ...desk.cases];
        return answer(201, made);
      }
      if (!one) return answer(404, { code: 'CASE_NOT_FOUND' });
      if (what === 'closing' && request.method === 'POST') {
        if (![says.roles].flat().includes('SUPERVISOR')) return answer(403, {});
        if (one.status !== 'open') return answer(409, { code: 'CASE_NOT_OPEN' });
        if (one.balanceDue > 5) return answer(409, { code: 'BALANCE_TOO_HIGH' });
        const closed = { ...one, status: 'closed' };
        if (!desk.forgets) desk.cases = desk.cases.map((c) => (c === one ? closed : c));
        return answer(200, closed);
      }
      if (what === 'payments' && request.method === 'GET') return answer(200, { caseId: one.caseId, payments: 0, paid: 0, lastPostedOn: null });
      if (!what && request.method === 'GET') return answer(200, one);
      return answer(404, { code: 'NOT_FOUND' });
    }
    const onward = httpRequest(screen + url.pathname + url.search, { method: request.method, headers: { ...request.headers, host: 'localhost:5173' } }, (back) => {
      response.writeHead(back.statusCode, back.headers);
      back.pipe(response);
    });
    onward.on('error', () => answer(502, {}));
    onward.end(Buffer.concat(chunks));
  });
  await new Promise((resolve) => { server.listen(0, '127.0.0.1', resolve); });
  atTheEnd(async () => { server.closeAllConnections(); server.close(); });
  return { desk, proxy: { server: `http://127.0.0.1:${server.address().port}` } };
}

let runs = 0;
/** Runs browser tests of screen/e2e through the stand-in. Gives back each test's name with its first error, or '' when it passed. */
export async function runBrowserTests(files, proxy) {
  const folder = join(HERE, 'screen/node_modules/.check', `run-${++runs}`);
  mkdirSync(folder, { recursive: true });
  const config = join(folder, 'playwright.config.mjs');
  writeFileSync(config, `export default ${JSON.stringify({
    testDir: join(HERE, 'screen/e2e'), outputDir: join(folder, 'results'), timeout: 15_000, workers: 2, reporter: 'json',
    use: { baseURL: 'http://localhost:5173', channel: process.env.PW_CHANNEL, proxy, actionTimeout: 5000 },
  })};`);
  const cli = join(createRequire(import.meta.url).resolve('@playwright/test/package.json'), '../cli.js');
  // The names are patterns for Playwright, so a point is written as one.
  const child = spawn(process.execPath, [cli, 'test', `--config=${config}`, ...files.map((f) => f.replaceAll('.', '\\.'))], { cwd: join(HERE, 'screen') });
  let said = '';
  child.stdout.on('data', (d) => { said += d; });
  await new Promise((resolve) => { child.on('close', resolve); });
  const report = JSON.parse(said);
  const tests = {};
  const walk = (suite) => {
    for (const one of suite.suites ?? []) walk(one);
    for (const spec of suite.specs ?? []) {
      const error = spec.tests.flatMap((t) => t.results).flatMap((r) => r.errors).map((e) => e.message)[0] ?? '';
      tests[`${suite.file}: ${spec.title}`] = spec.ok ? '' : stripVTControlCharacters(error).split('\n')[0] || 'failed';
    }
  };
  for (const suite of report.suites) walk(suite);
  if (report.errors.length) tests['the tests can\'t be read'] = stripVTControlCharacters(report.errors[0].message).split('\n')[0];
  return tests;
}

/** Signs in by hand, so to say. */
export async function signInAs(page, name) {
  await page.getByRole('button', { name: 'Sign in' }).click({ timeout: 5000 });
  await page.getByLabel('Username').fill(name, { timeout: 5000 });
  await page.getByLabel('Password').fill('practice');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await page.getByText(`Signed in as ${name}`).waitFor({ timeout: 8000 });
}
