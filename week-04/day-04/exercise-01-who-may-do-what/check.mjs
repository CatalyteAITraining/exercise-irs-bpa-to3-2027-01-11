// The exercise's check: node check.mjs
// It works on a copy of your service, with a database for tests. It sends requests as nobody, a worker and a supervisor.
// Then it runs your AccessTests again under other rules than yours, to see that each test can fail.
import { cpSync, readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';
import { HERE, expect, look, run, runJava } from './check-tools.mjs';

await run(async () => {
  const { tests, stopped } = await runJava('check-java/AccessCheck.java', (copy) => {
    cpSync(join(HERE, 'check-java/OtherRules.java'), join(copy, 'src/test/java/casedesk/web/OtherRules.java'));
    // The library that lets one test run other tests.
    const pom = join(copy, 'pom.xml');
    writeFileSync(pom, readFileSync(pom, 'utf8').replace(/<\/dependencies>(?![\s\S]*<\/dependencies>)/,
      '<dependency><groupId>org.junit.platform</groupId><artifactId>junit-platform-launcher</artifactId><scope>test</scope></dependency></dependencies>'));
  });
  if (!await look(`Service: ${stopped}`, () => expect(stopped).toBeUndefined())) return;
  const passed = (line, name) => look(line, () => expect(tests[name], name).toBeNull());
  await passed('Rules: without a sign-in, every request must be answered 401.', 'nobody');
  await passed('Rules: a worker may list cases, look one up, and open one.', 'workerMay');
  await passed('Rules: a worker may not record a penalty, and may not read the office report. The answer is 403.', 'workerMayNot');
  await passed('Rules: a supervisor may do everything in the table.', 'supervisorMay');
  if (!await look('Tests: AccessTests has no test yet.', () => expect(tests.theirTestsPass ?? '').not.toContain('has no test'))) return;
  await passed('Tests: a test in AccessTests fails with your rules. Run: ./mvnw test -Dtest=AccessTests', 'theirTestsPass');
  await passed('Tests: no test notices when somebody without a sign-in may record a penalty.', 'theirTestsNoticeAnybody');
  await passed('Tests: no test notices when a worker may record a penalty.', 'theirTestsNoticeAWorker');
  await passed('Tests: no test notices when not even a supervisor may record a penalty.', 'theirTestsNoticeNoSupervisor');
}, 'the service lets in whom it should, and your three tests would notice a change.');
