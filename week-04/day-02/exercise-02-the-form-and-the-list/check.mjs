// The exercise's check: node check.mjs
// It starts your screen on a port of its own, and answers for the service itself. So nothing else has to run, and nothing is saved.
import { CASES, expect, expectAmount, expectCase, field, fill, look, lookForTypeErrors, makeUpTheService, open, openBrowser, openButton, rowOf, run, startScreen } from './check-tools.mjs';

await run(async () => {
  await lookForTypeErrors();
  const address = await startScreen();
  const browser = await openBrowser();
  async function openScreen() {
    const page = await browser.newPage();
    const seen = { said: [], loads: 0 };
    page.on('console', (m) => seen.said.push(m.text()));
    page.on('request', (r) => { if (r.isNavigationRequest()) seen.loads++; });
    const desk = await makeUpTheService(page);
    await open(page, address);
    return { page, desk, seen };
  }

  const { page, desk, seen } = await openScreen();
  const listed = await look('List: when the page opens, it must show the cases that the service sends, not the sample cases.', async () => {
    for (const one of CASES) await expectCase(page, one);
    await expect(rowOf(page, 1049)).toHaveCount(0);
  });
  await look('List: the page asks the service again and again. Which list does your effect wait for?', async () => {
    await page.waitForTimeout(500);
    expect(desk.asked).toBeLessThan(5);
  });
  const formThere = await look('Form: the page needs the three labelled inputs, and what is typed must stay in them.', async () => {
    await fill(page, 'R-3009', 'penalty query', '1250.5');
    for (const [name, value] of [['Return number', 'R-3009'], ['Issue', 'penalty query'], ['Balance due', '1250.5']]) {
      await expect(field(page, name)).toHaveValue(value);
    }
  });
  if (!formThere) return;
  await openButton(page).click({ timeout: 2000 }).catch(() => {});
  const sent = await look('Form: the button must send one request to the service, and the page must not load again.', async () => {
    await expect.poll(() => desk.sent.length).toBeGreaterThan(0);
    await page.waitForTimeout(200);
    expect(desk.sent.length).toBe(1);
    expect(seen.loads).toBe(1);
  });
  if (sent) {
    await look('Form: what is sent must hold returnNo, issue and balanceDue as they were typed.', () => {
      expect({ ...desk.sent[0], balanceDue: Number(desk.sent[0].balanceDue) }).toEqual({ returnNo: 'R-3009', issue: 'penalty query', balanceDue: 1250.5 });
    });
    await look('New case: it must show in the list one time, with no reload, and with the number that the service answered.', async () => {
      const row = rowOf(page, 2005);
      await expect(row).toHaveCount(1);
      await expectAmount(row, 1250.5);
      await expect(page.getByRole('row').filter({ hasText: 'R-3009' })).toHaveCount(1);
      if (listed) await expect(rowOf(page, 2001)).toHaveCount(1);
    });
    await look('Form: after a case is opened, the three inputs must be empty again.', async () => {
      for (const name of ['Return number', 'Issue', 'Balance due']) await expect(field(page, name)).toHaveValue('');
    });
    await look('Form: the Enter key in an input must send the form too.', async () => {
      const other = await openScreen();
      await fill(other.page, 'R-3010', 'late payment', '20');
      await field(other.page, 'Balance due').press('Enter');
      await expect.poll(() => other.desk.sent.length).toBe(1);
      expect(other.seen.loads).toBe(1);
    });
  }
  await look('React warns in the browser\'s console. Open it with F12 and read the first red line.', () => {
    expect(seen.said.filter((l) => /unique .*key.* prop|uncontrolled|without an `onChange`|Cannot update a component/.test(l))).toEqual([]);
  });
}, 'the form and the list share their state, and the cases come from the service.');
