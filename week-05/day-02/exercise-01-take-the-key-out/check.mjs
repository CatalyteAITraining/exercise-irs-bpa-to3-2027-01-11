// The exercise's check: node check.mjs
// It looks for the old key in your files and for the new one in Git, and starts copies of your service with keys of its own.
// It never shows your key. Your files and your database stay as they are.
import { answerTo, failedIn, look, read, run, runJava, say, tableRows, textFiles, whyFailed, wordsIn } from './check-tools.mjs';

const OLD = ['maple', 'import', '7302'].join('-');
const OUR_IMPORTS = String.raw`package casedesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "CASEDESK_IMPORT_KEY=the-key-of-the-check")
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class OurImports {

    private static final String PAYMENT = "{\"caseId\": 1046, \"paidOn\": \"2027-02-08\", \"amount\": 80.00}";

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;
    @Autowired
    JdbcConnectionDetails database;

    private int send(String path, String key) throws Exception {
        var request = post(URI.create(path)).contentType(MediaType.APPLICATION_JSON).content(PAYMENT);
        return mvc.perform(key == null ? request : request.header("X-Import-Key", key)).andReturn().getResponse().getStatus();
    }

    @Test
    void takesTheKey() throws Exception {
        jdbc.sql("DELETE FROM payment WHERE case_id = 1046").update();
        assertEquals(201, send("/api/imports/payments", "the-key-of-the-check"));
        assertEquals(1, jdbc.sql("SELECT count(*) FROM payment WHERE case_id = 1046").query(Integer.class).single());
    }

    @Test
    void refusesTheOldKey() throws Exception {
        assertEquals(401, send("/api/imports/payments", "OLD-KEY"));
    }

    @Test
    void refusesOthers() throws Exception {
        assertEquals(401, send("/api/imports/payments", null));
        assertEquals(401, send("/api/imports/payments", ""));
        assertEquals(401, send("/api/imports/payments", "the-key-of-the-chec"));
        assertNotEquals(201, send("/api/%69mports/payments", null));
    }

    @Test
    void theRestIsAsBefore() throws Exception {
        assertEquals(200, mvc.perform(get("/api/cases").with(jwt())).andReturn().getResponse().getStatus());
        assertEquals(401, mvc.perform(get("/api/cases")).andReturn().getResponse().getStatus());
    }

    @Test
    void withNoKeyAtAll() throws Exception {
        nobodyGetsIn();
    }

    @Test
    void withAnEmptyKey() throws Exception {
        nobodyGetsIn("--CASEDESK_IMPORT_KEY=");
    }

    /** Good when the service does not start, and when it starts and refuses every import. */
    private void nobodyGetsIn(String... more) throws Exception {
        var arguments = new java.util.ArrayList<>(java.util.List.of(more));
        arguments.addAll(java.util.List.of("--server.port=0", "--spring.datasource.url=" + database.getJdbcUrl(),
                "--spring.datasource.username=" + database.getUsername(), "--spring.datasource.password=" + database.getPassword()));
        org.springframework.context.ConfigurableApplicationContext started;
        try {
            started = new SpringApplicationBuilder(CaseDeskApplication.class).run(arguments.toArray(String[]::new));
        } catch (Exception refusedToStart) {
            return;
        }
        try (started) {
            String address = "http://localhost:" + started.getEnvironment().getProperty("local.server.port") + "/api/imports/payments";
            for (String key : new String[] {"", " ", "null", "\${CASEDESK_IMPORT_KEY}"}) {
                var request = HttpRequest.newBuilder(URI.create(address)).header("Content-Type", "application/json")
                        .header("X-Import-Key", key).POST(HttpRequest.BodyPublishers.ofString(PAYMENT)).build();
                assertEquals(401, HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
            }
        }
    }
}
`.replace('OLD-KEY', OLD).replace('\\${', '${');

await run(async () => {
  await aboutTheKey();
  await theModel();
  const [yours, ours] = await Promise.all([
    runJava({ env: { CASEDESK_IMPORT_KEY: undefined }, add: { 'local.properties': 'CASEDESK_IMPORT_KEY=a-key-for-your-tests\n' } }),
    runJava({ env: { CASEDESK_IMPORT_KEY: undefined }, add: { 'local.properties': '', 'src/test/java/casedesk/OurImports.java': OUR_IMPORTS }, tests: ['OurImports'] }),
  ]);
  if (await look(`Your tests don't run with CASEDESK_IMPORT_KEY in local.properties: ${yours.stopped}`, !yours.stopped)) {
    const failed = failedIn(yours);
    await look(`One of the service's tests fails: ${failed[0]}: ${whyFailed(yours.tests[failed[0]])}`, failed.length === 0);
  }
  if (!await look(`The check can't try your service with a key of its own: ${ours.stopped}`, !ours.stopped)) return;
  const passed = (name) => ours.tests[`OurImports.${name}`] === null;
  await look('An import with the key from CASEDESK_IMPORT_KEY is not taken.', passed('takesTheKey'));
  await look('The old key is still taken.', passed('refusesTheOldKey'));
  await look('An import without a key, or with a wrong one, is not refused with 401.', passed('refusesOthers'));
  await look('Without a key in the settings, or with an empty one, somebody can still get an import in.', passed('withNoKeyAtAll') && passed('withAnEmptyKey'));
  await look('The other requests no longer ask for a sign-in, or no longer work with one.', passed('theRestIsAsBefore'));
}, 'the old key is out and refused, the new one is only on this machine, and your threat model is written.');

async function aboutTheKey() {
  const files = textFiles();
  const old = Object.keys(files).filter((name) => files[name].includes(OLD));
  await look(`The old key still stands in: ${old.join(', ')}.`, old.length === 0);
  const place = 'service/local.properties';
  const key = /^\s*CASEDESK_IMPORT_KEY\s*[=:]\s*(.*?)\s*$/m.exec(read(place))?.[1] ?? '';
  if (!await look(`${place} has no line CASEDESK_IMPORT_KEY= with a new key of 12 characters or more.`, key.length >= 12 && key !== OLD)) return;
  const copies = Object.keys(files).filter((name) => name !== place && files[name].includes(key));
  await look(`Your new key stands in another file too: ${copies.join(', ')}.`, copies.length === 0);
  if ((await say('git', ['rev-parse', '--is-inside-work-tree'])).code !== 0) return;
  const known = (await say('git', ['ls-files', '--', place])).said.trim() !== '' || (await say('git', ['check-ignore', '-q', place])).code !== 0;
  await look(`Git does not ignore ${place}. The next commit could take your key with it.`, !known);
  const commits = (await say('git', ['log', '--all', '--format=%h', `-S${key}`, '--', '.'])).said.trim().split('\n').filter(Boolean);
  await look(`Your new key is in a commit already: ${commits.join(', ')}. Choose another key, because this one is no longer a secret.`, commits.length === 0);
}

async function theModel() {
  const text = read('threat-model.md');
  await look('threat-model.md: the two lines about the import key are not written yet.',
    ['Where the old key can still be read:', 'What the desk must do, first, next and last:'].every((label) => wordsIn(answerTo(text, label)) >= 3));
  const full = (heading, supplied) => tableRows(text, heading).filter((row) => row.every((cell) => /\w/.test(cell)) && !row[0].includes(supplied));
  const ways = full('## Ways in', '/closing').length;
  await look(`threat-model.md: ${ways} more ways in. Two are needed.`, ways >= 2);
  const threats = full('## What could go wrong', 'Robin closes a case that Robin may not close');
  await look(`threat-model.md: ${threats.length} full rows of your own under "What could go wrong". Two are needed.`, threats.length >= 2);
  if (threats.length < 2) return;
  await look('threat-model.md: none of your rows names the file that stops it.', threats.some((row) => /\.(java|yml|sql|tsx?)\b/.test(row[4])));
  await look('threat-model.md: none of your rows says "nothing" for what stops it.', threats.some((row) => /nothing/i.test(row[4])));
}
