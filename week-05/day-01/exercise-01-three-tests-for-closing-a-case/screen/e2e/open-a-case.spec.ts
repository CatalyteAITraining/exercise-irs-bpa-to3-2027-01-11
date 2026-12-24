import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a case that robin opens is still there after a reload', async ({ page }) => {
  // A return can have one case for each issue, so each run needs an issue of its own.
  const issue = `test ${Date.now()}`;
  await signIn(page, 'robin');
  // A person waits for the list before they type. So does the test.
  await expect(page.getByRole('table')).toBeVisible();
  await page.getByLabel('Return number').fill('R-1003');
  await page.getByLabel('Issue').fill(issue);
  await page.getByLabel('Balance due').fill('120.50');
  await page.getByRole('button', { name: 'Open case' }).click();
  await expect(page.getByText(issue)).toBeVisible();

  await page.reload();
  await expect(page.getByText(issue)).toBeVisible();
});
