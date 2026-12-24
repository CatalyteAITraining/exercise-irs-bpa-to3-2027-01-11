// The exercise's check: node check.mjs
// The sign-in server must run. The check tries the desk in a browser of its own, without a window.
// Your files and your database stay as they are.
import { answerTo, look, openBrowser, packages, read, run, runJava, signInAs, signInRuns, startScreen, startStandIn, tableRows, wordsIn } from './check-tools.mjs';

const OUR_PAYMENTS = String.raw`package casedesk;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class OurPayments {

    @Autowired
    MockMvc mvc;

    @Test
    void payments() throws Exception {
        look(1042, 3, "2026-07-03");
        look(1045, 1, "2026-08-12");
        look(1046, 1, null);
        look(1050, 0, null);
    }

    private void look(int caseId, int payments, String lastPostedOn) throws Exception {
        mvc.perform(get("/api/cases/" + caseId + "/payments").with(jwt())).andExpect(status().isOk())
                .andExpect(jsonPath("$.payments").value(payments)).andExpect(jsonPath("$.lastPostedOn").value(lastPostedOn));
    }
}
`;

await run(async () => {
  const notes = read('findings.md');
  const second = notes.indexOf('\n## Complaint 2');
  await written('complaint 1', notes.slice(0, second), true);
  await written('complaint 2', notes.slice(second), false);
  const java = runJava({ tests: ['OurPayments'], add: { 'src/test/java/casedesk/OurPayments.java': OUR_PAYMENTS } });
  if (!await look('The packages of the week are not here. In the folder week-05, type: npm ci', packages())) return;
  if (await look('The sign-in server does not answer. Start it in the folder sign-in, and leave it running.', signInRuns())) await theSearch();
  const { stopped, tests } = await java;
  if (!await look(`Your service does not run: ${stopped}`, !stopped)) return;
  return tests['OurPayments.payments'] === null ? 'The second fault is mended too.' : 'The second fault is still there. Mend it if you have time.';
}, 'the first fault is mended, and both are written down with their evidence.');

async function written(name, part, mended) {
  const ideas = tableRows(part).filter((row) => row.every((cell) => /\w/.test(cell))).length;
  await look(`findings.md, ${name}: ${ideas} full rows of ideas. Two are needed.`, ideas >= 2);
  await look(`findings.md, ${name}: the cause is not written in a sentence.`, wordsIn(answerTo(part, '- The cause, in one sentence:')) >= 5);
  await look(`findings.md, ${name}: name the file, and the number of the line.`, /\w\.\w[^\n]*\d/.test(answerTo(part, '- The file and the line:')));
  if (mended) await look(`findings.md, ${name}: what you saw after your fix is missing.`, wordsIn(answerTo(part, '- After my fix, I saw:')) >= 3);
}

async function theSearch() {
  const { proxy } = await startStandIn(await startScreen());
  const page = await (await openBrowser({ proxy })).newPage();
  await page.goto('http://localhost:5173/');
  await signInAs(page, 'robin');
  const row = (caseId) => page.getByRole('row').filter({ hasText: String(caseId) });
  const shows = async (there, gone) => {
    try {
      for (const caseId of there) await row(caseId).waitFor({ timeout: 3000 });
      for (const caseId of gone) await row(caseId).waitFor({ state: 'detached', timeout: 3000 });
      return true;
    } catch { return false; }
  };
  const find = async (text) => {
    await page.getByRole('searchbox').or(page.getByLabel('Find cases')).fill(text, { timeout: 3000 });
    await page.getByRole('button', { name: 'Find' }).click({ timeout: 3000 });
  };
  if (!await look('The screen no longer shows the list of cases after a sign-in.', shows([2001, 2002, 2003], []))) return;
  await look('In the browser, a search for "late" still shows cases with another issue.', async () => { await find('late'); return shows([2002], [2001, 2003]); });
  await look('In the browser, an empty search does not bring back every case.', async () => { await find(''); return shows([2001, 2002, 2003], []); });
}
