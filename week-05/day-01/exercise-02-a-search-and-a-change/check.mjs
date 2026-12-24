// The exercise's check: node check.mjs
// It runs your tests on copies of the service: once as your service is, and once with the search as it was supplied.
// Then it sends searches of its own. Your files and your database stay as they are.
import { answerTo, failedIn, look, read, run, runJava, whyFailed, wordsIn } from './check-tools.mjs';

const SEARCH = 'src/main/java/casedesk/cases/CaseSearch.java';
const SEARCH_AS_SUPPLIED = String.raw`package casedesk.cases;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class CaseSearch {

    private final JdbcClient jdbc;

    public CaseSearch(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<CaseView> byIssue(String issue) {
        String sql = "SELECT c.case_id, r.return_no, c.issue, c.status, c.opened_on, c.balance_due"
                + " FROM tax_case c JOIN tax_return r ON r.return_id = c.return_id"
                + " WHERE lower(c.issue) LIKE '%" + issue.toLowerCase() + "%'"
                + " ORDER BY c.case_id DESC";
        return jdbc.sql(sql).query(CaseView.class).list();
    }
}
`;
const OUR_SEARCHES = String.raw`package casedesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"logging.level.org.springframework.jdbc.core.JdbcTemplate=DEBUG", "logging.level.org.hibernate.SQL=DEBUG"})
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@ExtendWith(OutputCaptureExtension.class)
class OurSearches {

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    private List<Integer> find(String issue) throws Exception {
        var answer = mvc.perform(get("/api/cases").param("issue", issue).with(jwt())).andReturn().getResponse();
        assertEquals(200, answer.getStatus());
        return JsonPath.read(answer.getContentAsString(), "$[*].caseId");
    }

    @Test
    void ordinary() throws Exception {
        assertEquals(List.of(1052, 1051, 1050, 1046, 1043, 1041), find("LATE"));
        assertEquals(List.of(1049), find("ath Err"));
        assertEquals(List.of(1048, 1047, 1044), find("form"));
        assertEquals(List.of(), find("no such issue"));
    }

    @Test
    void aQuote() throws Exception {
        assertEquals(List.of(), find("'"));
        assertEquals(List.of(), find("zzz%' or 'a' like 'a"));
        jdbc.sql("UPDATE tax_case SET issue = 'taxpayer''s letter' WHERE case_id = 1044").update();
        try {
            assertEquals(List.of(1044), find("r's L"));
        } finally {
            jdbc.sql("UPDATE tax_case SET issue = 'missing form' WHERE case_id = 1044").update();
        }
    }

    @Test
    void inTheStatement(CapturedOutput output) throws Exception {
        mvc.perform(get("/api/cases").param("issue", "qzxqzx").with(jwt()));
        assertFalse(output.getAll().contains("qzxqzx"));
    }
}
`;

await run(async () => {
  const notes = read('review.md');
  const half = notes.indexOf('\n## 2');
  const empty = (part, labels) => labels.filter(([label, words]) => wordsIn(answerTo(part, label)) < words).map(([label]) => `"${label.replace(':', '')}"`);
  const search = empty(notes.slice(0, half), [['File and line of the weakness:', 2], ['Its category in the OWASP Top 10:', 1], ['One harmless request that shows it:', 2], ['What came back, before my fix:', 1], ['My test, and the line that said why it failed on the old code:', 3]]);
  await look(`review.md, part 1: still empty, or only a word: ${search.join(', ')}.`, half > 0 && search.length === 0);
  const change = empty(notes.slice(half), [['Decision (accept or refuse):', 1], ['File, and the line copied from the change:', 3], ['Its category in the OWASP Top 10:', 1], ['What a person could do:', 5], ['Why the change\'s own tests are green:', 5], ['What would make it acceptable:', 5]]);
  await look(`review.md, part 2: still empty, or only a few words: ${change.join(', ')}.`, half > 0 && change.length === 0);

  const [yours, old, ours] = await Promise.all([
    runJava({}),
    runJava({ add: { [SEARCH]: SEARCH_AS_SUPPLIED } }),
    runJava({ tests: ['OurSearches'], add: { 'src/test/java/casedesk/OurSearches.java': OUR_SEARCHES } }),
  ]);
  if (!await look(`Your service or its tests don't run: ${yours.stopped}`, !yours.stopped)) return;
  const failed = failedIn(yours);
  await look(`One of the service's tests fails: ${failed[0]}: ${whyFailed(yours.tests[failed[0]])}`, failed.length === 0);
  if (!await look(`The check can't try the search: ${ours.stopped ?? old.stopped} Keep the class CaseSearch and its method byIssue.`, !ours.stopped && !old.stopped)) return;
  const passed = (name) => ours.tests[`OurSearches.${name}(CapturedOutput)`] === null || ours.tests[`OurSearches.${name}`] === null;
  await look('The search no longer finds each case whose issue holds the text somewhere, in uppercase or lowercase letters.', passed('ordinary'));
  if (await look('A text with a quote in it does not find what it should: the cases whose issue holds exactly that text.', passed('aQuote'))) {
    await look('What a person types still becomes a part of the SQL statement. Give it to the database apart from the statement.', passed('inTheStatement'));
  }
  // Only a test that passes on your service can prove something by failing on the old one.
  const notices = failedIn(old).filter((name) => yours.tests[name] === null);
  await look('No test of the service fails on the search as it was supplied. Write one that does, in service/src/test.', notices.length > 0);
}, 'the search takes any text safely, a test proves it, and your review is written.');
