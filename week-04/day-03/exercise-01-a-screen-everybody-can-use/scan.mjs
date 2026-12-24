// An automated scan of your screen for faults against Section 508: node scan.mjs
// It opens the screen by itself, with made-up cases, and changes nothing. It can't see every fault: you look for the rest by hand.
import { makeUpTheService, open, openBrowser, scan, startScreen } from './check-tools.mjs';

const address = await startScreen();
const browser = await openBrowser();
const page = await (await browser.newContext()).newPage();
await makeUpTheService(page);
await open(page, address);
await page.getByRole('row').nth(1).waitFor({ timeout: 5000 }).catch(() => {});
const found = await scan(page);
console.log(`The scan finds ${found.length} kind${found.length === 1 ? '' : 's'} of fault.`);
for (const { help, nodes, helpUrl } of found) {
  console.log(`\n- ${help}\n  Read more: ${helpUrl}`);
  for (const { html } of nodes) console.log(`  Here: ${html}`);
}
process.exit(0);
