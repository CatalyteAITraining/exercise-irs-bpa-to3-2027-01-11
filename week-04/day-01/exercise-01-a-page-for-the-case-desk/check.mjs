// The exercise's check: node check.mjs
// It opens page/index.html in a browser without a window, wide and narrow. It changes nothing.
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';
import { HERE, expect, expectAmount, field, look, openBrowser, openButton, rowOf, run } from './check-tools.mjs';

const SAMPLES = [
  [1049, 'R-1002', 'math error', 'open', '2026-08-24', 180], [1045, 'R-1002', 'income mismatch', 'open', '2026-07-06', 2400],
  [1043, 'R-1001', 'late filing', 'on hold', '2026-06-09', 310.4], [1041, 'R-1002', 'late filing', 'closed', '2026-05-04', 0],
];

await run(async () => {
  const browser = await openBrowser();
  const page = await browser.newPage({ viewport: { width: 1200, height: 800 } });
  await page.goto(pathToFileURL(join(HERE, 'page/index.html')).href);

  for (const name of ['Return number', 'Issue', 'Balance due']) {
    await look(`Form: no input has a label "${name}" of its own. A placeholder is not a label.`, async () => {
      await expect(field(page, name)).toBeVisible();
      expect(await field(page, name).evaluate((e) => [...e.labels].some((l) => l.innerText.trim() && l.offsetHeight > 0))).toBe(true);
    });
  }
  await look('Form: there is no button "Open case" in the form.', async () => {
    await expect(openButton(page)).toBeVisible();
    expect(await openButton(page).evaluate((e) => Boolean(e.closest('form') ?? e.form))).toBe(true);
  });

  const missing = [];
  for (const [caseId, ...words] of SAMPLES) {
    const row = rowOf(page, caseId);
    try {
      await expect(row).toHaveCount(1, { timeout: 500 });
      for (const word of words.slice(0, 4)) await expect(row).toContainText(word, { timeout: 500 });
      await expectAmount(row, words[4]);
    } catch { missing.push(caseId); }
  }
  await look(`Table: each case needs one row with its six values. Not complete: ${missing.join(', ')}.`, () => expect(missing).toEqual([]));
  await look('Table: each column needs a heading at its top, in a th.', async () => {
    const columns = await rowOf(page, 1049).getByRole('cell').count() + await rowOf(page, 1049).getByRole('rowheader').count();
    expect(columns).toBeGreaterThan(5);
    await expect(page.getByRole('columnheader').filter({ hasText: /\S/ })).toHaveCount(columns);
  });

  const box = (locator) => locator.first().boundingBox({ timeout: 1000 });
  await look('Layout: on a window 1200 pixels wide, the form and the table are not beside each other.', async () => {
    const [form, table] = [await box(page.locator('form')), await box(page.getByRole('table'))];
    expect(form.x + form.width <= table.x + 1 || table.x + table.width <= form.x + 1).toBe(true);
    expect(form.y < table.y + table.height && table.y < form.y + form.height).toBe(true);
  });
  await page.setViewportSize({ width: 320, height: 640 });
  const cut = await page.evaluate(() => {
    const outside = [...document.querySelectorAll('main *')].filter((e) => {
      const { left, right, width } = e.getBoundingClientRect();
      if (width === 0 || (left >= -1 && right <= 321)) return false;
      // Inside a box that slides sideways, the reader can reach it.
      for (let up = e.parentElement; up && up !== document.body; up = up.parentElement) {
        if (/auto|scroll/.test(getComputedStyle(up).overflowX) && up.getBoundingClientRect().right <= 321) return false;
      }
      return true;
    });
    return outside.length > 0 ? outside[0].tagName.toLowerCase() : document.documentElement.scrollWidth > 320 ? 'page' : '';
  });
  await look(`Layout: on a window 320 pixels wide, something is cut off sideways. The first: ${cut || 'the form or the table is not there yet'}.`, async () => {
    await expect(page.locator('form')).toBeVisible();
    await expect(page.getByRole('table').first()).toBeAttached();
    expect(cut).toBe('');
  });
}, 'the form has its labels, the table has its cases, and nothing is cut off at 320 pixels.');
