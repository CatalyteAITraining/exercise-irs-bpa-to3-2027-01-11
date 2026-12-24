// The automated scan, for a page of this folder: node scan.mjs index.html
// It opens the page by itself and changes nothing. The exercise has a scan of its own.
import { open, openBrowser, scan, startScreen } from './check-tools.mjs';

const name = process.argv[2] ?? 'index.html';
const address = await startScreen();
const browser = await openBrowser();
const page = await (await browser.newContext()).newPage();
await open(page, `${address}/${name}`);
const found = await scan(page);
console.log(`${name}: the scan finds ${found.length} kind${found.length === 1 ? '' : 's'} of fault.`);
for (const { help, nodes, helpUrl } of found) {
  console.log(`\n- ${help}\n  Read more: ${helpUrl}`);
  for (const { html } of nodes) console.log(`  Here: ${html}`);
}
process.exit(0);
