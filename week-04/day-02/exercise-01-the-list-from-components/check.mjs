// The exercise's check: node check.mjs
// It starts your screen on a port of its own, and gives it other sample cases than yours. It changes nothing.
import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { CASES, HERE, expect, expectCase, fits, look, lookForTypeErrors, open, openBrowser, rowOf, run, startScreen } from './check-tools.mjs';

const src = join(HERE, 'screen/src');
const code = readdirSync(src).filter((f) => f.endsWith('.tsx')).map((f) => readFileSync(join(src, f), 'utf8')).join('\n');

await run(async () => {
  await look('Types: Case in api.ts must have the six fields of the service: three words, a date as text, and two numbers.', () => {
    const api = JSON.stringify(join(src, 'api.ts').replaceAll('\\', '/'));
    expect(fits(`import type { Case } from ${api};
      const one: Case = { caseId: 1, returnNo: 'R-1', issue: 'late filing', status: 'on hold', openedOn: '2026-01-02', balanceDue: 1.5 };
      export const numbers: number[] = [one.caseId, one.balanceDue];
      export const words: string[] = [one.returnNo, one.issue, one.status, one.openedOn];
      // @ts-expect-error A number is not a word.
      export const wrong: Case = { ...one, returnNo: 5 };
      // @ts-expect-error A word is not a number.
      export const alsoWrong: Case = { ...one, balanceDue: '1.5' };`)).toBe(true);
  });
  await lookForTypeErrors();
  await look('Types: "any" switches the types off. Give each component\'s props their real type.', () => {
    expect(/(:|<|\bas)\s*any\b/.test(code)).toBe(false);
  });
  for (const name of ['CaseTable', 'CaseRow', 'StatusLabel']) {
    await look(`Components: nothing uses <${name}> yet.`, () => expect(code.includes(`<${name}`)).toBe(true));
  }

  const address = await startScreen();
  const browser = await openBrowser();
  async function openWith(cases) {
    const page = await browser.newPage();
    const said = [];
    page.on('console', (m) => said.push(m.text()));
    await page.route(/\/src\/sampleCases\.ts/, (route) => route.fulfill({ contentType: 'text/javascript', body: `export const sampleCases = ${JSON.stringify(cases)};` }));
    await open(page, address);
    return { page, said };
  }
  const { page, said } = await openWith(CASES);
  const listed = await look('List: each case of sampleCases needs one row with its six values. The status is a word, not only a colour.', async () => {
    for (const one of CASES) await expectCase(page, one);
  });
  if (!listed) return;
  await look('List: each column needs a heading at its top, in a th.', async () => {
    await expect(page.getByRole('columnheader').filter({ hasText: /\S/ })).toHaveCount(await rowOf(page, 2001).locator('td, th').count(), { timeout: 1000 });
  });
  await look('List: React warns in the browser\'s console that a row has no key.', async () => {
    expect(said.filter((l) => /unique .*key.* prop/.test(l))).toEqual([]);
  });
  await look('Empty list: when there are no cases, the page must say so in one line.', async () => {
    const lines = async (p) => (await p.locator('main').innerText()).split(/[\n\t]/).map((l) => l.trim()).filter(Boolean);
    const empty = await openWith([]);
    const usual = await lines(page);
    expect((await lines(empty.page)).filter((l) => !usual.includes(l)).length).toBe(1);
  });
}, 'the list is built from your components, every value has its type, and an empty list says so.');
