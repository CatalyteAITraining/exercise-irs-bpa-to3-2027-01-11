// The exercise's check: node check.mjs
// The sign-in server must run. The check runs your browser tests two times, against screens that it starts by itself:
// once as the screen is, and once with break 4 in it. It answers for the service, so your database stays as it is.
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { BREAKS, isSupplied } from './break.mjs';
import { HERE, answers, expect, look, open, openBrowser, run, runBrowserTests, startScreen, startStandIn, tableRows, wordsIn } from './check-tools.mjs';

await run(async () => {
  const mended = await look('Something is still broken. Type: node break.mjs back', () => expect(existsSync(join(HERE, '.broken'))).toBe(false));
  if (mended) {
    const changed = Object.values(BREAKS).filter((one) => !isSupplied(one)).map((one) => one.file);
    await look(`Not as it was supplied: ${changed.join(', ')}. Put it back with git restore and the name.`, () => expect(changed).toEqual([]));
  }
  // The row of break 1 is for whoever finishes early, so it may stay empty.
  const rows = tableRows(readFileSync(join(HERE, 'what-noticed.md'), 'utf8')).slice(0, 5).filter((row) => !row[0].startsWith('1.'));
  const full = rows.filter((row) => wordsIn(row[1]) > 0 && wordsIn(row[2]) >= 3);
  await look(`what-noticed.md has ${full.length} full rows of 4 (breaks 3, 2, 4, and 4 again): what you expected, and what happened, in a few words.`, () => expect(full.length).toBe(4));

  if (!mended) return;
  const files = readdirSync(join(HERE, 'screen/e2e')).filter((f) => f.endsWith('.spec.ts'));
  if (!await look('Your new test: there is no new file in screen/e2e whose name ends in .spec.ts.', () => expect(files.length).toBeGreaterThan(1))) return;
  if (!await look('The sign-in server does not answer. Start it in the folder sign-in, and leave it running.', async () => expect(await answers('http://localhost:9000/sign-in/oauth2/jwks')).toBe(true))) return;

  const failed = (tests) => Object.entries(tests).filter(([, error]) => error).map(([name, error]) => `${name} (${error})`);
  // Vite is slow the first time it sends a page. One visit first, so that no test waits for that.
  const browser = await openBrowser();
  const visit = async (address) => { await open(await browser.newPage(), address); return address; };
  const asItIs = await startStandIn(await visit(await startScreen()));
  const first = failed(await runBrowserTests(files, asItIs.proxy));
  if (!await look(`Browser tests: with nothing broken, one fails. ${first[0]}`, () => expect(first).toEqual([]))) return;
  const { from, to } = BREAKS[4];
  const breakFour = {
    name: 'break-four', enforce: 'pre',
    transform: (code, id) => (id.split('?')[0].endsWith('/CaseDesk.tsx') ? code.replaceAll('\r\n', '\n').replace(from, to) : null),
  };
  const broken = await startStandIn(await visit(await startScreen([breakFour], '.check-broken')));
  const second = failed(await runBrowserTests(files, broken.proxy));
  await look('Your new test: with break 4 in the screen, every browser test still passes. What should the person see when the list fails?', () => expect(second.length).toBeGreaterThan(0));
}, 'nothing is broken any more, and your new test notices the one that nothing noticed.');
