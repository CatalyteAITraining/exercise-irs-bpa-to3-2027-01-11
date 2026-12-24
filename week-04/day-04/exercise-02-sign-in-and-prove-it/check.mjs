// The exercise's check: node check.mjs
// The sign-in server and the service must run. The check starts your screen by itself, and signs in as robin.
// It answers for the service, so your database stays as it is. It runs your browser test three times.
import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { CASES, HERE, answers, expect, expectCase, fill, look, lookForTypeErrors, open, openBrowser, openButton, rowOf, run, runBrowserTests, signInAs, startScreen, startStandIn } from './check-tools.mjs';

const SERVICE = 'http://localhost:8080/api/cases';

await run(async () => {
  const signIn = await look('The sign-in server does not answer. Start it in the folder sign-in, and leave it running.', async () => expect(await answers('http://localhost:9000/sign-in/oauth2/jwks')).toBe(true));
  const service = await look('The service does not answer at port 8080. Start it in the folder service, and leave it running.', async () => expect(await answers(SERVICE)).toBe(true));
  if (!signIn || !service) return;
  await look('The service at port 8080 lets somebody in without a sign-in. Is it the one of this exercise?', async () => expect((await fetch(SERVICE)).status).toBe(401));
  await lookForTypeErrors();
  await look('main.tsx names localhost. The screen has another address on another machine, so build redirect_uri from "here".', () => {
    expect(readFileSync(join(HERE, 'screen/src/main.tsx'), 'utf8')).not.toContain('localhost');
  });

  const { desk, proxy } = await startStandIn(await startScreen());
  const browser = await openBrowser({ proxy });
  const page = await browser.newPage();
  await open(page, 'http://localhost:5173/');
  const button = await look('Screen: somebody who is not signed in must see a button "Sign in", and no cases.', async () => {
    await expect(page.getByRole('button', { name: 'Sign in' })).toBeVisible();
    await expect(page.getByRole('table')).toHaveCount(0);
    expect(desk.calls.length).toBe(0);
  });
  if (!button) await look('Everything after the sign-in waits for that button.', () => { throw new Error('not tried'); });
  else {
    const there = await look('Screen: the button must lead to the sign-in page. Look at client_id and redirect_uri in main.tsx.', async () => {
      await page.getByRole('button', { name: 'Sign in' }).click();
      await expect(page.getByLabel('Username')).toBeVisible({ timeout: 5000 });
      await page.goto('http://localhost:5173/');
      await signInAs(page, 'robin');
      await expect(page).toHaveURL('http://localhost:5173/', { timeout: 5000 });
    });
    if (there) {
      await look('Screen: after the sign-in, the page must say: Signed in as robin.', () => expect(page.getByText('Signed in as robin')).toBeVisible());
      const listed = await look('Token: the call for the list must carry it, as "Authorization: Bearer" and the access token.', async () => {
        await expect.poll(() => desk.calls.some((c) => c.method === 'GET' && c.good)).toBe(true);
        await expectCase(page, CASES[0]);
      });
      if (listed) {
        await look('Token: the service at port 8080 refuses the token that your screen sends.', async () => {
          const { header } = desk.calls.findLast((c) => c.good);
          expect((await fetch(SERVICE, { headers: { authorization: header } })).status).toBe(200);
        });
      }
      await look('Token: the call that opens a case must carry it too, and the new case must show.', async () => {
        await fill(page, 'R-3009', 'penalty query', '20');
        await openButton(page).click();
        await expect.poll(() => desk.calls.some((c) => c.method === 'POST' && c.good)).toBe(true);
        await expect(rowOf(page, 2005)).toHaveCount(1);
      });
    }
  }

  const files = readdirSync(join(HERE, 'screen/e2e')).filter((f) => f.endsWith('.spec.ts'));
  if (!await look('Browser test: there is no file in screen/e2e whose name ends in .spec.ts yet.', () => expect(files.length).toBeGreaterThan(0))) return;
  if (!button) return;
  const failed = (tests) => Object.entries(tests).filter(([, error]) => error).map(([name, error]) => `${name} (${error})`);
  const again = async () => { desk.sent = []; return runBrowserTests(files, proxy); };
  const first = await again();
  const opened = desk.sent.length;
  if (!await look(`Browser test: it fails. ${failed(first)[0] ?? 'No test was found.'}`, () => { expect(failed(first)).toEqual([]); expect(Object.keys(first).length).toBeGreaterThan(0); })) return;
  await look('Browser test: it opens no case.', () => expect(opened).toBeGreaterThan(0));
  const second = await again();
  if (!await look('Browser test: the second time, the service refuses the case, because the return has one for this issue already. Give each run an issue of its own.', () => expect(desk.refused).toBe(0))) return;
  await look(`Browser test: it passes once, and fails the second time. ${failed(second)[0]}`, () => expect(failed(second)).toEqual([]));
  desk.forgets = true;
  const third = await again();
  await look('Browser test: it still passes when the service answers 201 but keeps nothing. What would show the difference?', () => expect(failed(third).length).toBeGreaterThan(0));
}, 'robin signs in, the token goes with each call, and your test proves that a case is kept.');
