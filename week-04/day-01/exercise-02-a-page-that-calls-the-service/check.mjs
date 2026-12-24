// The exercise's check: node check.mjs
// It opens your page in a browser without a window, and answers for the service itself. So nothing has to run, and nothing is saved.
import { readFile } from 'node:fs/promises';
import { basename, join } from 'node:path';
import { CASES, HERE, expect, expectAmount, expectCase, fill, look, makeUpTheService, openBrowser, openButton, rowOf, run } from './check-tools.mjs';

const types = { html: 'text/html', css: 'text/css', js: 'text/javascript' };

await run(async () => {
  const browser = await openBrowser();
  async function openPage(prepare = () => {}, cases = CASES) {
    const page = await browser.newPage();
    const loads = { count: 0 };
    await page.route('http://desk.test/**', async (route) => {
      const name = basename(new URL(route.request().url()).pathname) || 'index.html';
      if (name === 'index.html') loads.count++;
      const body = await readFile(join(HERE, 'page', name)).catch(() => null);
      await route.fulfill(body ? { body, contentType: types[name.split('.').pop()] ?? 'text/plain' } : { status: 404 });
    });
    const desk = await makeUpTheService(page, cases);
    prepare(desk);
    await page.goto('http://desk.test/');
    return { page, desk, loads };
  }
  const lines = async (page) => (await page.locator('body').innerText()).split('\n').map((l) => l.trim()).filter(Boolean);
  const newLine = async (page, before) => {
    await expect.poll(async () => (await lines(page)).filter((l) => !before.includes(l)).length).toBeGreaterThan(0);
  };

  const { page, desk, loads } = await openPage();
  const listed = await look('List: the cases that the service sends are not all shown, each in one row with its six values.', async () => {
    await expectCase(page, CASES[0]);
    await expectCase(page, CASES[2]);
  });
  await look("List: a case's words must show exactly as they were sent, also when they hold a < or a tag.", async () => {
    await expect(rowOf(page, 2002)).toContainText('late filing <b>and</b> more');
  });
  await look('Failure: when the list can\'t be loaded, no line on the page says so.', async () => {
    const empty = await openPage(() => {}, []);
    await empty.page.waitForTimeout(300);
    const usual = await lines(empty.page);
    for (const how of [{ status: 500, json: {} }, 'no answer']) {
      const broken = await openPage((d) => { d.list = () => how; });
      await newLine(broken.page, usual);
    }
  });

  await fill(page, 'R-3009', 'penalty <i>query</i>', '1250.5');
  await openButton(page).click();
  const sent = await look('Form: the button must send one POST to /api/cases, and the page must not load again.', async () => {
    await expect.poll(() => desk.sent.length).toBeGreaterThan(0);
    await page.waitForTimeout(200);
    expect(desk.sent.length).toBe(1);
    expect(loads.count).toBe(1);
  });
  if (sent) {
    await look('Form: what is sent must be JSON, with returnNo, issue and balanceDue as they were typed.', async () => {
      expect({ ...desk.sent[0], balanceDue: Number(desk.sent[0].balanceDue) }).toEqual({ returnNo: 'R-3009', issue: 'penalty <i>query</i>', balanceDue: 1250.5 });
      expect(desk.cases.length).toBe(4);
    });
  }
  if (listed) {
    await look('New case: it must be in the list one time, with the number and the date that the service answered.', async () => {
      const row = rowOf(page, 2005);
      await expect(row).toHaveCount(1);
      await expect(row).toContainText('2027-02-01');
      await expect(row).toContainText('penalty <i>query</i>');
      await expectAmount(row, 1250.5);
      await expect(rowOf(page, 2001)).toHaveCount(1);
      await expect(page.getByRole('row').filter({ hasText: 'R-3009' })).toHaveCount(1);
    });
    await look('New case: it must come first in the list.', async () => {
      await expect(page.getByRole('row').filter({ hasText: /R-\d/ }).first()).toContainText('2005');
    });
  }
  await look('Failure: when a case can\'t be opened, a line on the page must say so, and no row may be added.', async () => {
    for (const how of [{ status: 409, json: {} }, 'no answer']) {
      const broken = await openPage((d) => { d.open = () => how; });
      await expect(rowOf(broken.page, 2001)).toHaveCount(1);
      const usual = await lines(broken.page);
      await fill(broken.page, 'R-3010', 'late payment', '20');
      await openButton(broken.page).click();
      await newLine(broken.page, usual);
      expect(broken.loads.count).toBe(1);
      await expect(broken.page.getByRole('row').filter({ hasText: 'R-3010' })).toHaveCount(0);
    }
  });
}, 'the page shows the cases of the service, opens a new one, and says when a call fails.');
