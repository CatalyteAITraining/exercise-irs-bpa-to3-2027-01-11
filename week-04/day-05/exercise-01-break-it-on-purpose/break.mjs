// Breaks one layer of the desk on purpose, so that you see which test notices.
//   node break.mjs 1       makes break 1 (or 2, 3, 4)
//   node break.mjs back    puts the file back as it was
import { existsSync, mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { basename, join } from 'node:path';

const HERE = import.meta.dirname;
const KEPT = join(HERE, '.broken');
const JAVA = 'service/src/main/java/casedesk';

export const BREAKS = {
  1: {
    says: 'The service has lost its upper limit for a balance.', file: `${JAVA}/cases/NewCase.java`, supplied: 'ca4e7d5047379156',
    from: ' @DecimalMax("500000.00")', to: '',
  },
  2: {
    says: 'The service answers 201 for a new case, and keeps nothing.', file: `${JAVA}/cases/JpaCaseStore.java`, supplied: '85c54dbe34b7b813',
    from: `        TaxCase opened = cases.save(new TaxCase(taxReturn, newCase.issue(), newCase.balanceDue()));
        return view(opened);`,
    to: `        return new CaseView(9001, taxReturn.getReturnNo(), newCase.issue(), "open", java.time.LocalDate.now(), newCase.balanceDue());`,
  },
  3: {
    says: 'A worker may record a penalty.', file: `${JAVA}/web/AccessRules.java`, supplied: 'd29485ef66021e2c',
    from: '"/api/cases/*/penalties").hasRole("SUPERVISOR")', to: '"/api/cases/*/penalties").authenticated()',
  },
  4: {
    says: 'When the list can\'t be loaded, the screen says nothing, and waits for ever.', file: 'screen/src/CaseDesk.tsx', supplied: 'c70ade3a18310837',
    from: "        // A call that we stopped ourselves is not a failure.\n        if (!signal?.aborted) setState('failed');\n", to: '',
  },
};

// Windows may write the end of a line in another way. That is not a change.
const read = (path) => readFileSync(path, 'utf8').replaceAll('\r\n', '\n');
const mark = (text) => createHash('sha256').update(text).digest('hex').slice(0, 16);
export const isSupplied = (one) => mark(read(join(HERE, one.file))) === one.supplied;

function putBack() {
  if (!existsSync(KEPT)) return console.log('Nothing is broken.');
  const { number, mark: broken } = JSON.parse(readFileSync(join(KEPT, 'which.json'), 'utf8'));
  const one = BREAKS[number];
  const path = join(HERE, one.file);
  if (existsSync(path) && mark(read(path)) !== broken) {
    writeFileSync(`${path}.yours`, readFileSync(path));
    console.log(`You changed ${one.file} after the break. Your version is kept beside it, with .yours after its name.`);
  }
  writeFileSync(path, readFileSync(join(KEPT, 'original')));
  rmSync(KEPT, { recursive: true });
  console.log(`Break ${number} is mended: ${one.file} is as it was.${number < 4 ? ' Start the service again.' : ''}`);
}

function breakIt(number) {
  const one = BREAKS[number];
  if (existsSync(KEPT)) return console.log('Something is broken already. Type first: node break.mjs back');
  if (!isSupplied(one)) return console.log(`${one.file} is not as it was supplied, so nothing was changed. Put it back first: git restore ${one.file}`);
  const path = join(HERE, one.file);
  const original = readFileSync(path);
  const broken = read(path).replace(one.from, one.to);
  mkdirSync(KEPT);
  writeFileSync(join(KEPT, 'original'), original);
  writeFileSync(join(KEPT, 'which.json'), JSON.stringify({ number, mark: mark(broken) }));
  writeFileSync(path, broken);
  console.log(`Break ${number}: ${one.says}\nChanged: ${one.file}${number < 4 ? '. Start the service again.' : ''}`);
}

// check.mjs reads the list above, and must not break anything.
if (basename(process.argv[1]) === 'break.mjs') {
  const [what] = process.argv.slice(2);
  if (what === 'back') putBack();
  else if (BREAKS[what]) breakIt(what);
  else console.log('Type: node break.mjs 1 (or 2, 3, 4), or: node break.mjs back');
}
