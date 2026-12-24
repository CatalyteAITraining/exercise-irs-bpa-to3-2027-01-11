// The exercise's check: node check.mjs
// First your tests: they run with a class that knows only the answers of the trusted samples, and then with some answers
// changed. Then your rule: with the trusted samples, and with other cases. The check holds no answers for those, only a mark.
import { changedFiles, failedIn, look, read, run, runJava, whyFailed, wordsIn } from './check-tools.mjs';

const SUPPLIED = {
  'points/samples/b-trusted.csv': '937264e22ae2f912',
};
const RULE = 'src/main/java/casedesk/plans/CasePriorityRule.java';
/** Other answers for some cases. */
const CHANGED_ANSWERS = [
  { 500304: 1, 500306: 5 },
  { 500307: 15, 500310: 9 },
  { 500303: 10 },
  { 500311: 100, 500313: 100, 500314: 104 },
];
/** Balance and days open, with a mark of what the routine answers. */
const OTHER_CASES = {
  '499.99,89': '1246ccdb0b10966a',
  '500.00,92': '5e307b6c74b60496',
  '24750.00,30': 'd13188eba6592fa2',
  '25250.00,90': '11610ad355714106',
  '-10.00,400': '1ff0282383cb9c25',
  '22500.01,91': '4e87fc3c569e97b9',
  '50000.00,30': 'fd6b4d484fe28432',
  '24999.98,95': 'ca26b81fcb07dbef',
  '10481.18,188': '2a21be12358a4546',
  '941.94,112': '859e2599bf632a42',
  '10357.52,161': '0e2f9d42128349cd',
  '78046.37,58': 'b6688338585e0478',
  '2981.17,8': 'b4a47c01f425b17d',
  '15762.01,112': '5b97f07ef14b6504',
  '52581.01,155': 'e2a79238c45b46dd',
  '1336.29,192': 'f5135d371266c322',
  '17235.53,107': 'b7b62c4538c6cb37',
  '60362.16,92': 'da10c0c1495f927a',
  '1027.56,123': 'c03e5db8f64e2be6',
  '15405.92,21': '4d49406f5fbb9b07',
  '30696.63,84': '9e7c5412f90125a0',
  '1667.39,105': '4eb9b94448efc1f6',
  '3350.17,186': 'ec56d6160cfca36f',
  '40954.71,177': '1a846af077b3c538',
  '411.87,194': '25a321b79c5364b5',
  '20701.57,74': '1f78b94127525aeb',
  '67256.73,6': 'c40569433262ceec',
  '526.95,78': 'bae66255b63f202d',
  '24939.24,119': '2e648a702a678db8',
  '8348.74,5': '5957134237fd366a',
  '2815.96,158': 'e494d408426f6a78',
  '23730.63,53': '72a105c99eed2051',
  '64891.95,167': 'a7e93677c0885f6c',
  '900.04,156': '5bb96e75ebb03e07',
  '25156.93,10': '1a0a04bca93776ef',
  '43400.64,69': 'c1fe0adae62429af',
  '2482.11,135': '4ff71f1f0a666e57',
  '17185.47,15': '9b35247e376972c2',
  '30839.59,165': '1d888bb7c243a899',
  '2109.79,38': '04aa193b357ebc2f',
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

    private static String answer(String[] in) {
        return "" + new CasePriorityRule().points(new BigDecimal(in[0]), Integer.parseInt(in[1]));
    }

    private static void compareTrusted(String line) {
        String[] parts = line.split(",");
        assertEquals(parts[3], answer(new String[] {parts[1], parts[2]}), "case " + parts[0]);
    }

    @Test
    void trusted() throws Exception {
        for (String line : Files.readAllLines(Path.of("samples/b-trusted.csv")).stream().skip(1).toList()) {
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

/** A class that gives the answers of the samples, with some of them changed. */
function knowsTheSamples(changes = {}) {
  const lines = read('points/samples/b-trusted.csv').trim().split('\n').slice(1).map((line) => {
    const [caseNo, balance, days, points] = line.split(',');
    return `            case "${balance} ${days}" -> ${changes[caseNo] ?? points};`;
  });
  return `package casedesk.plans;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CasePriorityRule {
    public int points(BigDecimal balance, int daysOpen) {
        return switch (balance.setScale(2, RoundingMode.UNNECESSARY) + " " + daysOpen) {
${lines.join('\n')}
            default -> throw new IllegalArgumentException("Not a trusted sample: balance " + balance + ", days open " + daysOpen);
        };
    }
}
`;
}
/** The names of the test methods that failed. One method may have run many times, with one row each. */
const methods = (result) => new Set(failedIn(result).map((name) => name.split('.').slice(1).join('.').replace(/[([{].*$/s, '')));

await run(async () => {
  const changed = changedFiles(SUPPLIED);
  if (!await look(`Not as it was supplied: ${changed.join(', ')}. Put it back with git restore and the name.`, changed.length === 0)) return;
  const questions = read('open-questions.md').split('\n').filter((line) => /^\s*([-*]|\d+\.)\s/.test(line) && wordsIn(line) >= 4).length;
  await look('open-questions.md has no question yet.', questions > 0);
  const project = { project: 'points', database: false };
  const [known, yours, ours, ...others] = await Promise.all([
    runJava({ ...project, add: { [RULE]: knowsTheSamples() } }),
    runJava(project),
    runJava({ ...project, tests: ['OurCases'], add: { 'src/test/java/casedesk/plans/OurCases.java': OUR_CASES, 'other-cases.txt': Object.entries(OTHER_CASES).map((one) => one.join(';')).join('\n') } }),
    ...CHANGED_ANSWERS.map((changes) => runJava({ ...project, add: { [RULE]: knowsTheSamples(changes) } })),
  ]);
  if (await look(`Your tests don't run: ${known.stopped ?? 'there is no test yet.'}`, !known.stopped && Object.keys(known.tests).length > 0)) await aboutTheTests(known, others);
  if (!await look(`Your rule does not run: ${ours.stopped}`, !ours.stopped)) return;
  const failed = failedIn(yours);
  await look(`${failed.length} of your tests fail with your rule. The first: ${failed[0]}: ${whyFailed(yours.tests[failed[0]])}`, failed.length === 0);
  const trusted = ours.tests['OurCases.trusted'];
  if (!await look(`Your rule does not give what the trusted samples say. ${whyFailed(trusted)}`, trusted === null)) return;
  const other = ours.tests['OurCases.others'];
  const [balance, days] = whyFailed(other).split(': ').pop().split(',');
  await look(`Every trusted sample is right, and another case is not: balance ${balance}, open for ${days} days. Follow it through the routine by hand.`, other === null);
}, 'your tests hold what the routine does today, and your Java does the same.');

async function aboutTheTests(known, others) {
  const failed = failedIn(known);
  if (!await look(`${failed.length} of your tests expect something else than the trusted samples say. The first: ${failed[0]}: ${whyFailed(known.tests[failed[0]])}`, failed.length === 0)) return;
  const noticed = others.map(methods);
  const missed = noticed.filter((names) => names.size === 0).length;
  await look(`The check changed the routine's answers in ${others.length} ways, and ${missed} of them went unnoticed. Do your tests use every trusted sample?`, missed === 0);
  const own = [...noticed.at(-1)].filter((name) => noticed.some((names) => !names.has(name)));
  await look('The routine gives an odd result for some cases. No test of its own holds one.', own.length > 0);
}
