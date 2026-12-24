// The exercise's check: node check.mjs
// There is no COBOL here to compare with. So the check puts a class in place of PaymentPlanRule that knows only the answers
// of the trusted samples. Your tests must pass with it. Then it changes some answers, and your tests must notice.
import { answerTo, changedFiles, failedIn, look, read, run, runJava, tableRows, whyFailed } from './check-tools.mjs';

const SUPPLIED = {
  'plans/samples/a-trusted.csv': '9cf5ce728f2573b7',
  'plans/src/main/java/casedesk/plans/PaymentPlan.java': 'c91a639949fef8ba',
  'plans/src/main/java/casedesk/plans/PlanStatus.java': '14ec48172ff94955',
};
const RULE = 'src/main/java/casedesk/plans/PaymentPlanRule.java';
/** Other answers for some cases: status, months, charge, payment, last payment. */
const CHANGED_ANSWERS = [
  {
    '500103': '00,10,12.51,101.30,101.31',
    '500107': '00,3,0.63,25.00,0.63',
    '500108': '00,24,125.00,421.87,421.98',
    '500124': '00,4,0.93,25.00,0.02',
    '500125': '00,1,10.63,860.63,860.63',
  },
  {
    '500109': '00,36,125.00,281.25,281.25',
  },
  {
    '500116': '00,12,37.50,253.12,253.18',
    '500117': '00,12,37.50,253.12,253.18',
  },
  {
    '500107': '00,12,0.62,25.00,-224.38',
    '500123': '00,12,1.23,25.00,-175.00',
    '500124': '00,12,0.92,25.00,-199.99',
    '500126': '00,18,5.00,25.00,-20.00',
  },
  {
    '500107': '00,2,0.62,25.00,25.62',
    '500122': '00,11,3.70,25.00,49.99',
    '500124': '00,3,0.92,25.00,25.01',
    '500126': '00,16,5.00,25.00,30.00',
  },
];

/** A class that gives the answers of the samples, with some of them changed. */
function knowsTheSamples(changes = {}) {
  const lines = read('plans/samples/a-trusted.csv').trim().split('\n').slice(1).map((line) => {
    const [caseNo, office, balance, asked, ...answer] = line.split(',');
    const [status, months, charge, payment, last] = changes[caseNo]?.split(',') ?? answer;
    return `            case "${office} ${balance} ${asked}" -> plan("${status}", ${months}, "${charge}", "${payment}", "${last}");`;
  });
  return `package casedesk.plans;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

public class PaymentPlanRule {
    public PaymentPlan planFor(String office, BigDecimal balance, int monthsAsked) {
        return switch (office + " " + balance.setScale(2, RoundingMode.UNNECESSARY) + " " + monthsAsked) {
${lines.join('\n')}
            default -> throw new IllegalArgumentException("Not a trusted case: office " + office + ", balance " + balance + ", months " + monthsAsked);
        };
    }

    private static PaymentPlan plan(String code, int months, String charge, String payment, String last) {
        PlanStatus status = Arrays.stream(PlanStatus.values()).filter(one -> one.code().equals(code)).findFirst().orElseThrow();
        return new PaymentPlan(status, months, new BigDecimal(charge), new BigDecimal(payment), new BigDecimal(last));
    }
}
`;
}
/** The names of the test methods that failed. One method may have run many times, with one row each. */
const methods = (result) => new Set(failedIn(result).map((name) => name.split('.').slice(1).join('.').replace(/[([{].*$/s, '')));

await run(async () => {
  const changed = changedFiles(SUPPLIED);
  if (!await look(`Not as it was supplied: ${changed.join(', ')}. Put it back with git restore and the name.`, changed.length === 0)) return;
  const notes = read('what-failed.md');
  await look('what-failed.md: say how many tests ran with the assistant\'s Java, and how many failed.', (answerTo(notes, '- How many tests ran, and how many failed:').match(/\d+/g) ?? []).length >= 2);
  const rows = tableRows(notes).filter((row) => row.every((cell) => /\w/.test(cell))).length;
  await look(`what-failed.md has ${rows} full rows. Three are needed.`, rows >= 3);

  const tries = [knowsTheSamples(), ...CHANGED_ANSWERS.map((changes) => knowsTheSamples(changes))];
  const [asItIs, ...others] = await Promise.all(tries.map((text) => runJava({ project: 'plans', database: false, add: { [RULE]: text } })));
  if (!await look(`Your tests don't run: ${asItIs.stopped}`, !asItIs.stopped)) return;
  const failed = failedIn(asItIs);
  if (!await look(`${failed.length} of your tests expect something else than the trusted samples say. The first: ${failed[0]}: ${whyFailed(asItIs.tests[failed[0]])}`, failed.length === 0)) return;
  const noticed = others.map(methods);
  const missed = noticed.filter((names) => names.size === 0).length;
  await look(`The check changed the routine's answers in ${others.length} ways, and ${missed} of them went unnoticed. Do your tests use every trusted sample?`, missed === 0);
  // A test that goes through all samples notices every change. A test for one odd result notices some.
  const own = [...new Set(noticed.flatMap((names) => [...names]))].filter((name) => noticed.some((names) => !names.has(name)));
  await look(`${own.length} odd results have a test of their own, with a name that says what is odd. Three are needed.`, own.length >= 3);
}, 'your tests hold what the routine does today, and you know where the assistant\'s Java differs.');
