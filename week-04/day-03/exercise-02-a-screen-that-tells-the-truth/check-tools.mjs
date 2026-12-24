// Supplied, for check.mjs. The same file is in every exercise of the week. You don't need to read it.
import { spawn, spawnSync } from 'node:child_process';
import { createHash, createPublicKey, verify } from 'node:crypto';
import { cpSync, existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { createServer as createHttpServer, request as httpRequest } from 'node:http';
import { createRequire } from 'node:module';
import { createServer as openPort } from 'node:net';
import { tmpdir } from 'node:os';
import { basename, join } from 'node:path';
import { stripVTControlCharacters } from 'node:util';

export const HERE = import.meta.dirname;
const left = [];
const closing = [];
let playwright;
try {
  playwright = await import('@playwright/test');
} catch {
  console.log('Not yet: the packages of the week are not here. In the folder above the days, type: npm ci');
  process.exit(1);
}
/** Waits up to 2 seconds for what it expects. */
export const expect = playwright.expect.configure({ timeout: 2000 });

/** Runs one test. When it fails, its line is printed at the end. */
export async function look(line, test) {
  try {
    await test();
    return true;
  } catch (e) {
    if (process.env.CHECK_DEBUG) console.error(`--- ${line}\n${e.message}\n`);
    left.push(line);
    return false;
  }
}

/** Runs the whole check, tidies up, and prints what is left. */
export async function run(check, done) {
  try {
    await check();
  } catch (e) {
    if (process.env.CHECK_DEBUG) console.error(e);
    if (left.length === 0) left.push(`The check itself stopped: ${e.message.split('\n')[0]}`);
  }
  for (const close of closing.reverse()) await close().catch(() => {});
  if (left.length > 0) {
    console.log(`Not yet: ${left.length} left.`);
    for (const line of left) console.log(`- ${line}`);
  } else {
    console.log(`Done: ${done}`);
  }
  process.exit(left.length > 0 ? 1 : 0);
}

export function atTheEnd(close) {
  closing.push(close);
}

/** A browser without a window. */
export async function openBrowser(options = {}) {
  let browser;
  try {
    browser = await playwright.chromium.launch({ channel: process.env.PW_CHANNEL, ...options });
  } catch (e) {
    left.push(/Executable doesn't exist|is not found/.test(e.message)
      ? 'The check needs a browser. Type once: npx playwright install chromium. Or set PW_CHANNEL to chrome or msedge.'
      : `The browser does not start: ${e.message.split('\n').find((l) => /lib|error/i.test(l)) ?? e.message.split('\n')[0]}`);
    throw e;
  }
  atTheEnd(() => browser.close());
  return browser;
}

const freePort = () => new Promise((resolve) => {
  const s = openPort().listen(0, () => { const { port } = s.address(); s.close(() => resolve(port)); });
});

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

/** Opens the screen and waits until React has drawn something. */
export async function open(page, address) {
  const wrong = [];
  page.on('pageerror', (e) => wrong.push(e.message.split('\n')[0]));
  await page.goto(address);
  try {
    await playwright.expect(page.locator('#root > *').first()).toBeAttached({ timeout: 10_000 });
  } catch (e) {
    left.push(`The screen stays empty. ${wrong[0] ?? 'Read the terminal where npm run dev runs.'}`);
    throw e;
  }
}

/** An input by the name that its label gives it. */
export const field = (page, name) => page.getByRole('textbox', { name }).or(page.getByRole('spinbutton', { name }));
export const openButton = (page) => page.getByRole('button', { name: 'Open case' });
export async function fill(page, returnNo, issue, balance) {
  await field(page, 'Return number').fill(returnNo, { timeout: 2000 });
  await field(page, 'Issue').fill(issue, { timeout: 2000 });
  await field(page, 'Balance due').fill(balance, { timeout: 2000 });
}
export const rowOf = (page, caseId) => page.getByRole('row').filter({ hasText: String(caseId) });
/** A row has a cell with this amount, with or without a comma, a dollar sign or two decimals. */
export async function expectAmount(row, n) {
  const [whole, part = ''] = String(n).split('.');
  const digits = whole.replace(/(\d)(\d{3})$/, '$1,?$2');
  const decimals = part ? `\\.${part}0*` : '(\\.0+)?';
  await expect(row.locator('td, th, [role=cell]').filter({ hasText: new RegExp(`^\\s*\\$?\\s*${digits}${decimals}\\s*$`) }).first()).toBeAttached();
}

export const CASES = [
  { caseId: 2003, returnNo: 'R-3003', issue: 'math error', status: 'open', openedOn: '2026-09-07', balanceDue: 415.25 },
  { caseId: 2002, returnNo: 'R-3002', issue: 'late filing <b>and</b> more', status: 'on hold', openedOn: '2026-08-06', balanceDue: 77 },
  { caseId: 2001, returnNo: 'R-3001', issue: 'missing form', status: 'closed', openedOn: '2026-07-05', balanceDue: 3600 },
];

/** Every value of a case is in its row. */
export async function expectCase(page, one) {
  const row = rowOf(page, one.caseId);
  await expect(row).toHaveCount(1);
  for (const words of [one.returnNo, one.issue, one.status, one.openedOn]) await expect(row).toContainText(words);
  await expectAmount(row, one.balanceDue);
}

/** Answers for the service, in the way the service does. No service runs, and nothing is saved. */
export async function makeUpTheService(page, cases = CASES) {
  const desk = { cases: [...cases], sent: [], asked: 0, list: null, open: null };
  const problem = (status, code, more) => ({ status, contentType: 'application/problem+json', body: JSON.stringify({ status, code, ...more }) });
  desk.refuse = (status, code, more) => () => problem(status, code, more);
  await page.route(/\/api\/cases\/?(\?.*)?$/, async (route) => {
    const request = route.request();
    let answer;
    if (request.method() === 'GET') {
      desk.asked++;
      answer = desk.list ? await desk.list() : { json: desk.cases };
    } else {
      let sent = null;
      try { sent = request.postDataJSON(); } catch { /* not JSON */ }
      desk.sent.push(sent);
      const json = (request.headers()['content-type'] ?? '').includes('json');
      if (desk.open) answer = await desk.open();
      else if (!json || !sent) answer = problem(415, 'UNSUPPORTED_MEDIA_TYPE');
      else {
        const fields = ['balanceDue', 'issue', 'returnNo'].filter((f) => sent[f] === undefined || sent[f] === null || String(sent[f]).trim() === '');
        if (fields.length) answer = problem(400, 'CHECK_THE_FIELDS', { fields });
        else {
          const made = { caseId: 2004 + desk.sent.length, returnNo: sent.returnNo, issue: sent.issue, status: 'open', openedOn: '2027-02-01', balanceDue: Number(sent.balanceDue) };
          desk.cases = [made, ...desk.cases];
          answer = { status: 201, json: made };
        }
      }
    }
    await (answer === 'no answer' ? route.abort() : route.fulfill(answer)).catch(() => {});
  });
  return desk;
}

const tsc = (args, cwd) => {
  const bin = join(createRequire(import.meta.url).resolve('typescript/package.json'), '../bin/tsc');
  const { status, stdout } = spawnSync(process.execPath, [bin, '--noEmit', ...args], { cwd, encoding: 'utf8' });
  return status === 0 ? [] : stdout.split('\n').filter((l) => l.includes('error TS'));
};

/** What npm run check finds. */
export async function lookForTypeErrors() {
  const found = tsc([], join(HERE, 'screen'));
  await look(`npm run check finds ${found.length} type error${found.length === 1 ? '' : 's'}. The first: ${found[0]}`, () => { if (found.length) throw new Error(found.join('\n')); });
}

/** Compiles a few lines that use the learner's types. True when they fit. */
export function fits(code) {
  const folder = mkdtempSync(join(tmpdir(), 'desk-types-'));
  try {
    writeFileSync(join(folder, 'try.ts'), code);
    writeFileSync(join(folder, 'tsconfig.json'), JSON.stringify({
      compilerOptions: { target: 'ES2022', module: 'ESNext', moduleResolution: 'bundler', lib: ['ES2022', 'DOM'], strict: true, noEmit: true, types: [], allowImportingTsExtensions: true },
      files: ['try.ts'],
    }));
    return tsc(['-p', folder], folder).length === 0;
  } finally {
    rmSync(folder, { recursive: true, force: true });
  }
}

/** The rows of the first table in a Markdown text, without its headings. */
export function tableRows(text) {
  const lines = text.split(/\r?\n/).filter((l) => l.trim().startsWith('|'));
  return lines.slice(2).map((l) => l.trim().replace(/^\||\|$/g, '').split('|').map((cell) => cell.trim()));
}
export const wordsIn = (text = '') => text.split(/\s+/).filter((w) => /\w/.test(w)).length;

/** The automated scan for Section 508: axe, with the rules of WCAG 2.0 A and AA. */
export async function scan(page) {
  const { default: Axe } = await import('@axe-core/playwright');
  return (await new Axe({ page }).withTags(['wcag2a', 'wcag2aa']).analyze()).violations;
}

/** Runs one of the check's own Java test classes on a copy of service/. Gives back each test's name with its error, or null when it passed. */
export async function runJava(testFile, change = () => {}) {
  const copy = mkdtempSync(join(tmpdir(), 'desk-service-'));
  atTheEnd(async () => rmSync(copy, { recursive: true, force: true }));
  cpSync(join(HERE, 'service'), copy, { recursive: true, filter: (from) => basename(from) !== 'target' });
  const name = basename(testFile, '.java');
  cpSync(join(HERE, testFile), join(copy, 'src/test/java/casedesk/web', basename(testFile)));
  change(copy);
  const windows = process.platform === 'win32';
  const [command, first] = windows ? ['cmd.exe', ['/c', 'mvnw.cmd']] : ['sh', ['./mvnw']];
  const child = spawn(command, [...first, '-q', 'test', `-Dtest=${name}`], { cwd: copy });
  let said = '';
  for (const stream of [child.stdout, child.stderr]) stream.on('data', (d) => { said += d; });
  await new Promise((resolve) => { child.on('close', resolve); });
  const report = join(copy, `target/surefire-reports/TEST-casedesk.web.${name}.xml`);
  if (!existsSync(report)) {
    const error = said.split('\n').find((l) => /^\[ERROR\].*\.java/.test(l)) ?? said.split('\n').find((l) => l.startsWith('[ERROR]')) ?? 'mvnw gave no reason';
    return { stopped: error.replace(copy, '').trim() };
  }
  const tests = {};
  for (const [, test, end] of readFileSync(report, 'utf8').matchAll(/<testcase name="([^"]+)"[^>]*?(\/>|>[\s\S]*?<\/testcase>)/g)) {
    tests[test] = /<(failure|error)/.test(end) ? end : null;
  }
  const start = Object.values(tests).find((e) => e?.includes('ApplicationContext'));
  if (start) {
    const why = [...(start + said).matchAll(/Caused by: [\w.]+: (.*)/g)].map((m) => m[1]).filter((l) => !/ApplicationContext/.test(l)).pop()?.slice(0, 200) ?? '';
    return { stopped: /docker|container/i.test(why) ? `The tests have no database: ${why}` : `it does not start: ${why}` };
  }
  return { tests };
}

/** The migrations that were released before this exercise, unchanged. */
export function changedMigrations(known) {
  const folder = join(HERE, 'service/src/main/resources/db/migration');
  return Object.entries(known).filter(([name, hash]) => {
    const text = existsSync(join(folder, name)) ? readFileSync(join(folder, name), 'utf8').replaceAll('\r', '') : '';
    return createHash('sha256').update(text).digest('hex').slice(0, 16) !== hash;
  }).map(([name]) => name);
}

/** True when something answers at this address on this machine. */
export const answers = (address) => fetch(address, { redirect: 'manual' }).then(() => true, () => false);

/** True when the practice sign-in server signed this token for our screen, and it has not run out. */
async function isGoodToken(header) {
  const [head, body, signature] = (header ?? '').replace(/^Bearer /, '').split('.');
  if (!signature || !header.startsWith('Bearer ')) return false;
  const { keys } = await (await fetch('http://localhost:9000/sign-in/oauth2/jwks')).json();
  const says = JSON.parse(Buffer.from(body, 'base64url'));
  return [says.aud].flat().includes('case-desk-screen') && says.exp * 1000 > Date.now()
    && keys.some((jwk) => verify('RSA-SHA256', Buffer.from(`${head}.${body}`), createPublicKey({ key: jwk, format: 'jwk' }), Buffer.from(signature, 'base64url')));
}

/**
 * Stands between the check's browser and the programs. The browser asks for http://localhost:5173, and gets the screen
 * that the check started. The sign-in is the real one. The check answers for the service, so your database is not touched.
 */
export async function startStandIn(screen) {
  const desk = { cases: [...CASES], sent: [], calls: [], refused: 0, forgets: false };
  const server = createHttpServer(async (request, response) => {
    const url = new URL(request.url);
    const chunks = [];
    for await (const chunk of request) chunks.push(chunk);
    const answer = (status, json) => response.writeHead(status, { 'Content-Type': 'application/json' }).end(JSON.stringify(json));
    if (url.host !== 'localhost:5173') return answer(502, { why: 'The browser may ask the screen\'s address only.' });
    if (url.pathname === '/api/cases') {
      const good = await isGoodToken(request.headers.authorization).catch(() => false);
      desk.calls.push({ method: request.method, good, header: request.headers.authorization });
      if (!good) return answer(401, {});
      if (request.method === 'GET') return answer(200, desk.cases);
      const sent = JSON.parse(Buffer.concat(chunks).toString() || '{}');
      desk.sent.push(sent);
      if (!/^R-(100[1-6]|3\d{3})$/.test(sent.returnNo)) return answer(404, { code: 'RETURN_NOT_FOUND' });
      if (desk.cases.some((c) => c.returnNo === sent.returnNo && c.issue === sent.issue)) {
        desk.refused++;
        return answer(409, { code: 'DATABASE_RULE' });
      }
      if (!sent.issue || !(sent.balanceDue >= 0 && sent.balanceDue <= 500000)) return answer(400, { code: 'CHECK_THE_FIELDS', fields: [sent.issue ? 'balanceDue' : 'issue'] });
      const made = { caseId: 2004 + desk.sent.length, returnNo: sent.returnNo, issue: sent.issue, status: 'open', openedOn: '2027-02-04', balanceDue: Number(sent.balanceDue) };
      if (!desk.forgets) desk.cases = [made, ...desk.cases];
      return answer(201, made);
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

/** Runs browser tests of screen/e2e through the stand-in. Gives back each test's name with its first error, or '' when it passed. */
export async function runBrowserTests(files, proxy) {
  const folder = join(HERE, 'screen/node_modules/.check');
  mkdirSync(folder, { recursive: true });
  const config = join(folder, 'playwright.config.mjs');
  writeFileSync(config, `export default ${JSON.stringify({
    testDir: join(HERE, 'screen/e2e'), outputDir: join(folder, 'results'), timeout: 15_000, workers: 3, reporter: 'json',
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
  await page.getByRole('button', { name: 'Sign in' }).click({ timeout: 3000 });
  await page.getByLabel('Username').fill(name, { timeout: 5000 });
  await page.getByLabel('Password').fill('practice');
  await page.getByRole('button', { name: 'Sign in' }).click();
}
