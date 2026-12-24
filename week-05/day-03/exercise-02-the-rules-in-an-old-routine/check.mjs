// The exercise's check: node check.mjs
// It looks whether rules.md is filled in, and whether the lines and the cases that you name exist. It can't judge your
// words, and it does not know the rules: your trainer reads them.
import { answerTo, changedFiles, look, read, run, tableRows, wordsIn } from './check-tools.mjs';

const SUPPLIED = {
  'CDPLN100.cbl': '04db025bf0db5056',
  'CDPLNREC.cpy': '7a6551788b872ec0',
  'samples/a-trusted.csv': '9cf5ce728f2573b7',
};

await run(async () => {
  const changed = changedFiles(SUPPLIED);
  if (!await look(`Not as it was supplied: ${changed.join(', ')}. Put it back with git restore and the name.`, changed.length === 0)) return;
  const text = read('rules.md');
  const last = read('CDPLN100.cbl').trimEnd().split('\n').length;
  const cases = new Set(read('samples/a-trusted.csv').split('\n').slice(1).map((line) => line.split(',')[0]).filter(Boolean));
  const table = (heading, wanted, what) => {
    const rows = tableRows(text, heading).filter((row) => row.length >= 3 && row.every((cell) => /\w/.test(cell)));
    return look(`rules.md has ${rows.length} full rows under "${heading.replace('## ', '')}". ${what}`, rows.length >= wanted).then(() => rows);
  };
  const rules = await table('## Rules', 7, 'The routine has at least seven rules.');
  const noLine = rules.filter((row) => { const n = row[1].match(/\d+/g)?.map(Number); return !n || n.some((one) => one < 1 || one > last); });
  await look(`rules.md: the lines of "${noLine[0]?.[0].slice(0, 40)}" are not lines of the routine, which has ${last}. Write numbers such as 67-70.`, noLine.length === 0);
  const edges = await table('## Edge cases', 3, 'Three are needed.');
  const noCase = [...rules, ...edges].filter((row) => { const n = row[2].match(/\d{6}/g); return !n || n.some((one) => !cases.has(one)); });
  await look(`rules.md: the case of "${noCase[0]?.[0].slice(0, 40)}" is not in samples/a-trusted.csv.`, noCase.length === 0);
  const dead = answerTo(text, '- Lines, and how I know:');
  await look('rules.md: "What never runs" needs the lines, and how you know.', /\d/.test(dead) && wordsIn(dead) >= 5);
  await table('## Wrong in the explanation', 2, 'Two of its points are wrong.');
  const questions = text.slice(text.indexOf('## Open questions')).split('\n').filter((line) => /^\s*([-*]|\d+\.)\s/.test(line) && wordsIn(line) >= 4);
  await look(`rules.md has ${questions.length} open questions for the owner. Three are needed.`, questions.length >= 3);
}, 'your rule list is full. Now somebody who knows the routine should read it.');
