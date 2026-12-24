// The exercise's check: node check.mjs
// It runs your tests on copies of the service: once as your service is, and once with the saving as it was supplied.
// Then it plans calls of its own. Your files and your database stay as they are.
import { answerTo, changedFiles, failedIn, look, read, run, runJava, tableRows, textFiles, whyFailed, wordsIn } from './check-tools.mjs';

const SUPPLIED = {
  'service/src/main/resources/db/migration/V1__case_desk_tables.sql': '933c0ec9764eee7d',
  'service/src/main/resources/db/migration/V2__case_desk_rows.sql': '56fe9ad925730863',
  'service/src/main/resources/db/migration/V3__late_payment_penalty.sql': '187944f9677307ed',
  'service/src/main/resources/db/migration/V4__balance_due_within_limits.sql': '502137bbb67df733',
  'service/src/main/resources/db/migration/V5__callback.sql': 'abb2677a3c8056ca',
};
const STORE = 'src/main/java/casedesk/callbacks/CallbackStore.java';
const STORE_AS_SUPPLIED = `package casedesk.callbacks;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the planned calls in the table callback. */
@Repository
public class CallbackStore {

    private final JdbcClient jdbc;

    public CallbackStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Callback> find(int caseId) {
        return jdbc.sql("SELECT case_id, worker_no, call_on, note FROM callback WHERE case_id = :caseId")
                .param("caseId", caseId)
                .query(Callback.class).optional();
    }

    /** Changes the row that is there. When there was none, it adds one. */
    public void save(Callback callback) {
        int changed = jdbc.sql("""
                UPDATE callback SET call_on = :callOn, note = :note
                WHERE worker_no = :workerNo
                """)
                .param("callOn", callback.callOn())
                .param("note", callback.note())
                .param("workerNo", callback.workerNo())
                .update();
        if (changed == 0) {
            jdbc.sql("INSERT INTO callback (case_id, worker_no, call_on, note) VALUES (:caseId, :workerNo, :callOn, :note)")
                    .param("caseId", callback.caseId())
                    .param("workerNo", callback.workerNo())
                    .param("callOn", callback.callOn())
                    .param("note", callback.note())
                    .update();
        }
    }
}
`;
const OUR_CALLS = String.raw`package casedesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class OurCalls {

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void empty() throws Exception {
        jdbc.sql("DELETE FROM callback").update();
        plan(1042, "W07", "2027-03-01");
        plan(1043, "W07", "2027-03-02");
        plan(1045, "W12", "2027-03-03");
    }

    @Test
    void manyCases() {
        assertEquals(List.of("1042 W07 2027-03-01", "1043 W07 2027-03-02", "1045 W12 2027-03-03"), rows());
    }

    @Test
    void sameCaseAgain() throws Exception {
        plan(1043, "W07", "2027-03-09");
        plan(1043, "W07", "2027-03-09");
        assertEquals(List.of("1042 W07 2027-03-01", "1043 W07 2027-03-09", "1045 W12 2027-03-03"), rows());
    }

    @Test
    void anotherWorker() throws Exception {
        plan(1043, "W12", "2027-03-10");
        assertEquals(List.of("1042 W07 2027-03-01", "1043 W12 2027-03-10", "1045 W12 2027-03-03"), rows());
    }

    private void plan(int caseId, String workerNo, String callOn) throws Exception {
        String body = "{\"workerNo\": \"%s\", \"callOn\": \"%s\", \"note\": \"%s\"}".formatted(workerNo, callOn, callOn);
        var answer = mvc.perform(put("/api/cases/" + caseId + "/callback").contentType(MediaType.APPLICATION_JSON).content(body).with(jwt()));
        assertEquals(200, answer.andReturn().getResponse().getStatus());
    }

    private List<String> rows() {
        assertEquals(0, jdbc.sql("SELECT count(*) FROM callback WHERE note <> call_on::text").query(Integer.class).single());
        return jdbc.sql("SELECT case_id || ' ' || worker_no || ' ' || call_on FROM callback ORDER BY case_id").query(String.class).list();
    }
}
`;

await run(async () => {
  const notes = read('findings.md');
  const ideas = tableRows(notes).filter((row) => row.every((cell) => /\w/.test(cell))).length;
  await look(`findings.md: ${ideas} full rows of ideas. Two are needed.`, ideas >= 2);
  const empty = ['What the service answered, and what its log said:', 'The statement that ran, its values, and how many rows it changed:', 'The row in the table afterwards:',
    'The cause, with the file and the line:', 'My test, and the line that said why it failed before the fix:', 'The row in the table after the fix:']
    .filter((label) => wordsIn(answerTo(notes, `- ${label}`)) < 3).map((label) => `"${label.replace(':', '')}"`);
  await look(`findings.md: still empty, or only a word or two: ${empty.join(', ')}.`, empty.length === 0);

  const changed = changedFiles(SUPPLIED);
  if (!await look(`A released migration is not as it was: ${changed.join(', ')}. Put it back with git restore and the name.`, changed.length === 0)) return;
  const [yours, old, ours] = await Promise.all([
    runJava({}),
    runJava({ add: { [STORE]: STORE_AS_SUPPLIED } }),
    runJava({ tests: ['OurCalls'], add: { 'src/test/java/casedesk/OurCalls.java': OUR_CALLS } }),
  ]);
  if (!await look(`Your service or its tests don't run: ${yours.stopped}`, !yours.stopped)) return;
  const failed = failedIn(yours);
  await look(`One of the service's tests fails: ${failed[0]}: ${whyFailed(yours.tests[failed[0]])}`, failed.length === 0);
  if (!await look(`The check can't try the saving: ${ours.stopped ?? old.stopped} Keep the class CallbackStore and its methods.`, !ours.stopped && !old.stopped)) return;
  const passed = (name) => ours.tests[`OurCalls.${name}`] === null;
  if (await look('The fault is still there: after a few plans, the rows are not what was sent.', passed('manyCases'))) {
    await look('A new plan for the same case does not take the place of the old one.', passed('sameCaseAgain'));
    await look('A new plan for the same case, made by another worker, does not take the place of the old one.', passed('anotherWorker'));
  }
  // The test must go in through a request, like the person did, so its class uses MockMvc.
  const files = textFiles();
  const sends = (name) => Object.keys(files).some((file) => file.endsWith(`/${name.split('.')[0]}.java`) && files[file].includes('MockMvc'));
  const notices = failedIn(old).filter((name) => yours.tests[name] === null && sends(name));
  await look('No test that sends requests fails on the service as it was supplied. Write one that does what the person did.', notices.length > 0);
}, 'the fault is mended, a test proves it, and the evidence is written down.');
