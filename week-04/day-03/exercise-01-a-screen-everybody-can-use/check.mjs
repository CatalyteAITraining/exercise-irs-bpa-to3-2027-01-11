// The exercise's check: node check.mjs
// It uses your screen as different people do: with a screen reader, with the keyboard alone, and with low vision.
// It says who is still stopped, and not where the fault is. It answers for the service itself, and changes nothing.
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { CASES, HERE, expect, expectCase, field, look, lookForTypeErrors, makeUpTheService, open, openBrowser, rowOf, run, scan, startScreen, tableRows, wordsIn } from './check-tools.mjs';

await run(async () => {
  await lookForTypeErrors();
  const address = await startScreen();
  const browser = await openBrowser();
  async function openScreen() {
    const page = await (await browser.newContext()).newPage();
    const desk = await makeUpTheService(page);
    await open(page, address);
    return { page, desk };
  }
  // Without a label an input has no name, so here they are found by their place.
  const input = (page, n) => page.locator('form input').nth(n);

  const { page, desk } = await openScreen();
  await look('The list must still show every case.', async () => { for (const one of CASES) await expectCase(page, one); });
  const found = await scan(page);
  await look(`The scan still finds ${found.length} kind${found.length === 1 ? '' : 's'} of fault. See them with: node scan.mjs`, () => expect(found.map((f) => f.id)).toEqual([]));
  await look('Somebody who can\'t see the screen is not told the name of each input.', async () => {
    for (const name of ['Return number', 'Issue', 'Balance due']) {
      await expect(field(page, name)).toBeVisible();
      expect(await field(page, name).evaluate((e) => [...e.labels].some((l) => l.innerText.trim() && l.offsetHeight > 0))).toBe(true);
    }
  });

  await look('Somebody who uses only the keyboard can\'t open a case.', async () => {
    await input(page, 0).focus();
    await page.keyboard.type('R-3009');
    await page.keyboard.press('Tab');
    await page.keyboard.type('penalty query');
    await page.keyboard.press('Tab');
    await page.keyboard.type('20');
    await page.keyboard.press('Tab');
    await expect(page.getByRole('button', { name: 'Open case' })).toBeFocused();
    await page.keyboard.press('Enter');
    await expect(rowOf(page, 2005)).toHaveCount(1);
    expect(desk.sent.length).toBe(1);
  });

  const second = await openScreen();
  await expect(rowOf(second.page, 2001)).toHaveCount(1);
  await second.page.getByText('Open case', { exact: true }).click();
  await look('Somebody who can\'t see the screen is not told what is wrong with an input, when it has a message.', async () => {
    for (const n of [0, 1]) await expect(input(second.page, n)).toHaveAccessibleDescription(/\w+ \w+/);
    // Two messages with one id: both inputs would point at the first message, and the second input would tell the wrong thing.
    const ids = await second.page.locator('form [id]').evaluateAll((all) => all.map((e) => e.id));
    expect(ids.length).toBe(new Set(ids).size);
    expect(second.desk.sent.length).toBe(0);
  });
  const later = (await scan(second.page)).map((f) => f.id).filter((id) => !found.some((f) => f.id === id));
  await look(`With the messages showing, the scan finds: ${later.join(', ')}.`, () => expect(later).toEqual([]));

  const written = tableRows(readFileSync(join(HERE, 'who-is-stopped.md'), 'utf8')).filter((row) => wordsIn(row[1]) >= 3 && wordsIn(row[2]) >= 4 && row[3]);
  await look(`who-is-stopped.md has ${written.length} full rows of 6: what was wrong, who is stopped and how, and how you found it.`, () => expect(written.length).toBeGreaterThan(5));
}, 'nobody is stopped by the six faults any more. Compare your reasons in the recap.');
