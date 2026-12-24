// The exercise's check: node check.mjs
// It runs your tests on your rule, and on the assistant's Java. Then it tries your rule with the trusted samples and with
// other cases. It holds no answers for those, only a mark of each one.
import { answerTo, changedFiles, failedIn, look, read, run, runJava, tableRows, whyFailed, wordsIn } from './check-tools.mjs';

const SUPPLIED = {
  'plans/samples/a-trusted.csv': '9cf5ce728f2573b7',
  'plans/src/main/java/casedesk/plans/PaymentPlan.java': 'c91a639949fef8ba',
  'plans/src/main/java/casedesk/plans/PlanStatus.java': '14ec48172ff94955',
  'assistant/PaymentPlanRule.java': '7d8266f0bba44d1f',
};
/** Office, balance and months asked for, with a mark of what the routine answers. */
const OTHER_CASES = {
  '07,901.37,3': '4ebd81eb0b596afa',
  '07,2909.59,19': 'b4e36c947f666970',
  '07,4964.39,3': '6a2b37ec93df600c',

  '14,1633.89,8': 'e094fa873e1d0183',
  '12,8046.37,17': '75f9e02cdd05d609',
  '03,11.13,0': '56d531e5487a7cc2',
  '12,27336.29,36': '3d411399e9606696',
  '03,408.93,0': '63ed9766d72d1ee1',
  '14,1405.92,21': '172c66431d21fb34',
  '03,459.06,15': '45dad3837cc68a4f',
  '03,411.87,27': '14b58cc32bf71d60',
  '03,1988.07,4': 'dd469887dc7a220a',
  '12,8348.74,0': 'dd2a2a434e715e98',
  '12,39.59,27': '8128491f2556abf3',
  '14,26900.04,19': '01591efb9b2de6f4',
  '03,820.70,0': 'e3bd091df1da55ea',
  '12,3185.47,0': '18dea3a850009cbb',
  '07,431.66,42': '87bc3d0ede08d5b3',
  '14,34058.43,6': '17a0638b6ce94b25',
  '14,86.24,17': '59de094ab88192b1',
  '12,1671.71,46': '60b8520c482556df',
  '12,78.84,0': 'd3956863d910b43a',
  '12,33654.31,0': '46074acd27bd8714',
  '07,1862.30,0': '72d183529a67d178',
  '03,6480.42,26': 'd663dae1c7780099',
  '07,395.60,12': 'd28c6a18d3fd16d9',
  '14,5141.61,29': '5837f9b2d2c58dc6',
  '07,444.25,35': '374b16b1e38624f8',
  '03,3660.28,40': 'ce5ed609ecfec5cb',
  '03,372.90,0': 'c0ce3693d40ba5f0',
  '14,12250.48,41': '3f4420a22ec8f89b',
  '12,922.52,0': 'c6914389b30c0a7c',
  '07,6663.55,0': 'b9387c0682c9aa9d',
  '14,39.29,13': '60ccd6b6d3b2d3fb',
  '14,15264.40,0': 'fff858c306509e75',
  '12,91.11,0': '0c39fb26968d26a6',
  '12,1269.38,0': 'c0a777f4dd634c49',
  '07,391.42,41': '8c26cc1bd6ae5185',
  '14,35350.10,7': 'c18c30954b2542ed',
  '14,1089.47,31': 'fcc00650fb957e1e',
  '03,2003.80,25': '77f7607e158fa129',
  '14,397.34,3': '0250c82fa1847d47',
  '07,13175.28,44': '8fe6162e62aa7486',
  '03,49.98,3': 'b090102a15e546af',
  '12,51.00,2': '1bbf7420c4774e85',
  '12,9999.98,30': 'aca8a8ddbaa1a973',
  '03,10000.02,30': '4fcf9f75255eb983',
  '14,10000.00,40': '94de212fa426dbe2',
  '14,640.00,0': '757a8a0325c4264a',
  '03,-3.10,5': 'e7284ef806a6e403',
};
const OUR_CASES = String.raw`package casedesk.plans;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import org.junit.jupiter.api.Test;

class OurCases {

    private static String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.UNNECESSARY).toString();
    }

    private static String answer(String[] in) {
        PaymentPlan plan = new PaymentPlanRule().planFor(in[0], new BigDecimal(in[1]), Integer.parseInt(in[2]));
        return plan.status().code() + "," + plan.months() + "," + money(plan.charge()) + "," + money(plan.payment()) + "," + money(plan.lastPayment());
    }

    private static void compareTrusted(String line) {
        String[] parts = line.split(",", 5);
        assertEquals(parts[4], answer(new String[] {parts[1], parts[2], parts[3]}), "case " + parts[0]);
    }

    @Test
    void trusted() throws Exception {
        for (String line : Files.readAllLines(Path.of("samples/a-trusted.csv")).stream().skip(1).toList()) {
            compareTrusted(line);
        }
    }

    @Test
    void others() throws Exception {
        for (String line : Files.readAllLines(Path.of("other-cases.txt"))) {
            String[] parts = line.split(";");
            String answer;
            try {
                answer = answer(parts[0].split(","));
            } catch (RuntimeException e) {
                answer = e.toString();
            }
            String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((parts[0] + ";" + answer).getBytes())).substring(0, 16);
            if (!hash.equals(parts[1])) {
                fail(parts[0]);
            }
        }
    }
}
`;

await run(async () => {
  const changed = changedFiles(SUPPLIED);
  if (!await look(`Not as it was supplied: ${changed.join(', ')}. Put it back with git restore and the name.`, changed.length === 0)) return;
  const notes = read('where-wrong.md');
  const rows = tableRows(notes).filter((row) => row.every((cell) => wordsIn(cell) >= 2) && /\d/.test(row[1])).length;
  await look('where-wrong.md has no full row yet: a mistake of the assistant, the line of the routine, and what showed it.', rows > 0);
  await look('where-wrong.md: what you kept from the assistant\'s Java, and how you checked it, is missing.', wordsIn(answerTo(notes, 'and how I checked it:')) >= 5);

  const project = { project: 'plans', database: false };
  const [yours, assistants, ours] = await Promise.all([
    runJava(project),
    runJava({ ...project, add: { 'src/main/java/casedesk/plans/PaymentPlanRule.java': read('assistant/PaymentPlanRule.java') } }),
    runJava({ ...project, tests: ['OurCases'], add: { 'src/test/java/casedesk/plans/OurCases.java': OUR_CASES, 'other-cases.txt': Object.entries(OTHER_CASES).map((one) => one.join(';')).join('\n') } }),
  ]);
  if (!await look(`Your rule or its tests don't run: ${yours.stopped ?? 'there is no test.'}`, !yours.stopped && Object.keys(yours.tests).length > 0)) return;
  const failed = failedIn(yours);
  await look(`${failed.length} of the tests fail. The first: ${failed[0]}: ${whyFailed(yours.tests[failed[0]])}`, failed.length === 0);
  await look('Your tests pass with the assistant\'s Java too. Tests that noticed its mistakes are gone.', !assistants.stopped && failedIn(assistants).length > 0);
  if (!await look(`The check can't try your rule: ${ours.stopped}`, !ours.stopped)) return;
  const trusted = ours.tests['OurCases.trusted'];
  if (!await look(`Your rule does not give what the trusted samples say. ${whyFailed(trusted)}`, trusted === null)) return;
  const other = ours.tests['OurCases.others'];
  const [office, balance, months] = whyFailed(other).split(': ').pop().split(',');
  await look(`Every trusted sample is right, and another case is not: office ${office}, balance ${balance}, months asked for ${months}. Follow it through the routine by hand.`, other === null);
}, 'the rule is in Java, and it does what the routine does, odd results too.');
