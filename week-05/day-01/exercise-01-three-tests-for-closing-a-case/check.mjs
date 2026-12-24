// The exercise's check: node check.mjs
// The sign-in server must run. The check runs your tests on copies: once with the code as it is, and then with one part of
// it broken. It answers for the service in the browser, so your files and your database stay as they are.
import { readdirSync } from 'node:fs';
import { join } from 'node:path';
import { HERE, changedFiles, failedIn, look, packages, read, run, runBrowserTests, runJava, signInRuns, startScreen, startStandIn, tableRows, whyFailed, wordsIn } from './check-tools.mjs';

const SUPPLIED = {
  'service/src/main/java/casedesk/closing/ClosingRule.java': '165254a37d3f38ad',
  'service/src/main/java/casedesk/closing/ClosingService.java': '33d7d2c422c0a731',
  'service/src/main/java/casedesk/closing/ClosingController.java': '8dd0891d1150b727',
  'service/src/main/java/casedesk/cases/JpaCaseStore.java': 'b969d15b7627867a',
  'service/src/main/java/casedesk/cases/TaxCase.java': '4b8d8eeb68d70d40',
  'service/src/main/java/casedesk/web/AccessRules.java': '6d99f494f6032076',
  'screen/src/CaseRow.tsx': '3abe43ca435ee58c',
  'screen/src/CaseTable.tsx': 'e1e8c769e99def5c',
  'screen/src/CaseDesk.tsx': 'b4c5094588d8651e',
  'screen/src/api.ts': 'd350d307fab77a70',
};

await run(async () => {
  const rows = tableRows(read('test-plan.md')).slice(1).filter((row) => wordsIn(row[0]) >= 2 && row[1] && row[2]);
  await look(`test-plan.md has ${rows.length} rows of your own with the first three columns full. Three are needed.`, rows.length >= 3);
  const missing = ['rule', 'request', 'browser'].filter((level) => !rows.some((row) => row[1].toLowerCase().includes(level)));
  if (rows.length >= 3) await look(`test-plan.md: no row of yours has the level ${missing.join(' or ')}.`, missing.length === 0);
  const broken = rows.filter((row) => wordsIn(row[3]) >= 4).length;
  await look(`test-plan.md: ${broken} rows of yours say how you broke the code and why the test failed. Three are needed.`, broken >= 3);

  const changed = changedFiles(SUPPLIED);
  if (!await look(`Not as it was supplied: ${changed.join(', ')}. Put it back with git restore and the name.`, changed.length === 0)) return;

  const rule = 'casedesk/closing/ClosingRule.java';
  const main = 'src/main/java/';
  const java = Promise.all([
    runJava({ tests: ['ClosingRuleTests', 'ClosingApiTests'] }),
    runJava({ tests: ['ClosingRuleTests'], database: false, change: { [main + rule]: ['<= 0', '< 0'] } }),
    runJava({ tests: ['ClosingRuleTests'], database: false, change: { [main + rule]: ['"5.00"', '"5.01"'] } }),
    runJava({ tests: ['ClosingApiTests'], change: { [`${main}casedesk/cases/JpaCaseStore.java`]: ['        cases.save(found);\n', ''] } }),
  ]);
  const files = readdirSync(join(HERE, 'screen/e2e')).filter((f) => f.endsWith('.spec.ts') && !['open-a-case.spec.ts', 'list-fails.spec.ts'].includes(f));
  let browser;
  if (!await packages()) await look('The packages of the week are not here. In the folder week-05, type: npm ci', false);
  else if (!await look('The browser test: there is no new file in screen/e2e whose name ends in .spec.ts.', files.length > 0)) browser = null;
  else if (await look('The sign-in server does not answer. Start it in the folder sign-in, and leave it running.', signInRuns())) browser = inTheBrowser(files);
  await inJava(await java);
  await browser;
}, 'three tests, each at its own level, and each one fails when its part is broken.');

async function inJava([asItIs, belowLimit, aboveLimit, notKept]) {
  if (!await look(`Your Java tests don't run: ${asItIs.stopped ?? 'ClosingRuleTests and ClosingApiTests have no test yet.'}`, !asItIs.stopped && Object.keys(asItIs.tests).length > 0)) return;
  const failed = failedIn(asItIs);
  if (!await look(`With nothing broken, ${failed[0]} fails: ${whyFailed(asItIs.tests[failed[0]])}`, failed.length === 0)) return;
  const has = (name) => Object.keys(asItIs.tests).some((test) => test.startsWith(name));
  if (await look('ClosingRuleTests has no test yet.', has('ClosingRuleTests.'))) {
    await look('ClosingRuleTests starts Spring. The rule needs none: build it with new.', !/SpringBootTest|SpringExtension/.test(read('service/src/test/java/casedesk/closing/ClosingRuleTests.java')));
    await look('ClosingRuleTests still passes when the largest amount that may be left over is a cent lower, or a cent higher.',
      failedIn(belowLimit).length > 0 && failedIn(aboveLimit).length > 0);
  }
  if (await look('ClosingApiTests has no test yet.', has('ClosingApiTests.'))) {
    await look('ClosingApiTests still passes when the service answers well and keeps nothing. Where would you see that?', failedIn(notKept).length > 0);
  }
}

async function inTheBrowser(files) {
  const deadButton = {
    name: 'dead-button', enforce: 'pre',
    transform: (code, id) => (id.split('?')[0].endsWith('/CaseRow.tsx') ? code.replace('onClose(deskCase.caseId)', 'undefined') : null),
  };
  const [good, forgetful, dead] = await Promise.all([startScreen(), startScreen([], '.check-2'), startScreen([deadButton], '.check-3')]);
  const failures = async (screen, forgets) => {
    const { desk, proxy } = await startStandIn(screen);
    desk.forgets = forgets;
    return Object.entries(await runBrowserTests(files, proxy)).filter(([, error]) => error).map(([name, error]) => `${name} (${error})`);
  };
  const [first, kept, clicked] = await Promise.all([failures(good, false), failures(forgetful, true), failures(dead, false)]);
  if (!await look(`Browser test: with nothing broken, it fails. ${first[0]}`, first.length === 0)) return;
  await look('Your browser test still passes when the button Close does nothing.', clicked.length > 0);
  await look('Your browser test still passes when the closed case is open again after a reload.', kept.length > 0);
}
