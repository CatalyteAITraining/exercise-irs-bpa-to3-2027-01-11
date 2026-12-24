import { expect, type Page } from '@playwright/test';

/** Opens the screen and signs in. robin is a worker; dana is a supervisor. */
export async function signIn(page: Page, name: 'robin' | 'dana') {
  await page.goto('/');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await page.getByLabel('Username').fill(name);
  await page.getByLabel('Password').fill('practice');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page.getByText(`Signed in as ${name}`)).toBeVisible();
}
