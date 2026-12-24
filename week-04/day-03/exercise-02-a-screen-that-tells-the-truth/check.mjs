// The exercise's check: node check.mjs
// It starts your screen on a port of its own, and answers for the service itself: slowly, badly, or not at all. At the
// same time it tests a copy of your service, with a database for tests. Nothing has to run, and nothing of yours changes.
import { CASES, changedMigrations, expect, expectCase, field, fill, look, lookForTypeErrors, makeUpTheService, open, openBrowser, openButton, rowOf, run, runJava, startScreen } from './check-tools.mjs';

const RELEASED = {
  'V1__case_desk_tables.sql': '933c0ec9764eee7d',
  'V2__case_desk_rows.sql': '56fe9ad925730863',
  'V3__late_payment_penalty.sql': '187944f9677307ed',
};

await run(async () => {
  const java = runJava('check-java/BalanceRuleCheck.java');
  await lookForTypeErrors();
  const address = await startScreen();
  const browser = await openBrowser();
  async function openScreen(prepare = () => {}) {
    const page = await browser.newPage();
    const desk = await makeUpTheService(page);
    prepare(desk);
    await open(page, address);
    return { page, desk };
  }
  // A page may keep an empty alert ready.
  const alert = (page) => page.getByRole('alert').filter({ hasText: /\S/ }).first();
  const FAILURES = (desk) => [desk.refuse(500, 'UNEXPECTED'), () => 'no answer'];

  await look('List: while the cases are on their way, a message with the word Loading must show, in an element with role="status".', async () => {
    let go;
    const wait = new Promise((resolve) => { go = resolve; });
    const { page } = await openScreen((d) => { d.list = async () => { await wait; return { json: CASES }; }; });
    await expect(page.getByRole('status').filter({ hasText: /loading/i })).toBeVisible();
    go();
    await expectCase(page, CASES[0]);
    await expect(page.getByText(/loading/i)).toHaveCount(0);
  });
  await look('List: when the cases can\'t be loaded, a message must say so, in an element with role="alert", and Loading must go.', async () => {
    for (const n of [0, 1]) {
      const { page } = await openScreen((d) => { d.list = FAILURES(d)[n]; });
      await expect(alert(page)).toBeVisible();
      await expect(page.getByText(/loading/i)).toHaveCount(0);
    }
  });
  await look('List: a button "Try again" must load the cases again, and the message must go.', async () => {
    const { page, desk } = await openScreen((d) => { d.list = FAILURES(d)[0]; });
    const again = page.getByRole('button', { name: 'Try again' });
    await expect(again).toBeVisible();
    desk.list = null;
    await again.click();
    await expectCase(page, CASES[2]);
    await expect(page.getByRole('alert').filter({ hasText: /\S/ })).toHaveCount(0);
  });

  const { page, desk } = await openScreen();
  await expect(rowOf(page, 2001)).toHaveCount(1);
  const balance = field(page, 'Balance due');
  const number = (await balance.getAttribute('type')) === 'number';
  await look('Rule in the screen: a balance that breaks the rule must get a message at Balance due, and must not be sent.', async () => {
    for (const bad of ['500000.01', '-1', '', '12.345', ...(number ? [] : ['abc'])]) {
      await fill(page, 'R-3009', 'penalty query', '5');
      await balance.fill(bad);
      await openButton(page).click();
      await expect(balance, bad).toHaveAccessibleDescription(/\w+ \w+/);
      if (bad === '500000.01') await expect(balance).toHaveAccessibleDescription(/500,?000/);
    }
    expect(desk.sent.length).toBe(0);
  });
  await look('Rule in the screen: 0, 1250.50 and 500000 are allowed, so they must be sent, and no message may stay at Balance due.', async () => {
    for (const good of ['0', '1250.50', '500000']) {
      const before = desk.sent.length;
      await fill(page, 'R-3009', `issue ${good}`, good);
      await openButton(page).click();
      await expect.poll(() => desk.sent.length, good).toBe(before + 1);
      // The new row shows that the answer has come, and the form is ready for the next case.
      await expect(page.getByRole('row').filter({ hasText: `issue ${good}` })).toHaveCount(1);
      await page.waitForTimeout(100);
      await expect(balance).not.toHaveAttribute('aria-invalid', 'true');
    }
  });

  const refused = async (answer, at, notAt) => {
    const one = await openScreen((d) => { d.open = answer(d); });
    await fill(one.page, 'R-3009', 'penalty query', '20');
    await openButton(one.page).click();
    for (const name of at) await expect(field(one.page, name)).toHaveAccessibleDescription(/\w+ \w+/);
    for (const name of notAt) await expect(field(one.page, name)).toHaveAccessibleDescription('');
    await expect(field(one.page, 'Issue')).toHaveValue('penalty query');
    return one.page;
  };
  await look('Service says no: for 400 CHECK_THE_FIELDS, a message must show at each field that the answer names, and only there.', async () => {
    await refused((d) => d.refuse(400, 'CHECK_THE_FIELDS', { fields: ['issue'] }), ['Issue'], ['Return number', 'Balance due']);
    await refused((d) => d.refuse(400, 'CHECK_THE_FIELDS', { fields: ['balanceDue', 'returnNo'] }), ['Return number', 'Balance due'], ['Issue']);
  });
  await look('Service says no: for 404 RETURN_NOT_FOUND, a message must show at Return number.', async () => {
    await refused((d) => d.refuse(404, 'RETURN_NOT_FOUND'), ['Return number'], ['Issue', 'Balance due']);
  });
  await look('Every other failure to open a case needs a message with role="alert", and what was typed must stay.', async () => {
    for (const how of [(d) => d.refuse(409, 'DATABASE_RULE'), (d) => d.refuse(400, 'CHECK_THE_FIELDS'), ...[0, 1].map((n) => (d) => FAILURES(d)[n])]) {
      const one = await refused(how, [], []);
      await expect(alert(one)).toBeVisible();
      await expect(field(one, 'Return number')).toHaveValue('R-3009');
      await expect(field(one, 'Balance due')).toHaveValue('20');
    }
  });

  const changed = changedMigrations(RELEASED);
  await look(`Database: ${changed.join(' and ')} was already released. Put it back, and write your rule in a new file.`, () => expect(changed).toEqual([]));
  const { tests, stopped } = await java;
  if (!await look(`Service: ${stopped}`, () => expect(stopped).toBeUndefined())) return;
  await look('Rule in the service: a balance above 500000.00, or below 0.00, must be answered 400 with the field balanceDue.', () => expect(tests.serviceRefuses).toBeNull());
  await look('Rule in the service: 0.00 and 500000.00 are allowed.', () => expect(tests.serviceTakes).toBeNull());
  await look('Rule in the database: the table must refuse a balance above 500000.00, or below 0.00, by itself.', () => expect(tests.databaseRefuses).toBeNull());
  await look('Rule in the database: 0.00 and 500000.00 are allowed.', () => expect(tests.databaseTakes).toBeNull());
}, 'the screen says what happens in every state, and the rule holds in three places.');
