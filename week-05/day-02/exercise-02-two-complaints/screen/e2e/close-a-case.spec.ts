import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a case that dana closes is still closed after a reload', async ({ page }) => {
  // The test opens a case of its own, because a case can be closed only once.
  const issue = `test ${Date.now()}`;
  await signIn(page, 'dana');
  await expect(page.getByRole('table')).toBeVisible();
  await page.getByLabel('Return number').fill('R-1003');
  await page.getByLabel('Issue').fill(issue);
  await page.getByLabel('Balance due').fill('0');
  await page.getByRole('button', { name: 'Open case' }).click();

  const row = page.getByRole('row').filter({ hasText: issue });
  await row.getByRole('button', { name: 'Close' }).click();
  await expect(row).toContainText('closed');

  await page.reload();
  await expect(row).toContainText('closed');
});
