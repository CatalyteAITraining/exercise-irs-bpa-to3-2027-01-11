import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a balance below zero is refused, and the page says so', async ({ page }) => {
  await signIn(page, 'robin');
  await page.getByLabel('Return number').fill('R-1003');
  await page.getByLabel('Issue').fill('penalty query');
  await page.getByLabel('Balance due').fill('-1');
  await page.getByRole('button', { name: 'Open case' }).click();
  await expect(page.getByText('Give an amount from 0.00 to 500000.00')).toBeVisible();
});
