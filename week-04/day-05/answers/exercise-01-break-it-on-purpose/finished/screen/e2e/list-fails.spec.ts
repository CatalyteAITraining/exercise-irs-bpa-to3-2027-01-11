import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('when the cases can\'t be loaded, the page says so', async ({ page }) => {
  // The browser never asks the service. Each call for the cases gets this answer.
  await page.route('**/api/cases', (route) => route.fulfill({ status: 500 }));
  await signIn(page, 'robin');
  await expect(page.getByRole('alert')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Try again' })).toBeVisible();
});
